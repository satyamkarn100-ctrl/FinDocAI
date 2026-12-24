package com.findoc.backend.controller;

import com.findoc.backend.dto.signupRequestDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.findoc.backend.dto.signupResponseDto;
import com.findoc.backend.service.AuthService;

@RestController
@RequestMapping("api/users")
public class UserController {

    private AuthService authSerivce;
    public  UserController(AuthService authService){

        this.authSerivce = authService;
    }

    @GetMapping("/hello")
    public String sayHello(){

        return "Hello karn";
    }

    @PostMapping("/register")
    public ResponseEntity<signupResponseDto> signup(
            @RequestBody signupRequestDto registerRequestDto){
        signupResponseDto response =  authSerivce.register(registerRequestDto);
        return ResponseEntity.ok(response);


    }
}
