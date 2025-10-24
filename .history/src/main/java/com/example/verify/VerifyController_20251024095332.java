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

    // ... (keep your existing @PostMapping("/verify") method) ...
    @PostMapping("/verify")
    public ResponseEntity<VerificationResponse> verifySignature(...) {
        // ... (all your existing code is correct) ...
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



























