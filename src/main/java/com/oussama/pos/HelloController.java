package com.oussama.pos;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/")
    public String hello() {
        return "Hello from New Test :)";
    }

    @GetMapping("/info")
    public String info() {
        return "POS service built by the Jenkins pipeline";
    }
}
