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
            signupRequestDto signupRequestDto) {

        Users user = new Users();
        user.setEmail(signupRequestDto.getEmail());

        String encodedPassword = passwordEncoder.encode(signupRequestDto.getPassword());

        user.setPassword(encodedPassword);
        user.setEnabled(true);


    }
}