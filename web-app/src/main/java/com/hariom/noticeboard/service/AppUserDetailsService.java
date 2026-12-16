package com.hariom.noticeboard.service;

import com.hariom.noticeboard.model.AppUser;
import com.hariom.noticeboard.repo.UserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class AppUserDetailsService implements UserDetailsService {
    private final UserRepository users;

    public AppUserDetailsService(UserRepository users) {
        this.users = users;
    }
    @Override
    public UserDetails loadUserByUsername(String username) {
        AppUser u = users.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Unknown user"));
        return org.springframework.security.core.userdetails.User.withUsername(u.getUsername())
                .password(u.getPassword()).roles(u.getRole().name())
                .disabled(!u.isEnabled()).accountLocked(u.isLocked()).build();
    }
}
