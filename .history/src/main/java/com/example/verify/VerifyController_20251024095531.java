package com.example.verify;

import com.example.verify.dto.VerificationRequest;
import com.example.verify.dto.VerificationResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.verify.dto.SigningRequest;
import com.example.verify.dto.SigningResponse;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class VerifyController {

    @Autowired
    private VerifyService verifyService;

    @PostMapping("/verify")
    public ResponseEntity<VerificationResponse> verifySignature(@RequestBody VerificationRequest request) {
        try {
            boolean isValid = verifyService.verifySignature(
                    request.message(),   // Uses .message() for record
                    request.signature(), // Uses .signature() for record
                    request.publicKey()  // Uses .publicKey() for record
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
    
    
    
    


    /**
     * NEW ENDPOINT: Generates a signature for a given message.
     */
    @PostMapping("/sign")
    public ResponseEntity<SigningResponse> generateSignature(@RequestBody SigningRequest request) {
        try {
            SigningResponse response = verifyService.generateSignature(request.message());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // This will catch errors if 'openssl' isn't installed or commands fail
            e.printStackTrace();
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new SigningResponse("Error: " + e.getMessage(), "", ""));
        }
    }
}



























