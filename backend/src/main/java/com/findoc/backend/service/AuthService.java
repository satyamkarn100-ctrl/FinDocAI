package com.findoc.backend.service;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;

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

    public SigninResponseDto login(SigninRequestDto signinRequestDto){
        String email = signinRequestDto.getEmail().toLowerCase(Locale.ROOT).trim();
        String password = signinRequestDto.getPassword();

        Users user = userRepository.findByEmail(email).orElseThrow(
                () -> new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(password,user.getPassword_hash())){
            throw new RuntimeException("Invalid email or password");

        }

        if (!user.isEnabled()){
            throw new RuntimeException("Please verify your email first");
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
        String email = requestDto.getEmail().trim().toLowerCase();
        String rawPassword = requestDto.getPassword();

        Users user = userRepository.findByEmail(email).orElse(null);

        if (user != null && user.isEnabled()) {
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
    public VerifyOtpResponse verifyOtp(VerifyOtpRequestDto requestDto){
        String email = requestDto.getEmail().trim().toLowerCase();
        String enteredOtp = requestDto.getOtp().trim();

        Users user = userRepository.findByEmail(email).
                orElseThrow(
                        () -> new RuntimeException("User not found"));

        if (user.isEnabled()){
            throw new RuntimeException("User is already verified");
        }
        if (user.getOtpAttempts() >=3){
            throw new RuntimeException("Too many failed attempts. Please register again.");

        }
        if (user.getOtpExpiry() == null || LocalDateTime.now().
                isAfter(user.getOtpExpiry())){
            throw new RuntimeException("OTP has expired");
        }
        if (user.getOtpCode() == null || !passwordEncoder.matches(enteredOtp, user.getOtpCode())) {
            user.setOtpAttempts(user.getOtpAttempts() + 1);
            userRepository.save(user);
            throw new RuntimeException("Invalid OTP");
        }
        user.setEnabled(true);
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