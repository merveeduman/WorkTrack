
package com.merve.worktrack.service;

import com.merve.worktrack.repository.UserRepository;
import com.merve.worktrack.model.User;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

   
@Override
public UserDetails loadUserByUsername(String email)
        throws UsernameNotFoundException {

    String normalizedEmail =
            email.trim().toLowerCase(java.util.Locale.ROOT);

    User user = userRepository.findByEmail(normalizedEmail)
            .orElseThrow(() ->
                    new UsernameNotFoundException(
                            "Kullanıcı bulunamadı: " + normalizedEmail
                    )
            );

    return org.springframework.security.core.userdetails.User
            .withUsername(user.getEmail())
            .password(user.getPassword())
            .roles(user.getRole())
            .build();
}

}
