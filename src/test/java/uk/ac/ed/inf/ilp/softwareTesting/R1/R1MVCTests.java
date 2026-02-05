package uk.ac.ed.inf.ilp.softwareTesting.R1;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.ed.inf.ilp.data.AngRequest;
import uk.ac.ed.inf.ilp.data.Position;
import uk.ac.ed.inf.ilp.data.RegRequest;
import uk.ac.ed.inf.ilp.data.Region;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
public class R1MVCTests {

    private static final double STEP = 0.00015;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    //Fixed length movement tests

    //Returns moved position
    @Test
    void returnsMovedPositionTest() throws Exception {
        Position start = new Position();
        start.setLongitude(-3.192473);
        start.setLatitude(55.946200);

        AngRequest req = new AngRequest();
        req.setStart(start);
        req.setAngle(90.0);

        String json = objectMapper.writeValueAsString(req);

        String body = mockMvc.perform(
                        post("/nextPosition")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Position moved = objectMapper.readValue(body, Position.class);

        assertEquals(-3.192473, moved.getLongitude(), 1e-9);
        assertEquals(55.946200 + STEP, moved.getLatitude(), 1e-9);
    }

    //Returns Bad Request
    @Test
    void invalidAngleTest() throws Exception {
        Position start = new Position();
        start.setLongitude(-3.192473);
        start.setLatitude(55.946200);

        AngRequest req = new AngRequest();
        req.setStart(start);
        req.setAngle(-1.0);

        String json = objectMapper.writeValueAsString(req);

        mockMvc.perform(
                        post("/nextPosition")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest());
    }

    //Returns Bad Request
    @Test
    void nullStartTest() throws Exception {
        AngRequest req = new AngRequest();
        req.setStart(null);
        req.setAngle(90.0);

        String json = objectMapper.writeValueAsString(req);

        mockMvc.perform(
                        post("/nextPosition")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest());
    }

    //Point is within region

        //Returns true
        @Test
        void pointInsideTest() throws Exception {
            Region region = makeCentralAreaRegion();

            Position inside = new Position();
            inside.setLongitude(-3.188000);
            inside.setLatitude(55.946300);

            RegRequest req = new RegRequest();
            req.setRegion(region);
            req.setPosition(inside);

            String json = objectMapper.writeValueAsString(req);

            String body = mockMvc.perform(
                            post("/isInRegion")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(json)
                    )
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

        Boolean result = objectMapper.readValue(body, Boolean.class);
        assertTrue(result);
    }

    //Returns false
    @Test
    void pointOutsideRegionTest() throws Exception {
        Region region = makeCentralAreaRegion();

        Position outside = new Position();
        outside.setLongitude(-3.193000);
        outside.setLatitude(55.946250);

        RegRequest req = new RegRequest();
        req.setRegion(region);
        req.setPosition(outside);

        String json = objectMapper.writeValueAsString(req);

        String body = mockMvc.perform(
                        post("/isInRegion")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Boolean result = objectMapper.readValue(body, Boolean.class);
        assertFalse(result);
    }

    //Returns bad request
    @Test
    void notClosedPolygonTest() throws Exception {

        Region region = new Region();
        region.setName("NotClosed");

        List<Position> verts = new ArrayList<>();
        Position a = new Position(); a.setLongitude(-3.0); a.setLatitude(55.0);
        Position b = new Position(); b.setLongitude(-3.1); b.setLatitude(55.0);
        Position c = new Position(); c.setLongitude(-3.1); c.setLatitude(55.1);
        Position d = new Position(); d.setLongitude(-3.0); d.setLatitude(55.1);

        verts.add(a); verts.add(b); verts.add(c); verts.add(d);

        region.setVertices(verts);

        RegRequest req = new RegRequest();
        req.setRegion(region);
        req.setPosition(a);

        String json = objectMapper.writeValueAsString(req);

        mockMvc.perform(
                        post("/isInRegion")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest());
    }

    //Returns bad request
    @Test
    void nullPositionTest() throws Exception {
        Region region = makeCentralAreaRegion();

        RegRequest req = new RegRequest();
        req.setRegion(region);
        req.setPosition(null);

        String json = objectMapper.writeValueAsString(req);

        mockMvc.perform(
                        post("/isInRegion")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json)
                )
                .andExpect(status().isBadRequest());
        }

    //Helper Functions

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
        pos5.setLatitude(55.946233); // closure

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
