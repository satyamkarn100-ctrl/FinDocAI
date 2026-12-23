package com.findoc.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityConfig {
    @Bean

    //salt, hash, threads, RAM, iterations for argon2passEncod
    public PasswordEncoder passwordEncoder(){
        return  new Argon2PasswordEncoder(
                16,32,1,16384,2);
    }
}
