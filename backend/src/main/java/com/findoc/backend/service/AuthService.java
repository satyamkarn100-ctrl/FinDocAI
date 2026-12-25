package com.findoc.backend.service;
import java.security.SecureRandom;
import java.time.LocalDateTime;

import com.findoc.backend.entity.Users;
import com.findoc.backend.repository.UserRepository;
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

    public SignupResponseDto register(
            SignupRequestDto RequestDto) {

        String fullName = RequestDto.getFullName();
        String email = RequestDto.getEmail();
        String rawPassword = RequestDto.getPassword();

        String hashedPassword = passwordEncoder.encode(rawPassword);

        Users user = new Users();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword_hash(hashedPassword);
        user.setEnabled(false);

        SecureRandom secureRandom = new SecureRandom();
        int otp = 100000 + secureRandom.nextInt(900000);
        System.out.println("OTP" + otp);

        user.setOtpCode(String.valueOf(otp));
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(5));
        user.setOtpSendCount(1);

        Users savedUser = userRepository.save(user);

        return new SignupResponseDto(
                savedUser.getEmail(),
                savedUser.isEnabled(),
                "User registered successfully"
        );
    }
}