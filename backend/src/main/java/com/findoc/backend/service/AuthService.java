package com.findoc.backend.service;
import com.findoc.backend.entity.Users;
import com.findoc.backend.repository.UserRepository;
import org.apache.catalina.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.findoc.backend.dto.*;

@Service
public class AuthService{
    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public signupResponseDto register(
            signupRequestDto RequestDto) {

        String fullName = RequestDto.getFullName();
        String email = RequestDto.getEmail();
        String rawPassword = RequestDto.getPassword();

        String hashedPassword = passwordEncoder.encode(rawPassword);

        Users user = new Users();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword_hash(hashedPassword);
        user.setEnabled(true);

        Users savedUser = userRepository.save(user);

        return new signupResponseDto(
                savedUser.getEmail(),
                savedUser.isEnabled(),
                "User registered successfully"
        );
    }
}