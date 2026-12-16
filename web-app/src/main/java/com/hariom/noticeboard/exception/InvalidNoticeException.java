package com.hariom.noticeboard.exception;
/** Custom checked-by-design business exception (unchecked for clean controller code). */
public class InvalidNoticeException extends RuntimeException {
    public InvalidNoticeException() { super("Invalid notice."); }
    public InvalidNoticeException(String message) { super(message); }
}
