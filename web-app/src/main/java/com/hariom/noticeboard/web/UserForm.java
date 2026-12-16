package com.hariom.noticeboard.web;

import com.hariom.noticeboard.model.*;
import jakarta.validation.constraints.*;


public class UserForm {
    @Pattern(regexp = "^[A-Za-z0-9._-]{3,30}$", message = "3-30 characters: letters, numbers, . _ -")
    private String username;
    @NotBlank @Size(max = 80) private String fullName;
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[^\\w\\s]).{10,}$",
             message = "10+ characters with upper, lower, digit and symbol")
    private String password;
    @NotNull private Role role = Role.MEMBER;
    @NotNull private Classification clearance = Classification.INTERNAL;
    @NotBlank @Size(max = 60) @Pattern(regexp = "^[\\p{L}\\p{N} ._-]+$", message = "Letters, numbers, spaces, . _ - only")
    private String groupName = "ALL";

    // ---------- Getters and setters ----------

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Classification getClearance() {
        return clearance;
    }

    public void setClearance(Classification clearance) {
        this.clearance = clearance;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }
}
