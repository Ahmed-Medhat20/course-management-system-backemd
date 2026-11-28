package com.ahmedmedhat.course_management_system.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public interface CustomerDetailsService extends UserDetailsService {

    UserDetails loadUserByUsername(String email) throws UsernameNotFoundException;
}
