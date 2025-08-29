package com.bajajfinserv.qualifier.logic;

import com.bajajfinserv.qualifier.dto.SubmissionRequest;
import com.bajajfinserv.qualifier.dto.WebhookRequest;
import com.bajajfinserv.qualifier.dto.WebhookResponse;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;

@Component
public class AppRunner implements CommandLineRunner {

    private final RestTemplate restTemplate;

    // API endpoint for generating the webhook [cite: 9]
    private static final String GENERATE_WEBHOOK_URL = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    public AppRunner(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("✅ Application started, beginning process...");

        try {
            // Step 1: Generate the webhook by sending personal details [cite: 8]
            WebhookResponse webhookDetails = generateWebhook();
            System.out.println("🚀 Webhook generated successfully!");
            System.out.println("   - URL: " + webhookDetails.getWebhookURL());
            // Note: Don't print tokens in a real app!
            // System.out.println("   - Token: " + webhookDetails.getAccessToken());

            // Step 2: Define the SQL query based on the even registration number (14) 
            String sqlQuery = "SELECT d.name FROM Departments d JOIN Employees e ON d.id = e.departmentId GROUP BY d.name ORDER BY AVG(e.salary) DESC LIMIT 1;";
            System.out.println("📝 SQL query prepared.");

            // Step 3: Submit the final query to the received webhook URL [cite: 6]
            submitFinalQuery(webhookDetails, sqlQuery);
            System.out.println("🎉 Solution submitted successfully to the webhook!");

        } catch (Exception e) {
            System.err.println("❌ An error occurred during the process: " + e.getMessage());
        }
    }

    private WebhookResponse generateWebhook() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Request body with your details [cite: 11-15]
        WebhookRequest requestBody = new WebhookRequest(
                "Vallabh S Ghantasala", // Your Name
                "22BCB7114", // Your Registration Number ending in 14
                "vallabh.22bcb7114@vitapstudent.ac.in"  // Your Email
        );

        HttpEntity<WebhookRequest> requestEntity = new HttpEntity<>(requestBody, headers);

        System.out.println("Sending POST request to generate webhook...");
        ResponseEntity<WebhookResponse> response = restTemplate.postForEntity(
                GENERATE_WEBHOOK_URL,
                requestEntity,
                WebhookResponse.class
        );

        return response.getBody();
    }

    private void submitFinalQuery(WebhookResponse webhookDetails, String query) {
        // Headers for submission, including the JWT [cite: 27]
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(webhookDetails.getAccessToken());
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

        // Body for submission with the final query [cite: 30-32]
        SubmissionRequest submissionBody = new SubmissionRequest(query);

        HttpEntity<SubmissionRequest> requestEntity = new HttpEntity<>(submissionBody, headers);

        System.out.println("Sending POST request to submit the solution...");
        // Use the dynamic webhook URL received in the first call [cite: 17]
        ResponseEntity<String> response = restTemplate.postForEntity(
                webhookDetails.getWebhookURL(), // Using the URL from the response
                requestEntity,
                String.class
        );

        System.out.println("Submission response status: " + response.getStatusCode());
        System.out.println("Submission response body: " + response.getBody());
    }
}