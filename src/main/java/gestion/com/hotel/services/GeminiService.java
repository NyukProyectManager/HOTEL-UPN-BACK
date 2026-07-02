package gestion.com.hotel.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

@Service
public class GeminiService {
    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    public String preguntar(String mensaje) {
        try {
            RestTemplate restTemplate = new RestTemplate();

            String url = apiUrl + "?key=" + apiKey;

            ObjectMapper mapper = new ObjectMapper();
            ObjectNode rootNode = mapper.createObjectNode();
            ArrayNode contentsArray = rootNode.putArray("contents");
            ObjectNode contentsNode = contentsArray.addObject();
            ArrayNode partsArray = contentsNode.putArray("parts");
            ObjectNode partsNode = partsArray.addObject();
            partsNode.put("text", mensaje);
            String body = mapper.writeValueAsString(rootNode);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> request = new HttpEntity<>(body, headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(url, request, String.class);

         JsonNode root = mapper.readTree(response.getBody());

        return root
                .path("candidates")
                .get(0)
                .path("content")
                .path("parts")
                .get(0)
                .path("text")
                .asText();

        } catch (Exception e) {
            System.err.println("Error al llamar a Gemini API: " + e.getMessage());
            throw new RuntimeException("Error en la API de Gemini: " + e.getMessage());
        }
    }
}