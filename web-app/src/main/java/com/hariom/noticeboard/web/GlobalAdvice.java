package com.hariom.noticeboard.web;

import com.hariom.noticeboard.config.BoardProps;
import com.hariom.noticeboard.exception.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import java.util.List;

/** Shared model data (org branding + theme) and centralised, leak-free error pages. */
@ControllerAdvice
public class GlobalAdvice {
    public static final List<String> THEMES = List.of("aurora", "light", "dark", "midnight", "ocean",
            "forest", "sunset", "rose", "dracula", "cyber", "army");
    private static final Logger log = LoggerFactory.getLogger(GlobalAdvice.class);
    private final BoardProps props;

    public GlobalAdvice(BoardProps props) {
        this.props = props;
    }

    @ModelAttribute("org") BoardProps org() { return props; }
    @ModelAttribute("themes") List<String> themes() { return THEMES; }
    @ModelAttribute("theme")
    String theme(@CookieValue(name = "nb-theme", defaultValue = "aurora") String t) {
        return THEMES.contains(t) ? t : "aurora";
    }

    @ExceptionHandler(NoticeNotFoundException.class)
    ModelAndView notFound(NoticeNotFoundException e) { return err(HttpStatus.NOT_FOUND, "Not found", e.getMessage()); }

    @ExceptionHandler({ClearanceException.class, AccessDeniedException.class})
    ModelAndView denied(RuntimeException e) {
        return err(HttpStatus.FORBIDDEN, "Access denied", "You don't have permission to open this. The attempt was recorded.");
    }

    @ExceptionHandler({NoResourceFoundException.class, MethodArgumentTypeMismatchException.class})
    ModelAndView missingPage(Exception e) { return err(HttpStatus.NOT_FOUND, "Not found", "That page does not exist."); }

    @ExceptionHandler(Exception.class)
    ModelAndView any(Exception e) {
        log.error("Unhandled error", e);   // details go to the server log only, never to the browser
        return err(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong", "Try again. If it keeps happening, contact an admin.");
    }

    private ModelAndView err(HttpStatus s, String title, String msg) {
        ModelAndView mv = new ModelAndView("error");
        mv.setStatus(s);
        mv.addObject("code", s.value()).addObject("title", title).addObject("message", msg);
        mv.addObject("org", props).addObject("theme", "aurora").addObject("themes", THEMES);
        return mv;
    }
}
