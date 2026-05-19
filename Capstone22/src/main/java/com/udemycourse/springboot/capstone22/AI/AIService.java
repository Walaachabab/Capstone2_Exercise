package com.udemycourse.springboot.capstone22.AI;

import com.udemycourse.springboot.capstone22.Model.Pet;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.net.http.HttpHeaders;
@Service
public class AIService {
    @Value("${gemini.api.key}")
    private String apiKey;

    public String getPetHealthReport(Pet pet, String lastVetVisit) {
        try {

  String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey;
          //  String prompt = "You are a veterinary assistant. Analyze this pet's health:\n" +

            String prompt = "You are a veterinary assistant. Analyze this pet's health briefly:\n" +
                    "Name: " + pet.getName() + "\n" +
                    "Type: " + pet.getType() + "\n" +
                    "Age: " + pet.getAge() + " years\n" +
                    "Health Status: " + pet.getHealthStatus() + "\n" +
                    "Last VET Visit: " + lastVetVisit + "\n\n" +
                    "Provide a SHORT health report with max 5 bullet points recommendations only. Be concise.";

            String requestBody = """
                    {
                        "contents": [{
                            "parts": [{
                                "text": "%s"
                            }]
                        }]
                    }
                    """.formatted(prompt);

     RestTemplate restTemplate = new RestTemplate();
     org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
     headers.set("Content-Type", "application/json");
     org.springframework.http.HttpEntity<String> request = new org.springframework.http.HttpEntity<>(requestBody, headers);
     org.springframework.http.ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
           //  return response.getBody();
            //  return response.getBody();
// text
            // return response.getBody()


            org.json.JSONObject jsonResponse = new org.json.JSONObject(response.getBody());
            String text = jsonResponse
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text");
            return text;
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }
}
