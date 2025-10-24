document.addEventListener("DOMContentLoaded", () => {
    // --- DOM Elements ---
    const form = document.getElementById("verify-form");
    const messageEl = document.getElementById("message");
    const publicKeyEl = document.getElementById("public-key");
    const signatureEl = document.getElementById("signature");
    const resultEl = document.getElementById("result");
    
    // This is in script.js
const validData = {
    message: "This is the test message.",
    publicKey: "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAy0kKlYLGa/A2ML8PStISAScYDFIJnGRx/+pN3q4t9WYj6Yx/Eb6CygtZR2s91h8bYw4NWr5lyTpKqMSopSMMTq8iz8jAUVLv1gJ16o9b6sB4p+g0LVC3fSTqtlOpS9/2Y8hTCBw6PqA8dYQj3R/gI/o8D3bIE/yILCj9uKyHvoM/uKxwzhlhBYM8RS/3DbiNlUzbISJDN0G2pS9HSP9xfgT8sBYqgWlu/YgOF3NrtSCvL/8M2IxE1Y4wB/EGeiA9jMgxAN8jtOhbyNfVXlFfFOm3WzN6/iPdA8JBGnYI5GVOw7N1/E5oGj3kX6fwhQyVYWchSbs4I64T7s2gGv2QIDAQAB",
    signature: "N2aZqcSJhA3u9fOvrJ/bM4nLw2jLd9I0o71bN3hC3a4GjW7TStvXhqdPFq7FgpO5WbKirlD3bFuA8/kCeLhM/P4lZN0PzVb/h7pPjV+vjP+n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/AIA/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/t/v/z/A/B/D/F/H/J/L/N/P/R/T/V/X/Z/b/d/f/h/j/l/n/p/r/Example="
};
    
    
    
    
    
    

    // --- Event Listeners ---
    form.addEventListener("submit", handleFormSubmit);
    document.getElementById("test-valid").addEventListener("click", loadValidData);
    document.getElementById("test-invalid-sig").addEventListener("click", loadInvalidSignature);
    document.getElementById("test-invalid-msg").addEventListener("click", loadInvalidMessage);
    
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
    
    function loadValidData() {
        messageEl.value = validData.message;
        publicKeyEl.value = validData.publicKey;
        signatureEl.value = validData.signature;
        setResult("Loaded valid test data. Click 'Verify Signature'.", null);
    }
    
    function loadInvalidSignature() {
        loadValidData();
        // Tamper with the signature (change one character)
        signatureEl.value = "CHANGED" + validData.signature.substring(7);
        setResult("Loaded data with an invalid (tampered) signature. Click 'Verify Signature'.", null);
    }

    function loadInvalidMessage() {
        loadValidData();
        // Tamper with the message
        messageEl.value = "This is the test message."; // Added a period
        setResult("Loaded data with a tampered message. Click 'Verify Signature'.", null);
    }

    // Load valid data on page load
    loadValidData();
    setResult("Sample data loaded. Click 'Verify Signature' to test.", null);
});