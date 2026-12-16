package com.hariom.noticeboard.exception;
/** Custom checked-by-design business exception (unchecked for clean controller code). */
public class ClearanceException extends RuntimeException {
    public ClearanceException() { super("Your clearance does not allow access to this notice."); }
    public ClearanceException(String message) { super(message); }
}
