package uk.ac.ed.inf.ilp.controller;

import java.util.*;

import jakarta.servlet.http.HttpServletResponse;



import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import uk.ac.ed.inf.ilp.constants.DroneMovements;
import uk.ac.ed.inf.ilp.constants.OrderStatus;
import uk.ac.ed.inf.ilp.constants.SystemConstants;
import uk.ac.ed.inf.ilp.data.*;
import uk.ac.ed.inf.ilp.services.NoFlyZoneClient;
import uk.ac.ed.inf.ilp.services.RestaurantClient;

@RestController
public class CalcDeliveryPathController {

    private static final List<Double> ANGLES = Arrays.asList(
        DroneMovements.EAST, DroneMovements.EASTNORTHEAST, DroneMovements.NORTHEAST,
        DroneMovements.NORTNORTHHEAST, DroneMovements.NORTH, DroneMovements.NORTHNORTHWEST,
        DroneMovements.NORTHWEST, DroneMovements.WESTNORTHWEST, DroneMovements.WEST,
        DroneMovements.WESTSOUTHWEST, DroneMovements.SOUTHWEST, DroneMovements.SOUTHSOUTHWEST,
        DroneMovements.SOUTH, DroneMovements.SOUTHSOUTHEAST, DroneMovements.SOUTHEAST,
        DroneMovements.EASTSOUTHEAST
    );

    @PostMapping("/calcDeliveryPath")
    public List<Position> calcDeliveryPath(@RequestBody Order orderRequest, HttpServletResponse response){

        Position appletonTowerCoordinates = new Position();

        appletonTowerCoordinates.setLatitude(SystemConstants.APPLETON_LAT);
        appletonTowerCoordinates.setLongitude(SystemConstants.APPLETON_LNG);

        RestaurantClient client = new RestaurantClient();

        OrderValidationController orderValidationController = new OrderValidationController();

        List<Restaurants> restaurantList = client.getRestaurants();

        List<OrderContent> menuItems = orderRequest.getPizzasInOrder();

        List<String> menuList = new ArrayList<>();

        for (OrderContent item : menuItems){

            menuList.add(item.getName());
        }

        Position restaurantCoordinates = searchForRestaurantCoordinates(menuList.get(0), restaurantList);

        //Checks if the order is valid and if it is run through the A star algorithm
        if (Objects.equals(orderValidationController.validateOrder(orderRequest, response).getBody().getOrderStatus(), OrderStatus.VALID.toString())) {

            response.setStatus(HttpServletResponse.SC_OK);

            return aStar(restaurantCoordinates, appletonTowerCoordinates);

        } else {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

            return null;
        }
    }


    //Helper functions

    //The A star algorithm (as per the sudo code provided by the wiki)
    public List<Position> aStar(Position start, Position goal){

        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingDouble(Node::getFScore));
        Set<Node> closedSet = new HashSet<>();

        NoFlyZoneClient noFlyZoneClient = new NoFlyZoneClient();
        List<Region> invalidRegions = noFlyZoneClient.getNoFlyZones();


        Node startNode = new Node();
        startNode.setCurrentNode(start);
        startNode.setParentNode(null);
        startNode.setGScore(0);
        startNode.setFScore(startNode.getGScore() + heuristic(start, goal));

        openSet.add(startNode);

        while (!openSet.isEmpty()){

            Node current = openSet.poll();

            if (isCloseToPosition(current.getCurrentNode(), goal)){

                return reconstructPath(current);
            }

            closedSet.add(current);

            for (Node neighbour : neighbours(current, goal)){

                if (!isValid(neighbour.getCurrentNode(), invalidRegions)){

                    continue;
                }

                    if (closedSet.contains(neighbour)) {
                        continue; 
                    }
    
                    double tentativeGScore = current.getGScore() + 0.00015*0.9;
    
                    if (tentativeGScore < neighbour.getGScore()){
    
                        neighbour.setParentNode(current);
                        neighbour.setGScore(tentativeGScore);
                        neighbour.setFScore(tentativeGScore + heuristic(neighbour.getCurrentNode(), goal));
    
                        if (!openSet.contains(neighbour)){
                            openSet.add(neighbour);
    
                        }
                    }

                closedSet.add(neighbour);
            }
        }

        return null;
    }

    //Gets the entire path that was taken
    public List<Position> reconstructPath(Node current){
        
        List<Position> path = new ArrayList();

        while(current.getParentNode() != null){ //Goes through all nodes until first node is reached

            path.add(current.getCurrentNode());
            current = current.getParentNode();
        }

        Collections.reverse(path);
        return path;
    }

    //Chosen heuristic (so it can be changed if needed)
    private double heuristic(Position initial, Position goal){

        return euclideanDistance(initial, goal);
    }

    //Calculates the neighbouring nodes based on each of the angles (one of the 16 compass directions)
    private List<Node> neighbours(Node node, Position goal){

        List<Node> neighbourList = new ArrayList<>();

        Position currentNode = node.getCurrentNode();

        for (double angle : ANGLES){

            Position neighbour = nextNodePos(currentNode, angle);

            Node neighbouringNode = new Node();

            neighbouringNode.setCurrentNode(neighbour);
            neighbouringNode.setParentNode(node);
            neighbouringNode.setGScore(node.getGScore() + SystemConstants.DRONE_MOVE_DISTANCE);
            neighbouringNode.setFScore(neighbouringNode.getGScore() + heuristic(neighbour, goal));

            neighbourList.add(neighbouringNode);        
        }

        return neighbourList;
    }

    //Checks that the drone is close to the goal
    private boolean isCloseToPosition(Position current, Position goal){

        return euclideanDistance(current, goal) < SystemConstants.DRONE_IS_CLOSE_DISTANCE;
    }

    //Calculates the position for the next position based on the angle
    private Position nextNodePos(Position pos, Double angle) {

        Position newPosition = new Position();
        Double diff_lat = SystemConstants.DRONE_MOVE_DISTANCE * Math.sin(Math.toRadians(angle));
        Double diff_lon = SystemConstants.DRONE_MOVE_DISTANCE * Math.cos(Math.toRadians(angle));

        newPosition.setLatitude(pos.getLatitude() + diff_lat);
        newPosition.setLongitude(pos.getLongitude() + diff_lon);

        return newPosition;
    }

    //Calculates the Euclidean Distance
    private double euclideanDistance(Position a, Position b){

        return Math.sqrt(Math.pow(a.getLongitude() - b.getLongitude(), 2) + Math.pow(a.getLatitude() - b.getLatitude(), 2));
    }


    //Search for the position of the restaurant
    private Position searchForRestaurantCoordinates(String itemName, List<Restaurants> restaurantList){

            for (Restaurants restaurant : restaurantList){

                for (MenuItems menuItems : restaurant.getMenu()){

                        if (menuItems.getItemName().equals(itemName)){

                            return restaurant.getLocation();
                        }
                }
            }

        return null;
    }

    //Makes sure the position is not in any of the invalid regions
    private boolean isValid(Position pos, List<Region> invalidList){

        InRegionController inRegionController = new InRegionController();

        for (Region area : invalidList){

            if (inRegionController.isInside(area.getVertices(), pos.getLatitude(), pos.getLongitude())){

                return false;
            } 
        }

        return true;        
    }


}
