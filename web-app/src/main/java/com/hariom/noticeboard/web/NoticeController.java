package com.hariom.noticeboard.web;

import com.hariom.noticeboard.exception.InvalidNoticeException;
import com.hariom.noticeboard.model.*;
import com.hariom.noticeboard.repo.UserRepository;
import com.hariom.noticeboard.service.*;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@Controller
public class NoticeController {
    private static final long UNLOCK_MS = 5 * 60 * 1000L;   // top-secret re-auth window
    private final NoticeService notices;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuditService audit;

    public NoticeController(NoticeService notices, UserRepository users, PasswordEncoder encoder, AuditService audit) {
        this.notices = notices;
        this.users = users;
        this.encoder = encoder;
        this.audit = audit;
    }

    private AppUser me(Principal p) { return users.findByUsername(p.getName()).orElseThrow(); }

    private void formRefs(Model m) {
        m.addAttribute("classes", Classification.values());
        m.addAttribute("priorities", Priority.values());
    }

    @GetMapping("/")
    String home(Principal p, @RequestParam(name = "q", required = false) String q,
                @RequestParam(name = "level", required = false) Classification level, Model m) {
        AppUser u = me(p);
        List<Notice> list = notices.listFor(u, q, level);
        m.addAttribute("me", u).addAttribute("notices", list)
         .addAttribute("stats", notices.statsFor(notices.listFor(u, null, null)))
         .addAttribute("q", q).addAttribute("level", level).addAttribute("classes", Classification.values());
        return "dashboard";
    }

    @GetMapping("/notices/{id}")
    String view(@PathVariable("id") Long id, Principal p, HttpSession s, Model m) {
        AppUser u = me(p);
        Notice n = notices.getVisible(id, u);
        boolean needsUnlock = n.getClassification() == Classification.TOP_SECRET;
        Long t = (Long) s.getAttribute("unlock-" + id);
        boolean unlocked = !needsUnlock || (t != null && System.currentTimeMillis() - t < UNLOCK_MS);
        if (unlocked) notices.recordView(n, u);
        m.addAttribute("me", u).addAttribute("notice", n).addAttribute("locked", !unlocked)
         .addAttribute("canManage", u.getRole() == Role.ADMIN || n.getAuthor().getId().equals(u.getId()) && u.getRole() == Role.PUBLISHER);
        return "notice";
    }

    @PostMapping("/notices/{id}/unlock")
    String unlock(@PathVariable("id") Long id, @RequestParam("password") String password, Principal p, HttpSession s) {
        AppUser u = me(p);
        notices.getVisible(id, u);
        if (encoder.matches(password, u.getPassword())) {
            s.setAttribute("unlock-" + id, System.currentTimeMillis());
            audit.log(u.getUsername(), "UNLOCK", "Notice " + id);
            return "redirect:/notices/" + id;
        }
        audit.log(u.getUsername(), "UNLOCK_FAILED", "Notice " + id);
        return "redirect:/notices/" + id + "?bad";
    }

    @GetMapping("/notices/new")
    String create(Model m) { m.addAttribute("form", new NoticeForm()); formRefs(m); return "notice-form"; }

    @GetMapping("/notices/{id}/edit")
    String edit(@PathVariable("id") Long id, Principal p, Model m) {
        AppUser u = me(p);
        m.addAttribute("form", NoticeForm.from(notices.getVisible(id, u))); formRefs(m);
        return "notice-form";
    }

    @PostMapping("/notices/save")
    String save(@Valid @ModelAttribute("form") NoticeForm form, BindingResult br, Principal p, Model m) {
        formRefs(m);
        if (br.hasErrors()) return "notice-form";
        try {
            Notice n = notices.save(form, me(p));
            return "redirect:/notices/" + n.getId();
        } catch (InvalidNoticeException e) {
            br.reject("invalid", e.getMessage());
            return "notice-form";
        }
    }

    @PostMapping("/notices/{id}/delete")
    String delete(@PathVariable("id") Long id, Principal p) { notices.delete(id, me(p)); return "redirect:/"; }
}
