document.addEventListener("DOMContentLoaded", () => {
    // --- DOM Elements ---
    const form = document.getElementById("verify-form");
    const messageEl = document.getElementById("message");
    const publicKeyEl = document.getElementById("public-key");
    const signatureEl = document.getElementById("signature");
    const resultEl = document.getElementById("result");
    
    const generateBtn = document.getElementById("generate-btn");
    const verifyBtn = document.getElementById("verify-btn");

    // --- Event Listeners ---
    form.addEventListener("submit", handleFormSubmit);
    generateBtn.addEventListener("click", handleGenerateClick);
    
    // --- Functions ---
    
    /**
     * Handles the "Verify Signature" button click
     */
    async function handleFormSubmit(event) {
        event.preventDefault(); // Stop default form submission
        
        const data = {
            message: messageEl.value,
            publicKey: publicKeyEl.value.replace(/\s/g, ''),
            signature: signatureEl.value.replace(/\s/g, '')
        };
        
        setResult("Verifying...", null);
        
        try {
            const response = await fetch("http://localhost:8080/api/verify", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(data),
            });
            
            const resultData = await response.json();
            
            if (response.ok) {
                setResult(JSON.stringify(resultData, null, 2), resultData.valid ? "success" : "error");
            } else {
                throw new Error(resultData.message || "Unknown error");
            }
        } catch (error) {
            setResult(JSON.stringify({ valid: false, message: `Network/Server error: ${error.message}` }, null, 2), "error");
        }
    }

    /**
     * NEW FUNCTION: Handles the "Generate" button click
     */
    async function handleGenerateClick() {
        const message = messageEl.value;
        if (!message) {
            setResult("Please enter a message to sign first.", "error");
            return;
        }

        setResult("Generating keys and signature... This may take a moment.", null);
        generateBtn.disabled = true;
        verifyBtn.disabled = true;

        try {
            const response = await fetch("http://localhost:8080/api/sign", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ message: message })
            });

            const resultData = await response.json();

            if (response.ok) {
                // Success! Populate the fields
                publicKeyEl.value = resultData.publicKey;
                signatureEl.value = resultData.signature;
                setResult("Successfully generated new key and signature. Click 'Verify' to test.", "success");
            } else {
                throw new Error(resultData.message || "Server error");
            }
        } catch (error) {
            setResult(JSON.stringify({ valid: false, message: `Generation error: ${error.message}` }, null, 2), "error");
        } finally {
            generateBtn.disabled = false;
            verifyBtn.disabled = false;
        }
    }
    
    /**
     * Helper to show results
     */
    function setResult(text, statusClass) {
        resultEl.textContent = text;
        resultEl.className = ""; // Clear previous classes
        if (statusClass) {
            resultEl.classList.add(statusClass);
        }
    }

    setResult("Enter a message and click 'Generate' to create a signature, or fill all fields and click 'Verify'.", null);
});