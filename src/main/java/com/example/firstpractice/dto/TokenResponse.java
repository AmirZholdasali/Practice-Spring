package com.example.firstpractice.dto;

public record TokenResponse(String token, long expiresIn) {
}