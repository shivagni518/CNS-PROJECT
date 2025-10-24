package com.example.verify;

import com.example.verify.dto.VerificationRequest;
import com.example.verify.dto.VerificationResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Allow all origins for this simple example
public class VerifyController {

    @Autowired
    private VerifyService verifyService;

    @PostMapping("/verify")
    public ResponseEntity<VerificationResponse> verifySignature(@RequestBody VerificationRequest request) {
        try {
            boolean isValid = verifyService.verifySignature(
                    request.getMessage(),
                    request.getSignature(),
                    request.getPublicKey()
            );

            if (isValid) {
                return ResponseEntity.ok(new VerificationResponse(true, "✅ Signature is valid."));
            } else {
                return ResponseEntity.ok(new VerificationResponse(false, "❌ Signature is invalid."));
            }
        } catch (Exception e) {
            // Catches errors from bad Base64, invalid keys, etc.
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new VerificationResponse(false, "Verification error: " + e.getMessage()));
        }
    }
}

