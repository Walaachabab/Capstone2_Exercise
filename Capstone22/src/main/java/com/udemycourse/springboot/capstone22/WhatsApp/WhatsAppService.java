package com.udemycourse.springboot.capstone22.WhatsApp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WhatsAppService {
    @Value("${ultramsg.instance}")
    private String instance;

    @Value("${ultramsg.token}")
    private String token;

    public void sendMessage(String phone, String message) {
        try {
            String url = "https://api.ultramsg.com/" + instance + "/messages/chat"
                    + "?token=" + token
                    + "&to=" + phone
                    + "&body=" + message
                    + "&priority=10";

            RestTemplate restTemplate = new RestTemplate();
            restTemplate.postForObject(url, null, String.class);

        } catch (Exception e) {
            System.out.println("WhatsApp error: " + e.getMessage());
        }
    }

}
