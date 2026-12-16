package com.hariom.noticeboard.service;

import com.hariom.noticeboard.model.AuditLog;
import com.hariom.noticeboard.repo.AuditRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AuditService {
    private final AuditRepository repo;

    public AuditService(AuditRepository repo) {
        this.repo = repo;
    }
    public void log(String actor, String action, String detail) {
        AuditLog a = new AuditLog();
        a.setActor(actor); a.setAction(action);
        a.setDetail(detail == null ? "" : detail.substring(0, Math.min(detail.length(), 290)));
        repo.save(a);
    }
    public List<AuditLog> recent() { return repo.findTop200ByOrderByAtDesc(); }
}
