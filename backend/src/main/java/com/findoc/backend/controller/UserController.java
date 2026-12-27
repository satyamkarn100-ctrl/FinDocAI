package com.findoc.backend.controller;

import com.findoc.backend.dto.SignupRequestDto;
import com.findoc.backend.dto.VerifyOtpRequestDto;
import com.findoc.backend.dto.VerifyOtpResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.findoc.backend.dto.SignupResponseDto;
import com.findoc.backend.service.AuthService;

@RestController
@RequestMapping("api/users")
public class UserController {

    private AuthService authService;
    public  UserController(AuthService authService){

        this.authService = authService;
    }

    @GetMapping("/hello")
    public String sayHello(){

        return "Hello karn";
    }

    @PostMapping("/register")
    public ResponseEntity<SignupResponseDto> signup(
            @RequestBody SignupRequestDto registerRequestDto){
        SignupResponseDto response =  authService.register(registerRequestDto);
        return ResponseEntity.ok(response);

    }
    @PostMapping("/register/verify-otp")
    public ResponseEntity<VerifyOtpResponse> verifyOtp(@RequestBody VerifyOtpRequestDto requestDto){
        VerifyOtpResponse response = authService.verifyOtp(requestDto);
        return ResponseEntity.ok(response);
    }
}
