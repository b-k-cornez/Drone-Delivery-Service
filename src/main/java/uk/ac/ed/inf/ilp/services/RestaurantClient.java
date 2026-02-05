package uk.ac.ed.inf.ilp.services;

import java.util.ArrayList;
import java.util.List;


import org.apache.hc.client5.http.fluent.Request;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import uk.ac.ed.inf.ilp.data.MenuItems;
import uk.ac.ed.inf.ilp.data.Restaurants;

public class RestaurantClient {


    private final String restaurants = "https://ilp-rest-2024.azurewebsites.net/restaurants";

    public List<Restaurants> getRestaurants(){

        try {
            
            String response = Request.get(restaurants).execute().returnContent().asString();

            ObjectMapper objectMapper = new ObjectMapper();

            List<Restaurants> list = objectMapper.readValue(response, new TypeReference<List<Restaurants>>(){});

            return list;

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to fetch restaurants", e);
        }
        
    }


    public List<MenuItems> getAllMenuItems() {
        List<Restaurants> restaurants = getRestaurants(); // Get the list of restaurants
        List<MenuItems> allMenuItems = new ArrayList<>();

        // Iterate over each restaurant and collect its menu items
        for (Restaurants restaurant : restaurants) {
            allMenuItems.addAll(restaurant.getMenu()); // Add all menu items from the current restaurant
        }

        return allMenuItems;
    }
    



}
