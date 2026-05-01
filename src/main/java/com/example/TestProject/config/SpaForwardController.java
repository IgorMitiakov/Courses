package com.example.TestProject.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaForwardController {

    @GetMapping("/")
    public String forwardRoot() {
        return "forward:/index.html";
    }

    @GetMapping("/courses")
    public String forwardCourses() {
        return "forward:/index.html";
    }

    @GetMapping("/courses/{id}")
    public String forwardCourseDetails() {
        return "forward:/index.html";
    }

    @GetMapping("/profile")
    public String forwardProfile() {
        return "forward:/index.html";
    }

    @GetMapping("/auth")
    public String forwardAuth() {
        return "forward:/index.html";
    }

    @GetMapping("/admin")
    public String forwardAdmin() {
        return "forward:/index.html";
    }
}
