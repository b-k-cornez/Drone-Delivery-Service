package uk.ac.ed.inf.ilp.services;

import java.util.List;

import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import uk.ac.ed.inf.ilp.data.Region;

public class NoFlyZoneClient {

    private final String noFlyZones = "https://ilp-rest-2024.azurewebsites.net/noFlyZones";

    public List<Region> getNoFlyZones(){

        RestTemplate restTemplate = new RestTemplate();

        String json = restTemplate.getForObject(noFlyZones, String.class);

    try {  

        //List<Areas> list = objectMapper.readValue(response, new TypeReference<List<Areas>>(){});

        ObjectMapper objectMapper = new ObjectMapper();
        
        return List.of(objectMapper.readValue(json, Region[].class));

    } catch (Exception e) {

        e.printStackTrace();

        throw new RuntimeException("Failed to fetch noFlyZones", e);
    }
}

}
