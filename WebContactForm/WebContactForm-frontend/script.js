const params = new URLSearchParams(window.location.search) // Read URL parameters
// Extract URL parameters
const room = params.get("room")
const category = params.get("category")
const telephone = params.get("telephone")
const email = params.get("email")

// Prefill the form with values
document.getElementById("room").value = room;
document.getElementById("category").value = category;

const form = document.getElementById("contactForm");
const statusMessage = document.getElementById("status");

// Submit listener
form.addEventListener("submit", async(e) => {
    e.preventDefault()

    statusMessage.textContent = "Sending..." // Inform user of sending process

    const payload = { // Data object to send to backend API
        room,
        category,
        email,
        message: document.getElementById("message").value
    };

    try{ // Send to backend using post
        const result = await fetch("https://welcomehubcontactform-backend.onrender.com/api/send-email",
            {
                method: "POST",
                headers: {"Content-Type": "application/json"},
                body: JSON.stringify(payload)
            }
        );

        if(!result.ok){ // if not 200 status treat as error
            throw new Error("Request failed");

        }

        statusMessage.textContent = "Message sent to reception. Thank you!"; // Success
        form.reset();

    }catch(error){ // Fallback message on error
        console.error(error)
        statusMessage.textContent = "There was a problem sending the message. Please call reception at " + telephone
    }

}
)