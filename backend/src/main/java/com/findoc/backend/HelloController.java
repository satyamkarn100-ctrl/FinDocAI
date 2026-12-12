package com.findoc.backend;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/")
    public String home() {
        return "<h1>Server is running!</h1>";
    }

    @GetMapping("/hello")
    public String hello() {
        return "<h1>Hello world</h1>";
    }

    @GetMapping("/karn")
    public String karnHello() {
        return "<h1>Hello Karn</h1>";
    }

    @GetMapping("/how")
    public String how() {
        return "how are u";
    }
}