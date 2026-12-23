package com.example.demo_mpv.controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
public class HellowController {
    @GetMapping("/")
    public String index() {
        return "项目启动成功！Hello Spring Boot";
    }

    @GetMapping("/hello")
    public String hello() {
        return "你好，这是 /hello 接口";
    }
}


//http://localhost:8080/hello