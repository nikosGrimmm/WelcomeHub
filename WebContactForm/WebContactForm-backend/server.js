import express from 'express';
import dotenv from 'dotenv';
import cors from 'cors';
import nodemailer from 'nodemailer';

dotenv.config(); // Load environment variables (conaining resend API key)
const app = express();
const port = process.env.PORT;

app.use(cors()); // Enable cors so that hosted form can call ths backend
app.use(express.json()); // Parse incoming JSON


app.post("/api/send-email", async (req, res) => { // Receives contact form data and forwards it as email using Resend API
    try{
        const {room, category, email, message} = req.body; // Extract fields from incoming request

        if(!room || !category || !email || !message){ // Validate
            return res.status(400).json({error: "Missing required field"});
        }

        const apiKey = process.env.RESEND_API_KEY; // Load API key
        const from = process.env.DEFAULT_FROM;

        if(!apiKey || !from){
            console.error("Missing API key or default from address in env");
            return res.status(500).json({error: "Server configuration error"});
        }

        const subject = `WelcomeHub: New message from Room ${room} - Category: ${category}`; // Build subject line of email

        const body = `You have received a new message from WelcomeHub.\n` // Buid email body
            + `Room: ${room}\n`
            + `Category: ${category}\n`
            + `Email: ${email}\n\n`
            + `Message:\n${message}`;

            const response = await fetch("https://api.resend.com/emails", { // Send the email using resend API
                method: "POST",
                headers: {
                    "Authorization": `Bearer ${apiKey}`,
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    from: from, // Sender configured in .env
                    to: email, // Hotel reception email
                    subject: subject,
                    text: body
                })
            });

            if(!response.ok){ // Resend sends failure response
                console.error("Failed to send email via Resend:", await response.text());
                return res.status(502).json({error: "Failed to send email"});
            }

            res.status(200).json({message: "Email sent successfully"}); // Success
    }catch(error){ // Catch server side error
        console.error("Error sending email:", error);
        return res.status(500).json({error: "Internal Server Error"});
    }

});

app.listen(port, () => { // Start express server and listen on specified port
    console.log(`Server is running on port ${port}`)
});