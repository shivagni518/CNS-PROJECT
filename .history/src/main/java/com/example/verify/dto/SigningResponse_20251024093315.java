package com.example.verify.dto;

public record SigningResponse(
    String message,
    String publicKey,
    String signature
) {
}


