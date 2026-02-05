package uk.ac.ed.inf.ilp.services;

import java.util.List;

import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import uk.ac.ed.inf.ilp.data.Region;

public class CentralAreaClient {

    private final String centralArea = "https://ilp-rest-2024.azurewebsites.net/centralArea";

    public List<Region> getCentralArea(){

        RestTemplate restTemplate = new RestTemplate();

        String json = restTemplate.getForObject(centralArea, String.class);

    try {  

        ObjectMapper objectMapper = new ObjectMapper();
        
        return List.of(objectMapper.readValue(json, Region.class));

    } catch (Exception e) {

        e.printStackTrace();

        throw new RuntimeException("Failed to fetch centralArea", e);
    }

    }
}
