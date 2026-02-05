package uk.ac.ed.inf.ilp.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;
import uk.ac.ed.inf.ilp.data.*;
import uk.ac.ed.inf.ilp.services.CentralAreaClient;
import uk.ac.ed.inf.ilp.services.NoFlyZoneClient;

@RestController
public class DeliveryPathAsGeoJsonController {

    @PostMapping("/calcDeliveryPathAsGeoJson")
    public GeoJsonResponse calcDeliveryPathAsGeoJson(@RequestBody Order orderRequest, HttpServletResponse response){

        //Variables
        GeoJsonResponse geoJsonResponse = new GeoJsonResponse();
        CalcDeliveryPathController calcDeliveryPathController = new CalcDeliveryPathController();
        NoFlyZoneClient noFlyZoneClient = new NoFlyZoneClient();
        CentralAreaClient centralAreaClient = new CentralAreaClient();

        List<Position> result = calcDeliveryPathController.calcDeliveryPath(orderRequest, response);

        geoJsonResponse.setType("GeometryCollection");

        //Path in coordinates
        Geometries pathGeometries = new Geometries();
        pathGeometries.setGeometryType("LineString");
        pathGeometries.setCoordinates(positionToList(result));

        //Getting list of all the geometries to put in here (with the path added first)
        List<Geometries> geometriesList = new ArrayList<>();
        geometriesList.add(pathGeometries);

        //Loop going through all the no fly zones
        for (Region region : noFlyZoneClient.getNoFlyZones()) {
            Geometries regionGeometry = new Geometries();
            regionGeometry.setGeometryType("Polygon");
        
            //Get the vertices of the region
            List<Position> verticesWithClosure = new ArrayList<>(region.getVertices());
            if (!verticesWithClosure.isEmpty()) {
                verticesWithClosure.add(verticesWithClosure.get(0)); // Add first vertex to close the polygon
            }
        
            regionGeometry.setCoordinates(List.of(positionToList(verticesWithClosure)));
        
            //Adding the geometry to the geometries list
            geometriesList.add(regionGeometry);
        }


        for (Region area : centralAreaClient.getCentralArea()){

            Geometries regionGeometry = new Geometries();
            regionGeometry.setGeometryType("Polygon");

            List<Position> verticesWithClosure = new ArrayList<>(area.getVertices());
            if (!verticesWithClosure.isEmpty()) {
                verticesWithClosure.add(verticesWithClosure.get(0)); // Add first vertex to close the polygon
            }

            regionGeometry.setCoordinates(List.of(positionToList(verticesWithClosure)));

            geometriesList.add(regionGeometry);
        }


        geoJsonResponse.setGeometries(geometriesList);

        return geoJsonResponse;
    }

    //Helper functions

    //Converting the positions into the correct format
    public List<List<Double>> positionToList(List<Position> positions){

        List<List<Double>> list = new ArrayList<>();

        for (Position pos : positions){
            list.add(List.of(pos.getLongitude(), pos.getLatitude()));
        }

        return list;
    }

}
