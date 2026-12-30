package com.findoc.backend.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;

import com.findoc.backend.dto.SigninRequestDto;
import com.findoc.backend.dto.SigninResponseDto;
import com.findoc.backend.dto.SignupRequestDto;
import com.findoc.backend.dto.SignupResponseDto;
import com.findoc.backend.dto.VerifyOtpRequestDto;
import com.findoc.backend.dto.VerifyOtpResponse;
import com.findoc.backend.entity.Users;
import com.findoc.backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public SigninResponseDto login(SigninRequestDto signinRequestDto) {
        if (signinRequestDto.getEmail() == null || signinRequestDto.getPassword() == null) {
            throw new RuntimeException("Email and password are required");
        }

        String email = signinRequestDto.getEmail().toLowerCase(Locale.ROOT).trim();
        String password = signinRequestDto.getPassword();

        Users user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(password, user.getPassword_hash())) {
            throw new RuntimeException("Invalid email or password");
        }

        if (!user.isVerified()) {
            throw new RuntimeException("Please verify your email first");
        }

        if (!user.isEnabled()) {
            throw new RuntimeException("Your account has been disabled");
        }

        return new SigninResponseDto(
                user.getEmail(),
                "Login successful",
                user.getFullName(),
                user.isEnabled()
        );
    }

    public SignupResponseDto register(SignupRequestDto requestDto) {
        String fullName = requestDto.getFullName().trim();
        String email = requestDto.getEmail().trim().toLowerCase(Locale.ROOT);
        String rawPassword = requestDto.getPassword();

        Users user = userRepository.findByEmail(email).orElse(null);

        if (user != null && user.isVerified()) {
            throw new RuntimeException("Email is already registered");
        }

        if (user == null) {
            user = new Users();
            user.setEmail(email);
        }

        String hashedPassword = passwordEncoder.encode(rawPassword);

        user.setFullName(fullName);
        user.setPassword_hash(hashedPassword);
        user.setEnabled(false);
        user.setVerified(false);

        SecureRandom secureRandom = new SecureRandom();
        String rawOtp = String.valueOf(100000 + secureRandom.nextInt(900000));
        System.out.println("OTP: " + rawOtp);

        user.setOtpCode(passwordEncoder.encode(rawOtp));
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(5));
        user.setOtpAttempts(0);
        user.setOtpSendCount(1);

        Users savedUser = userRepository.save(user);

        return new SignupResponseDto(
                savedUser.getEmail(),
                savedUser.isEnabled(),
                "User registered successfully"
        );
    }

    public VerifyOtpResponse verifyOtp(VerifyOtpRequestDto requestDto) {
        if (requestDto.getEmail() == null || requestDto.getOtp() == null) {
            throw new RuntimeException("Email and OTP are required");
        }

        String email = requestDto.getEmail().trim().toLowerCase(Locale.ROOT);
        String enteredOtp = requestDto.getOtp().trim();

        Users user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.isVerified()) {
            throw new RuntimeException("User is already verified");
        }

        if (user.getOtpAttempts() >= 3) {
            throw new RuntimeException("Too many failed attempts. Please register again.");
        }

        if (user.getOtpExpiry() == null || LocalDateTime.now().isAfter(user.getOtpExpiry())) {
            throw new RuntimeException("OTP has expired");
        }

        if (user.getOtpCode() == null || !passwordEncoder.matches(enteredOtp, user.getOtpCode())) {
            user.setOtpAttempts(user.getOtpAttempts() + 1);
            userRepository.save(user);
            throw new RuntimeException("Invalid OTP");
        }

        user.setEnabled(true);
        user.setVerified(true);
        user.setOtpCode(null);
        user.setOtpExpiry(null);
        user.setOtpAttempts(0);

        Users verifiedUser = userRepository.save(user);

        return new VerifyOtpResponse(
                verifiedUser.getEmail(),
                verifiedUser.isEnabled(),
                "Email verified successfully"
        );
    }
}
