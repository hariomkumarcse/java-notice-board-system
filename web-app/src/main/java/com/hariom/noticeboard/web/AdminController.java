package com.hariom.noticeboard.web;

import com.hariom.noticeboard.model.*;
import com.hariom.noticeboard.repo.UserRepository;
import com.hariom.noticeboard.service.AuditService;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;

@Controller @RequestMapping("/admin")
public class AdminController {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuditService audit;

    public AdminController(UserRepository users, PasswordEncoder encoder, AuditService audit) {
        this.users = users;
        this.encoder = encoder;
        this.audit = audit;
    }

    private void refs(Model m) {
        m.addAttribute("users", users.findAll()).addAttribute("roles", Role.values())
         .addAttribute("classes", Classification.values());
    }

    @GetMapping("/users") String list(Model m) { m.addAttribute("form", new UserForm()); refs(m); return "admin-users"; }

    @PostMapping("/users")
    String create(@Valid @ModelAttribute("form") UserForm f, BindingResult br, Principal p, Model m) {
        if (users.existsByUsername(f.getUsername() == null ? "" : f.getUsername()))
            br.rejectValue("username", "dup", "That username is taken");
        if (br.hasErrors()) { refs(m); return "admin-users"; }
        AppUser u = new AppUser();
        u.setUsername(f.getUsername()); u.setFullName(f.getFullName().trim());
        u.setPassword(encoder.encode(f.getPassword())); u.setRole(f.getRole());
        u.setClearance(f.getClearance()); u.setGroupName(f.getGroupName().trim());
        users.save(u);
        audit.log(p.getName(), "USER_CREATE", f.getUsername() + " as " + f.getRole());
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/toggle")
    String toggle(@PathVariable("id") Long id, Principal p) {
        users.findById(id).filter(u -> !u.getUsername().equals(p.getName())).ifPresent(u -> {
            u.setEnabled(!u.isEnabled()); u.setLockedUntil(null); u.setFailedAttempts(0);
            users.save(u);
            audit.log(p.getName(), u.isEnabled() ? "USER_ENABLE" : "USER_DISABLE", u.getUsername());
        });
        return "redirect:/admin/users";
    }

    @GetMapping("/audit") String audit(Model m) { m.addAttribute("logs", audit.recent()); return "admin-audit"; }
}
