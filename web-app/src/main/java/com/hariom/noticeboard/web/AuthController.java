package com.hariom.noticeboard.web;

import jakarta.servlet.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.net.URI;

@Controller
public class AuthController {
    @GetMapping("/login") String login() { return "login"; }

    /** Theme switch without JavaScript: a link sets a cookie, then returns to the same path. */
    @GetMapping("/theme/{name}")
    String theme(@PathVariable("name") String name, HttpServletRequest req, HttpServletResponse res) {
        if (GlobalAdvice.THEMES.contains(name)) {
            Cookie c = new Cookie("nb-theme", name);
            c.setPath("/"); c.setMaxAge(60 * 60 * 24 * 365); c.setHttpOnly(true);
            res.addCookie(c);
        }
        String back = "/";
        String ref = req.getHeader("Referer");
        try {
            if (ref != null) {
                URI u = URI.create(ref);
                if (u.getPath() != null && u.getPath().startsWith("/") && !u.getPath().startsWith("//")
                        && !u.getPath().startsWith("/theme")) back = u.getPath();  // path only => no open redirect
            }
        } catch (IllegalArgumentException ignored) { }
        return "redirect:" + back;
    }
}
