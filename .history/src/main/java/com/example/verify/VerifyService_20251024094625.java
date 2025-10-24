package com.example.verify;

// ... (keep all existing imports) ...
import com.example.verify.dto.SigningResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

@Service
public class VerifyService {

    // ... (keep your existing verifySignature method) ...
    public boolean verifySignature(...) {
        // ... (all your existing code is correct) ...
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
            String message = pb.command().get(1); // Get the message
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