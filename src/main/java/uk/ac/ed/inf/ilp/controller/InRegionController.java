package uk.ac.ed.inf.ilp.controller;

import java.awt.geom.Path2D;
import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;
import uk.ac.ed.inf.ilp.data.Position;
import uk.ac.ed.inf.ilp.data.RegRequest;
import uk.ac.ed.inf.ilp.data.Region;

@RestController
public class InRegionController {

    //Checks that the region is valid using the helper methods
    @PostMapping("/isInRegion")
    public Boolean isInRegion(@RequestBody RegRequest pos, HttpServletResponse response) {

        //Check for invalid position or that position vertices are empty
        if (pos == null || pos.region == null || pos.position == null || pos.region.getVertices().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return false;
        }

        //Check for if the region is a polygon
        if (isPolygon(pos.region)) {
            response.setStatus(HttpServletResponse.SC_OK);
            return isInside(pos.region.getVertices(), pos.position.getLatitude(), pos.position.getLongitude());

        } else {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return false;
        }
    }

    //Checks that the vertices make a polygon
    public boolean isPolygon(Region vertices) {
        List<Position> vertices_list = vertices.getVertices();
        
        if (vertices_list == null || vertices.getVertices() == null || vertices_list.size() < 4) {
            return false;
        }

        Position first = vertices_list.get(0);
        Position last = vertices_list.get(vertices_list.size() - 1);

        return first.getLongitude() == last.getLongitude() && 
               first.getLatitude() == last.getLatitude();
    }

    //Helper functions

    //Checks if the point is inside a polygon using Path2D
    public boolean isInside(List<Position> vertices_list, Double lat, Double lng) {

        Path2D path = new Path2D.Double();
         
        Position first = vertices_list.get(0);
        path.moveTo(first.getLongitude(), first.getLatitude());
        
        for (int i = 1; i < vertices_list.size(); i++) {
            Position current = vertices_list.get(i);
            path.lineTo(current.getLongitude(), current.getLatitude());
        }
        
        path.closePath();
        
        return path.contains(lng, lat);
    }
}