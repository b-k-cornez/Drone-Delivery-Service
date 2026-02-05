package uk.ac.ed.inf.ilp.controller;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;

import uk.ac.ed.inf.ilp.data.AngRequest;
import uk.ac.ed.inf.ilp.data.PosRequest;
import uk.ac.ed.inf.ilp.data.Position;

@RestController
public class GeneralController { 

    @GetMapping("/isAlive")
    public boolean isAlive(){
        return true;
    }

    @GetMapping("/studentId/{name}")
    public String studentId(@PathVariable String name, HttpServletResponse response){
        if (name.isEmpty()){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return "name cannot be empty";
        }
        if (name.equalsIgnoreCase("Bevan")) {
            response.setStatus(HttpServletResponse.SC_OK);
            return "s2295106";
        } else {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return "Name not found";
        }
    }

    @PostMapping("/distanceTo")
    public double distanceTo(@RequestBody PosRequest pos, HttpServletResponse response){

        //Checks the positions is not null
        if (pos == null || pos.position1 == null || pos.position2 == null){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return Double.NaN;
        }

        Position pos1 = pos.position1;
        Position pos2 = pos.position2;

        //Position check
        if (checkLatLng(pos1) || checkLatLng(pos2)){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return Double.NaN;
        }

        response.setStatus(HttpServletResponse.SC_OK);
        return calcDistance(pos.position1.getLongitude(), pos.position1.getLatitude(),
                pos.position2.getLongitude(), pos.position2.getLatitude());
    }


    @PostMapping("/isCloseTo")
    public boolean isCloseTo(@RequestBody PosRequest pos, HttpServletResponse response){

        //Checks the positions is not null
        if (pos == null || pos.position1 == null || pos.position2 == null){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return false;
        }

        Position pos1 = pos.position1;
        Position pos2 = pos.position2;

        //Checks the positions
        if (checkLatLng(pos1) || checkLatLng(pos2)){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return false;
        }

        response.setStatus(HttpServletResponse.SC_OK);
        return calcDistance(pos.position1.getLongitude(), pos.position1.getLatitude(),
                pos.position2.getLongitude(), pos.position2.getLatitude()) < 0.00015;
    }

    @PostMapping("/nextPosition")
    public Position nextPosition(@RequestBody AngRequest pos, HttpServletResponse response){

        //Position check
        if (pos == null || pos.start == null || checkLatLng(pos.start)){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return null;
        }

        //Angle check
        if (pos.angle < 0 ||  pos.angle > 360){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return null;

        }

        response.setStatus(HttpServletResponse.SC_OK);
        return nextPos(pos.start, pos.angle);

    }

    //Helper Functions

    //Calculates the distance (Euclidean)
    public double calcDistance(double x1, double y1, double x2, double y2) {
        return Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2));
    }

    //Calculates the next position given angle
    public Position nextPos(Position pos, Double angle) {
        Double diff_lat = 0.00015 * Math.sin(Math.toRadians(angle));
        Double diff_lon = 0.00015 * Math.cos(Math.toRadians(angle));
        pos.setLatitude(pos.getLatitude() + diff_lat);
        pos.setLongitude(pos.getLongitude() + diff_lon);

        return pos;
    }

    //Checks that the lat and lng are valid
    public boolean checkLatLng(Position pos){
        return  pos.getLatitude() < -90 || pos.getLongitude() > 90 ||
                pos.getLongitude() < -180 || pos.getLatitude() > 180;
    }
    
}
