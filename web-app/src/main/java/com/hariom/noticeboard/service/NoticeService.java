package com.hariom.noticeboard.service;

import com.hariom.noticeboard.exception.*;
import com.hariom.noticeboard.model.*;
import com.hariom.noticeboard.repo.NoticeRepository;
import com.hariom.noticeboard.web.NoticeForm;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class NoticeService {
    private final NoticeRepository repo;
    private final AuditService audit;

    public NoticeService(NoticeRepository repo, AuditService audit) {
        this.repo = repo;
        this.audit = audit;
    }

    /** Core access rule: published, not expired, right group, and clearance >= classification. */
    public boolean canSee(Notice n, AppUser u) {
        if (u.getRole() == Role.ADMIN) return true;
        LocalDateTime now = LocalDateTime.now();
        boolean live = !n.getPublishAt().isAfter(now) && !n.isExpired();
        boolean ownDraft = n.getAuthor().getId().equals(u.getId());
        boolean groupOk = "ALL".equalsIgnoreCase(n.getTargetGroup())
                || n.getTargetGroup().equalsIgnoreCase(u.getGroupName())
                || "ALL".equalsIgnoreCase(u.getGroupName());
        boolean levelOk = n.getClassification().ordinal() <= u.getClearance().ordinal();
        return ownDraft || (live && groupOk && levelOk);
    }

    public List<Notice> listFor(AppUser u, String q, Classification level) {
        String needle = q == null ? "" : q.trim().toLowerCase();
        return repo.findAllByOrderByPinnedDescPublishAtDesc().stream()
                .filter(n -> canSee(n, u))
                .filter(n -> level == null || n.getClassification() == level)
                .filter(n -> needle.isEmpty() || n.getTitle().toLowerCase().contains(needle)
                        || n.getContent().toLowerCase().contains(needle))
                .sorted(Comparator.comparing(Notice::isPinned).reversed()
                        .thenComparing(Comparator.comparing((Notice n) -> n.getPriority().ordinal()).reversed())
                        .thenComparing(Notice::getPublishAt, Comparator.reverseOrder()))
                .collect(Collectors.toList());
    }

    public Map<Classification, Long> statsFor(List<Notice> notices) {
        Map<Classification, Long> m = new EnumMap<>(Classification.class);
        for (Classification c : Classification.values()) m.put(c, 0L);
        notices.forEach(n -> m.merge(n.getClassification(), 1L, Long::sum));
        return m;
    }

    public Notice find(Long id) {
        return repo.findById(id).orElseThrow(() -> new NoticeNotFoundException("Notice " + id + " does not exist."));
    }

    public Notice getVisible(Long id, AppUser u) {
        Notice n = find(id);
        if (!canSee(n, u)) {
            audit.log(u.getUsername(), "ACCESS_DENIED", "Notice " + id);
            throw new ClearanceException();
        }
        return n;
    }

    @Transactional
    public void recordView(Notice n, AppUser u) {
        n.setViews(n.getViews() + 1);
        repo.save(n);
        audit.log(u.getUsername(), "VIEW", "Notice " + n.getId() + " [" + n.getClassification() + "]");
    }

    @Transactional
    public Notice save(NoticeForm f, AppUser author) {
        if (f.getPublishAt() == null) f.setPublishAt(LocalDateTime.now());
        if (f.getExpiresAt() != null && !f.getExpiresAt().isAfter(f.getPublishAt()))
            throw new InvalidNoticeException("Expiry must be after the publish time.");
        if (f.getClassification().ordinal() > author.getClearance().ordinal() && author.getRole() != Role.ADMIN)
            throw new InvalidNoticeException("You cannot publish above your own clearance level.");
        Notice n = f.getId() == null ? new Notice() : find(f.getId());
        if (n.getId() != null && author.getRole() != Role.ADMIN && !n.getAuthor().getId().equals(author.getId()))
            throw new ClearanceException("Only the author or an admin can edit this notice.");
        if (n.getId() == null) n.setAuthor(author);
        n.setTitle(f.getTitle().trim()); n.setContent(f.getContent().trim());
        n.setClassification(f.getClassification()); n.setPriority(f.getPriority());
        n.setTargetGroup(f.getTargetGroup().trim()); n.setPinned(f.isPinned());
        n.setPublishAt(f.getPublishAt()); n.setExpiresAt(f.getExpiresAt());
        Notice saved = repo.save(n);
        audit.log(author.getUsername(), f.getId() == null ? "CREATE" : "EDIT", "Notice " + saved.getId());
        return saved;
    }

    @Transactional
    public void delete(Long id, AppUser u) {
        Notice n = find(id);
        if (u.getRole() != Role.ADMIN && !n.getAuthor().getId().equals(u.getId()))
            throw new ClearanceException("Only the author or an admin can delete this notice.");
        repo.delete(n);
        audit.log(u.getUsername(), "DELETE", "Notice " + id);
    }
}
