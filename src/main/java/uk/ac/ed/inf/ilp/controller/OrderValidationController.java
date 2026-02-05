package uk.ac.ed.inf.ilp.controller;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;
import uk.ac.ed.inf.ilp.constants.OrderStatus;
import uk.ac.ed.inf.ilp.constants.OrderValidationCode;
import uk.ac.ed.inf.ilp.constants.SystemConstants;
import uk.ac.ed.inf.ilp.data.*;
import uk.ac.ed.inf.ilp.services.RestaurantClient;

@RestController
public class OrderValidationController {

    @PostMapping("/validateOrder")
    public ResponseEntity<OrderValidationResponse> validateOrder(@RequestBody Order orderRequest, HttpServletResponse response){

        RestaurantClient client = new RestaurantClient();
    
        //Variables
        int totalPrice = orderRequest.getPriceTotalInPence();
        int calculatedPrice = calculatePrice(orderRequest.getPizzasInOrder());

        String expiryDate = orderRequest.creditCardInformation.getCreditCardExpiry();
        String expiryMonth = expiryDate.substring(0, 2);
        String expiryYear = expiryDate.substring(3, 5);
        int currentYear = LocalDate.now().getYear() % 100;
        
        String cvv = orderRequest.creditCardInformation.getCvv();
        String creditCardNumber = orderRequest.creditCardInformation.getCreditCardNumber();

        List<String> restaurantList = getRestaurantList(orderRequest.getPizzasInOrder());
        List<String> uniqueRestaurantId = getUniqueRestaurants(restaurantList);
        Set<String> uniqueEntries = new HashSet<>(uniqueRestaurantId);

        List<OrderContent> orders = orderRequest.getPizzasInOrder();
        List<String> orderList = new ArrayList<>();
        
        for (OrderContent order : orders){
            orderList.add(order.getName());
        }

        List<MenuItems> menuItems = client.getAllMenuItems();
        List<Restaurants> restaurants = client.getRestaurants();

        
        DayOfWeek day = orderRequest.getOrderDate().getDayOfWeek();

        List<String> openingDays = new ArrayList<>();

        if (!orderList.isEmpty()){
            openingDays = searchForRestaurantOpeningDays(orderList.get(0), restaurants); //In case of an empty order list (to prevent error)
        }
              

        //Checks for if order is empty
        if(orderRequest.pizzasInOrder.isEmpty()){
            return buildResult(OrderStatus.INVALID, OrderValidationCode.EMPTY_ORDER);
        }

        //Check if there are too many orders
        if(orderRequest.pizzasInOrder.size() > SystemConstants.MAX_PIZZAS_PER_ORDER){
            return buildResult(OrderStatus.INVALID, OrderValidationCode.MAX_PIZZA_COUNT_EXCEEDED);
        }

        //Checks that the order charge price is valid
        if (totalPrice != calculatedPrice + SystemConstants.ORDER_CHARGE_IN_PENCE){
            return buildResult(OrderStatus.INVALID, OrderValidationCode.TOTAL_INCORRECT);
        }

        //Checks that the order item is actually a valid item on the menu
        for (String name : restaurantList){

            Boolean itemNameCheck = false;
            
            for (MenuItems item : menuItems){
                if(item.getItemName().equals(name)){
                    itemNameCheck = true;              
                }
            } 
            
            if (itemNameCheck == false){
                return buildResult(OrderStatus.INVALID, OrderValidationCode.PIZZA_NOT_DEFINED);
            }   
        }

        //Checks that the pizzas are only 
        if (uniqueEntries.size() > 1){
            return buildResult(OrderStatus.INVALID, OrderValidationCode.PIZZA_FROM_MULTIPLE_RESTAURANTS);
        }

        //Checks that the restaurant is open
        if (!checkOpeningDay(day, openingDays)){
            return buildResult(OrderStatus.INVALID, OrderValidationCode.RESTAURANT_CLOSED);
        }

        //Checks that the price of the menu items is valid
        if (!checkPriceMatch(orders, menuItems)){
            return buildResult(OrderStatus.INVALID, OrderValidationCode.PRICE_FOR_PIZZA_INVALID);
        }

        //Checks that the expiry date is valid
        if (Integer.parseInt(expiryMonth) > 12 || Integer.parseInt(expiryMonth) < 1 || Integer.parseInt(expiryYear) < currentYear){
            return buildResult(OrderStatus.INVALID, OrderValidationCode.EXPIRY_DATE_INVALID);
        }

        //Checks that the CVV is valid
        if (cvv.length() != 3){
            return buildResult(OrderStatus.INVALID,OrderValidationCode.CVV_INVALID);
        }

        //Checks that the card number is valid
        if (creditCardNumber.length() != 16){
            return buildResult(OrderStatus.INVALID, OrderValidationCode.CARD_NUMBER_INVALID);
        }

        
        //If everything is valid then return a valid response
        response.setStatus(HttpServletResponse.SC_OK);

        return buildResult(OrderStatus.VALID, OrderValidationCode.NO_ERROR);

    }

    //Helper functions
        
    // Calculate the price of the orders
    private int calculatePrice(List<OrderContent> pizzasInOrder){
    
        return pizzasInOrder.stream().mapToInt(OrderContent::getPriceInPence).sum();
    }

    // Get the list of restaurants
    private List<String> getRestaurantList(List<OrderContent> pizzasInOrder){

        return pizzasInOrder.stream().map(OrderContent::getName).collect(Collectors.toList());
    }

    //Get a list of all the unique restaurants
    private List<String> getUniqueRestaurants(List<String> orderNames){
        
        List<String> temp = new ArrayList<>();

        for (String names : orderNames){
            temp.add(names.substring(0, 2));
        }

        return temp;
    }
    
    //Builds the result to be in the specified format
    private ResponseEntity<OrderValidationResponse> buildResult(OrderStatus orderStatus, OrderValidationCode orderValidationCode){
        OrderValidationResponse result = new OrderValidationResponse();

        result.orderStatus = orderStatus.toString();
        result.orderValidationCode = orderValidationCode.toString();

        return ResponseEntity.ok(result);
    }

    //Searches for the restaurant based in an order item
    private List<String> searchForRestaurantOpeningDays(String itemName, List<Restaurants> restaurantList){

        for (Restaurants restaurant : restaurantList){

            for (MenuItems menuItems : restaurant.getMenu()){

                    if (menuItems.getItemName().equals(itemName)){

                        return restaurant.getOpeningDays();
                    }
            }
        }

        return null;
    }

    //Checks that the restaurant is open
    private boolean checkOpeningDay(DayOfWeek dayToCheck, List<String> openingDays){

        for(String day : openingDays){

            if (dayToCheck.toString().equals(day)){
                return true;
            }
        }

        return false;
    }

    //Checks that the price matches
    private boolean checkPriceMatch(List<OrderContent> orders, List<MenuItems> menuItems){

        for (OrderContent orderItem : orders){

            boolean priceMatch = false;

            for (MenuItems item : menuItems){

                if (item.getItemName().equals(orderItem.getName()) && item.getPrice() == orderItem.getPriceInPence()){
                    priceMatch = true;
                    break;
                }
            }

            if (!priceMatch){
                return false;
            }
        }

        return true;
    }
}
