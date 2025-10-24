document.addEventListener("DOMContentLoaded", () => {
    // --- DOM Elements ---
    const form = document.getElementById("verify-form");
    const messageEl = document.getElementById("message");
    const publicKeyEl = document.getElementById("public-key");
    const signatureEl = document.getElementById("signature");
    const resultEl = document.getElementById("result");
    
    // --- Event Listeners ---
    form.addEventListener("submit", handleFormSubmit);
    
    // --- Functions ---
    async function handleFormSubmit(event) {
        event.preventDefault(); // Stop default form submission
        
        const data = {
            message: messageEl.value,
            publicKey: publicKeyEl.value.replace(/\s/g, ''), // Remove whitespace from key
            signature: signatureEl.value.replace(/\s/g, '')  // Remove whitespace from signature
        };
        
        // Clear previous result
        setResult("Verifying...", null);
        
        try {
            const response = await fetch("http://localhost:8080/api/verify", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                },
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
    
    function setResult(text, statusClass) {
        resultEl.textContent = text;
        resultEl.className = ""; // Clear previous classes
        if (statusClass) {
            resultEl.classList.add(statusClass);
        }
    }

    // Set a clear starting message
    setResult("Please enter your message, public key, and signature.", null);
});