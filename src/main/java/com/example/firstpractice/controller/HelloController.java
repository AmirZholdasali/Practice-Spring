package com.example.firstpractice.controller;

import com.example.firstpractice.service.HelloService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    private final HelloService helloService;

    public HelloController(HelloService helloService) {
        this.helloService = helloService;
    }

    @Operation(summary = "Get a greeting")
    @ApiResponse(responseCode = "200", description = "Greeting text")
    @GetMapping("/hello")
    public String sayHello() {
        return helloService.greet();
    }
}
