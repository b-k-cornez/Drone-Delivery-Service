package uk.ac.ed.inf.ilp.softwareTesting.R1;

import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.ac.ed.inf.ilp.controller.GeneralController;
import uk.ac.ed.inf.ilp.controller.InRegionController;
import uk.ac.ed.inf.ilp.data.AngRequest;
import uk.ac.ed.inf.ilp.data.Position;
import uk.ac.ed.inf.ilp.data.RegRequest;
import uk.ac.ed.inf.ilp.data.Region;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class R1MockTests {

    @Mock
    private HttpServletResponse response;

    @Spy
    @InjectMocks
    private GeneralController controller;

    @Test
    void nextPosition_validInput_setsOk_andDelegatesToNextPos() {
        Position start = new Position();
        start.setLongitude(-3.192473);
        start.setLatitude(55.946200);

        AngRequest req = new AngRequest();
        req.setStart(start);
        req.setAngle(90.0);

        // Stub helper to isolate controller behaviour (status + delegation)
        Position expected = new Position();
        expected.setLongitude(-3.192473);
        expected.setLatitude(55.946350);

        doReturn(expected).when(controller).nextPos(start, 90.0);

        Position result = controller.nextPosition(req, response);

        assertSame(expected, result);
        verify(response).setStatus(HttpServletResponse.SC_OK);
        verify(controller).nextPos(start, 90.0);
    }

    @Test
    void nextPosition_invalidAngle_setsBadRequest_andDoesNotCallNextPos() {
        Position start = new Position();
        start.setLongitude(-3.192473);
        start.setLatitude(55.946200);

        AngRequest req = new AngRequest();
        req.setStart(start);
        req.setAngle(-1.0); // invalid per controller

        Position result = controller.nextPosition(req, response);

        assertNull(result);
        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        verify(controller, never()).nextPos(any(Position.class), anyDouble());
    }

    @Test
    void nextPosition_nullStart_setsBadRequest_andDoesNotCallNextPos() {
        AngRequest req = new AngRequest();
        req.setStart(null);   // invalid per controller
        req.setAngle(90.0);

        Position result = controller.nextPosition(req, response);

        assertNull(result);
        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        verify(controller, never()).nextPos(any(Position.class), anyDouble());
    }

    //Determine if the point lies within a region

    @Test
    public void testIsInRegion_validPolygon_setsOk_andCallsIsInside() {
        InRegionController controller = spy(new InRegionController());
        HttpServletResponse response = mock(HttpServletResponse.class);

        // Minimal valid request objects (we’ll stub internal logic anyway)
        Region region = new Region();
        region.setVertices(new ArrayList<>()); // NOTE: must not be empty to pass first guard
        region.getVertices().add(new uk.ac.ed.inf.ilp.data.Position()); // dummy element

        RegRequest req = new RegRequest();
        req.setRegion(region);
        req.setPosition(new uk.ac.ed.inf.ilp.data.Position());

        // Stub helper checks:
        doReturn(true).when(controller).isPolygon(region);
        doReturn(true).when(controller).isInside(anyList(), anyDouble(), anyDouble());

        Boolean result = controller.isInRegion(req, response);

        assertTrue(result);
        verify(response).setStatus(HttpServletResponse.SC_OK);
        verify(controller).isPolygon(region);
        verify(controller).isInside(anyList(), anyDouble(), anyDouble());
    }

    @Test
    public void testIsInRegion_notPolygon_setsBadRequest_andDoesNotCallIsInside() {
        InRegionController controller = spy(new InRegionController());
        HttpServletResponse response = mock(HttpServletResponse.class);

        Region region = new Region();
        region.setVertices(new ArrayList<>());
        region.getVertices().add(new uk.ac.ed.inf.ilp.data.Position()); // non-empty

        RegRequest req = new RegRequest();
        req.setRegion(region);
        req.setPosition(new uk.ac.ed.inf.ilp.data.Position());

        doReturn(false).when(controller).isPolygon(region);

        Boolean result = controller.isInRegion(req, response);

        assertFalse(result);
        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        verify(controller).isPolygon(region);
        verify(controller, never()).isInside(anyList(), anyDouble(), anyDouble());
    }

    @Test
    public void testIsInRegion_nullRequest_setsBadRequest_andSkipsHelpers() {
        InRegionController controller = spy(new InRegionController());
        HttpServletResponse response = mock(HttpServletResponse.class);

        Boolean result = controller.isInRegion(null, response);

        assertFalse(result);
        verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
        verify(controller, never()).isPolygon(any());
        verify(controller, never()).isInside(anyList(), anyDouble(), anyDouble());
    }


}
