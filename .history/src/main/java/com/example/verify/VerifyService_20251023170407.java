package com.example.verify;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Service
public class VerifyService {

    /**
     * Verifies a SHA256withRSA signature.
     *
     * @param message      The original, raw message.
     * @param b64Signature The Base64-encoded signature.
     * @param b64PublicKey The Base64-encoded X.509 public key.
     * @return true if the signature is valid, false otherwise.
     * @throws Exception if key parsing or verification fails.
     */
    public boolean verifySignature(String message, String b64Signature, String b64PublicKey) throws Exception {
        
        // 1. Decode all Base64 inputs
        byte[] signatureBytes = Base64.getDecoder().decode(b64Signature);
        byte[] publicKeyBytes = Base64.getDecoder().decode(b64PublicKey);
        byte[] messageBytes = message.getBytes(StandardCharsets.UTF_8);

        // 2. Create a PublicKey object from the X.509 bytes
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(publicKeyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PublicKey publicKey = keyFactory.generatePublic(keySpec);

        // 3. Initialize the Signature object to verify
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initVerify(publicKey);

        // 4. Load the original message data
        signature.update(messageBytes);

        // 5. Verify the signature
        return signature.verify(signatureBytes);
    }
}

