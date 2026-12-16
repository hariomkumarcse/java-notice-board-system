package com.hariom.noticeboard.config;

import com.hariom.noticeboard.model.*;
import com.hariom.noticeboard.repo.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDateTime;

/** Demo data on first run only. CHANGE THESE PASSWORDS before real use. */
@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner seed(UserRepository users, NoticeRepository notices, PasswordEncoder enc) {
        return args -> {
            if (users.count() > 0) return;
            AppUser admin = make(users, enc, "admin", "System Admin", "Admin@12345", Role.ADMIN, Classification.TOP_SECRET, "ALL");
            make(users, enc, "publisher", "Priya Publisher", "Publish@12345", Role.PUBLISHER, Classification.CONFIDENTIAL, "ALL");
            make(users, enc, "member", "Mohan Member", "Member@12345", Role.MEMBER, Classification.INTERNAL, "Operations");
            make(users, enc, "officer", "Olivia Officer", "Officer@12345", Role.MEMBER, Classification.TOP_SECRET, "Operations");

            add(notices, admin, "Welcome to the notice board", "Notices here reach exactly the people they are meant for.\nUse the theme menu to pick a look you like.",
                Classification.PUBLIC, Priority.NORMAL, "ALL", true);
            add(notices, admin, "Systems maintenance tonight", "Planned maintenance from 23:00 to 01:00. Save your work before then.",
                Classification.INTERNAL, Priority.HIGH, "ALL", false);
            add(notices, admin, "Operations roster update", "The Q3 roster is final. Check your shift with your unit lead.",
                Classification.INTERNAL, Priority.NORMAL, "Operations", false);
            add(notices, admin, "Budget review (restricted)", "Draft figures for next year. Do not forward or copy.",
                Classification.CONFIDENTIAL, Priority.HIGH, "ALL", false);
            add(notices, admin, "Directive 7 (top secret)", "Sealed directive. Re-enter your password to read it; it is watermarked with your identity.",
                Classification.TOP_SECRET, Priority.URGENT, "Operations", false);
        };
    }

    private AppUser make(UserRepository r, PasswordEncoder e, String u, String n, String p, Role role, Classification c, String g) {
        AppUser a = new AppUser();
        a.setUsername(u); a.setFullName(n); a.setPassword(e.encode(p)); a.setRole(role); a.setClearance(c); a.setGroupName(g);
        return r.save(a);
    }
    private void add(NoticeRepository r, AppUser by, String t, String c, Classification cl, Priority p, String g, boolean pin) {
        Notice n = new Notice();
        n.setTitle(t); n.setContent(c); n.setClassification(cl); n.setPriority(p); n.setTargetGroup(g);
        n.setPinned(pin); n.setAuthor(by); n.setPublishAt(LocalDateTime.now().minusMinutes(5));
        r.save(n);
    }
}
