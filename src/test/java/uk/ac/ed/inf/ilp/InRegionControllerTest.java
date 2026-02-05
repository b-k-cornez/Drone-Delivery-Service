package uk.ac.ed.inf.ilp;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.ed.inf.ilp.data.*;

import java.util.Arrays;
import java.util.List;

@SpringBootTest
@AutoConfigureMockMvc
public class InRegionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test //Test for when point is inside polygon
    public void testIsInRegion_ValidPositionInsidePolygon() throws Exception {

        Region region = new Region();
        region.setVertices(createPolygonVertices());

        Position position = new Position();
        position.setLatitude(55.944425); // Inside the polygon
        position.setLongitude(-3.1884);

        RegRequest request = new RegRequest();
        request.setRegion(region);
        request.setPosition(position);

        //Perform a mock request
        mockMvc.perform(post("/isInRegion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("true")); // Expect true because the point is inside the polygon
    }

    @Test //Test for when point is outside polygon
    public void testIsInRegion_PositionOutsidePolygon() throws Exception {

        Region region = new Region();
        region.setVertices(createPolygonVertices());

        Position position = new Position();
        position.setLatitude(55.944550); // Outside the polygon
        position.setLongitude(-3.1885);

        RegRequest request = new RegRequest();
        request.setRegion(region);
        request.setPosition(position);

        //Perform a mock request
        mockMvc.perform(post("/isInRegion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("false")); // Expect false because the point is outside the polygon
    }

    @Test //Test for when the region provided id invalid
    public void testIsInRegion_InvalidRegion() throws Exception {

        Region region = new Region();

        Position position1 = new Position();
        position1.setLatitude(55.944425);
        position1.setLongitude(-3.1885);

        Position position2 = new Position();
        position2.setLatitude(55.944550);
        position2.setLongitude(-3.1885);

        region.setVertices(Arrays.asList(position1, position2));

        Position position = new Position();
        position.setLatitude(55.944425); // Inside a region that is invalid (2 vertices)

        RegRequest request = new RegRequest();
        request.setRegion(region);
        request.setPosition(position);

        //Perform a mock request
        mockMvc.perform(post("/isInRegion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())  // Expect 400 because the region is invalid
                .andExpect(content().string("false"));
    }

    @Test //Test for when the request body is invalid
    public void testIsInRegion_InvalidRequestBody() throws Exception {

        RegRequest request = new RegRequest();  // No region or position

        //Perform a mock request
        mockMvc.perform(post("/isInRegion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())  // Expect 400 because the body is invalid
                .andExpect(content().string("false"));
    }

    private List<Position> createPolygonVertices() {
        // Ensure the Position objects are instantiated before setting properties
        Position p1 = new Position();
        p1.setLatitude(55.944425);
        p1.setLongitude(-3.1884);

        Position p2 = new Position();
        p2.setLatitude(55.9445);
        p2.setLongitude(-3.1884);

        Position p3 = new Position();
        p3.setLatitude(55.9445);
        p3.setLongitude(-3.1882);

        Position p4 = new Position();
        p4.setLatitude(55.944425);
        p4.setLongitude(-3.1882);

        Position p5 = new Position();
        p5.setLatitude(55.944425);
        p5.setLongitude(-3.1884); // Closing the polygon

        return Arrays.asList(p1, p2, p3, p4, p5);
    }
}
