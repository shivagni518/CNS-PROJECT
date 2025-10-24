package com.example.verify;

// Imports for Verification
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;

// Imports for Generation
import com.example.verify.dto.SigningResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

// Spring Annotation
import org.springframework.stereotype.Service;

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

    /**
     * NEW METHOD: Generates a new keypair and signs a message.
     * WARNING: This is insecure for production. It runs shell commands
     * and creates temporary private keys on the server.
     */
    public SigningResponse generateSignature(String message) throws IOException, InterruptedException {
        
        Path privateKeyFile = null;
        Path publicKeyFile = null;
        Path messageFile = null;
        Path signatureFile = null;

        try {
            // 1. Create temporary files for all parts
            privateKeyFile = Files.createTempFile("temp_private", ".pem");
            publicKeyFile = Files.createTempFile("temp_public", ".der");
            messageFile = Files.createTempFile("temp_message", ".txt");
            signatureFile = Files.createTempFile("temp_signature", ".bin");

            // 2. Write the user's message to the message file
            //    We use "-n" with echo to avoid a trailing newline character
            runCommand(new ProcessBuilder("echo", "-n", message), messageFile);

            // 3. Generate Private Key
            runCommand(new ProcessBuilder(
                    "openssl", "genrsa", "-out", privateKeyFile.toString(), "2048"
            ));

            // 4. Extract Public Key
            runCommand(new ProcessBuilder(
                    "openssl", "rsa", "-in", privateKeyFile.toString(),
                    "-pubout", "-outform", "DER", "-out", publicKeyFile.toString()
            ));

            // 5. Generate Signature
            runCommand(new ProcessBuilder(
                    "openssl", "dgst", "-sha256", "-sign", privateKeyFile.toString(),
                    "-out", signatureFile.toString(), messageFile.toString()
            ));

            // 6. Read the binary files (key and signature)
            byte[] publicKeyBytes = Files.readAllBytes(publicKeyFile);
            byte[] signatureBytes = Files.readAllBytes(signatureFile);

            // 7. Encode them to Base64
            String b64PublicKey = Base64.getEncoder().encodeToString(publicKeyBytes);
            String b64Signature = Base64.getEncoder().encodeToString(signatureBytes);

            // 8. Return the response
            return new SigningResponse(message, b64PublicKey, b64Signature);

        } finally {
            // 9. Clean up all temporary files, no matter what
            Files.deleteIfExists(privateKeyFile);
            Files.deleteIfExists(publicKeyFile);
            Files.deleteIfExists(messageFile);
            Files.deleteIfExists(signatureFile);
        }
    }

    /**
     * Helper utility to run a shell command and wait for it.
     */
    private void runCommand(ProcessBuilder pb) throws IOException, InterruptedException {
        // For Windows, we need to run commands via 'cmd.exe'
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            pb.command().add(0, "cmd.exe");
            pb.command().add(1, "/c");
        }

        Process process = pb.start();
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            // Try to read the error stream for debugging
            String error = new String(process.getErrorStream().readAllBytes());
            throw new RuntimeException("Command failed with exit code " + exitCode + ": " + error);
        }
    }

    /**
     * Special helper for 'echo' to handle file redirection correctly.
     */
    private void runCommand(ProcessBuilder pb, Path outputFile) throws IOException, InterruptedException {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            // Windows 'cmd.exe' redirection is tricky.
            // A simpler way for 'echo' is to just write the file with Java.
            // NOTE: This assumes the message is the *second* item (index 1) in the command
            String message = pb.command().get(2); // "echo", "-n", "message" -> index 2
            Files.writeString(outputFile, message);
        } else {
            // On Linux/Mac, we can use shell redirection
            pb.command().add(0, "sh");
            pb.command().add(1, "-c");
            // "echo -n 'message' > /path/to/file"
            String cmd = String.join(" ", pb.command().subList(2, pb.command().size())) + " > " + outputFile.toString();
            pb.command().set(2, cmd);
            
            Process process = pb.start();
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                String error = new String(process.getErrorStream().readAllBytes());
                throw new RuntimeException("Echo command failed with exit code " + exitCode + ": " + error);
            }
        }
    }
}