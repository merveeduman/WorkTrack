
package com.merve.worktrack.service;

import com.merve.worktrack.dto.LoginRequest;
import com.merve.worktrack.dto.LoginResponse;
import com.merve.worktrack.dto.RegisterRequest;
import com.merve.worktrack.dto.RegisterResponse;
import com.merve.worktrack.model.User;
import com.merve.worktrack.repository.UserRepository;
import com.merve.worktrack.dto.LoginRequest;
import com.merve.worktrack.dto.LoginResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
private final AuthenticationManager authenticationManager;
private final JwtService jwtService;
    public AuthService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        AuthenticationManager authenticationManager,
        JwtService jwtService) {

    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.authenticationManager = authenticationManager;
    this.jwtService = jwtService;
}

   public LoginResponse login(LoginRequest request) {

    String normalizedEmail = request.email()
            .trim()
            .toLowerCase(java.util.Locale.ROOT);

    Authentication authentication =
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            normalizedEmail,
                            request.password()
                    )
            );

    UserDetails userDetails =
            (UserDetails) authentication.getPrincipal();

    String token = jwtService.generateToken(userDetails);

    return new LoginResponse(
            token,
            "Bearer",
            jwtService.getExpiration()
    );
}
@Transactional
public RegisterResponse register(RegisterRequest request) {

    // E-posta adresini standartlaştır
    String normalizedEmail =
            request.getEmail().trim().toLowerCase(
                    java.util.Locale.ROOT
            );

    // Aynı e-posta var mı?
    if (userRepository.existsByEmail(normalizedEmail)) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Bu e-posta adresi zaten kullanılıyor"
        );
    }

    // Parolayı hash'le
    String hashedPassword =
            passwordEncoder.encode(request.getPassword());

    // Kullanıcı oluştur
    User user = new User(
            request.getName().trim(),
            normalizedEmail
    );

    user.setPassword(hashedPassword);
    user.setRole("USER");

    User savedUser = userRepository.save(user);

    return new RegisterResponse(
            savedUser.getId(),
            savedUser.getName(),
            savedUser.getEmail(),
            savedUser.getRole()
    );
}

}
