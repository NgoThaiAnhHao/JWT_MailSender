package com.springboot.jobportal.service;

import com.springboot.jobportal.entity.User;
import com.springboot.jobportal.repository.UserRepository;
import com.springboot.jobportal.utils.CustomUserDetail;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


@Service
public class CustomUserDetailService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository
                .findByEmail(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("USER NOT FOUND (EMAIL=" + username + ")")
                );

        return new CustomUserDetail(user);
    }
}
