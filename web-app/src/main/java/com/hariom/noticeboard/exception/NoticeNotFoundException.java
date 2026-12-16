package com.hariom.noticeboard.exception;
/** Custom checked-by-design business exception (unchecked for clean controller code). */
public class NoticeNotFoundException extends RuntimeException {
    public NoticeNotFoundException() { super("Notice not found."); }
    public NoticeNotFoundException(String message) { super(message); }
}
