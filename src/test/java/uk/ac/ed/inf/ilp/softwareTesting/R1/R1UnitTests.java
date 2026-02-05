package uk.ac.ed.inf.ilp.softwareTesting.R1;

import jakarta.servlet.http.HttpServletResponse;
import junit.framework.TestCase;
import uk.ac.ed.inf.ilp.controller.GeneralController;
import uk.ac.ed.inf.ilp.controller.InRegionController;
import uk.ac.ed.inf.ilp.data.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.Mockito.mock;

public class R1UnitTests extends TestCase {

    private static final double STEP = 0.00015;

    private GeneralController controller;
    private InRegionController inRegionController;

    protected void setUp(){
        controller = new GeneralController();
        inRegionController = new InRegionController();
    }

    //Check movements are a fixed length

    public void testMovementLengthIsFixed() {
        // Test a few representative compass angles (including diagonals)
        double[] angles = {0.0, 90.0, 180.0, 270.0, 45.0, 135.0, 225.0, 315.0};

        for (double angle : angles) {
            Position start = new Position();
            start.setLongitude(-3.192473);
            start.setLatitude(55.946200);

            double lon0 = start.getLongitude();
            double lat0 = start.getLatitude();

            Position end = controller.nextPos(start, angle);

            double dLon = end.getLongitude() - lon0;
            double dLat = end.getLatitude() - lat0;

            double dist = Math.sqrt(dLon * dLon + dLat * dLat);

            assertEquals("Wrong step length for angle " + angle, STEP, dist, 1e-12);
        }
    }

    //Calculate the next position given an angle

    //Correct output
    public void testNextPosition1(){

        Position position = new Position();
        position.setLongitude(-3.192473);
        position.setLatitude(55.946200);

        double angle = 90;

        AngRequest positionWithAngle = new AngRequest();
        positionWithAngle.setStart(position);
        positionWithAngle.setAngle(angle);

        HttpServletResponse response = mock(HttpServletResponse.class);
        response.setStatus(HttpServletResponse.SC_OK);

        Position result = controller.nextPosition(positionWithAngle, response);

        assertEquals(-3.192473, result.getLongitude(), 1e-9);
        assertEquals(55.946350, result.getLatitude(), 1e-9);
    }

    //Null output
    public void testNextPosition2(){

        Position position = new Position();
        position.setLongitude(-3.192473);
        position.setLatitude(55.946200);

        double angle = -1;

        AngRequest positionWithAngle = new AngRequest();
        positionWithAngle.setStart(position);
        positionWithAngle.setAngle(angle);

        HttpServletResponse response = mock(HttpServletResponse.class);
        response.setStatus(HttpServletResponse.SC_OK);

        Position result = controller.nextPosition(positionWithAngle, response);

        assertEquals(null, result);
    }

    //Null output
    public void testNextPosition3(){

        Position position = new Position();
        position.setLongitude(-3.192473);
        position.setLatitude(55.946200);

        double angle = 361;

        AngRequest positionWithAngle = new AngRequest();
        positionWithAngle.setStart(position);
        positionWithAngle.setAngle(angle);

        HttpServletResponse response = mock(HttpServletResponse.class);
        response.setStatus(HttpServletResponse.SC_OK);

        Position result = controller.nextPosition(positionWithAngle, response);

        assertEquals(null, result);
    }

    //Determine whether a point lies within a region

    //Not inside region
    public void testInRegion1(){

        Position testPosition = new Position();
        testPosition.setLongitude(1.234);
        testPosition.setLatitude(1.222);


        //Positions
        Position pos1 = new Position();
        pos1.setLongitude(-3.192473);
        pos1.setLatitude(55.946233);
        Position pos2 = new Position();
        pos2.setLongitude(-3.192473);
        pos2.setLatitude(55.9462617);
        Position pos3 = new Position();
        pos3.setLongitude(-3.184319);
        pos3.setLatitude(55.946617);
        Position pos4 = new Position();
        pos4.setLongitude(-3.184319);
        pos4.setLatitude(55.946233);
        Position pos5 = new Position();
        pos5.setLongitude(-3.192473);
        pos5.setLatitude(55.946233);

        //Position list
        List<Position> positions = new ArrayList<>();
        positions.add(pos1);
        positions.add(pos2);
        positions.add(pos3);
        positions.add(pos4);
        positions.add(pos5);

        HttpServletResponse response = mock(HttpServletResponse.class);
        response.setStatus(HttpServletResponse.SC_OK);

        Region region = new Region();
        region.setVertices(positions);

        region.setName("Central Area");

        RegRequest testRegion = new RegRequest();
        testRegion.setRegion(region);
        testRegion.setPosition(testPosition);

        boolean testIsInside = inRegionController.isInRegion(testRegion, response);

        assertFalse(testIsInside);
    }

    //Inside region
    public void testInRegion2() {

        Position testPosition = new Position();
        testPosition.setLongitude(-3.188000);
        testPosition.setLatitude(55.946300);

        Region region = makeCentralAreaRegion();

        RegRequest req = new RegRequest();
        req.setRegion(region);
        req.setPosition(testPosition);

        HttpServletResponse response = mock(HttpServletResponse.class);

        boolean isInside = inRegionController.isInRegion(req, response);

        assertTrue(isInside);
    }

    //Not inside region
    public void testInRegion3(){
        Position testPosition = new Position();
        testPosition.setLongitude(-3.193000); // slightly west of min longitude (-3.192473)
        testPosition.setLatitude(55.946250);  // close in latitude

        Region region = makeCentralAreaRegion();

        RegRequest req = new RegRequest();
        req.setRegion(region);
        req.setPosition(testPosition);

        HttpServletResponse response = mock(HttpServletResponse.class);

        boolean isInside = inRegionController.isInRegion(req, response);

        assertFalse(isInside);
    }


    //Helpers

    private Region makeCentralAreaRegion() {
        Position pos1 = new Position();
        pos1.setLongitude(-3.192473);
        pos1.setLatitude(55.946233);

        Position pos2 = new Position();
        pos2.setLongitude(-3.192473);
        pos2.setLatitude(55.9462617);

        Position pos3 = new Position();
        pos3.setLongitude(-3.184319);
        pos3.setLatitude(55.946617);

        Position pos4 = new Position();
        pos4.setLongitude(-3.184319);
        pos4.setLatitude(55.946233);

        Position pos5 = new Position();
        pos5.setLongitude(-3.192473);
        pos5.setLatitude(55.946233);

        List<Position> vertices = new ArrayList<>();
        vertices.add(pos1);
        vertices.add(pos2);
        vertices.add(pos3);
        vertices.add(pos4);
        vertices.add(pos5);

        Region region = new Region();
        region.setName("Central Area");
        region.setVertices(vertices);
        return region;
    }


}
