package uk.ac.ed.inf.ilp;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.ed.inf.ilp.data.AngRequest;
import uk.ac.ed.inf.ilp.data.PosRequest;
import uk.ac.ed.inf.ilp.data.Position;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
public class GeneralControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test //Test for when the request body is empty
    public void testDistanceTo_EmptyRequest() throws Exception {
        // Create an invalid PosRequest (missing positions)
        PosRequest request = new PosRequest();

        // Perform the request and check the response
        mockMvc.perform(post("/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test //Testing for scenario where one position is valid but the other one isn't
    public void testDistanceTo_OneValidOneInvalid() throws Exception {

        PosRequest request = new PosRequest();

        Position position1 = new Position();
        position1.setLongitude(80);
        position1.setLatitude(90);

        request.setPosition1(position1);

        mockMvc.perform(post("/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test //Testing for filled positions that are invalid (outside of position boundary, etc.)
    public void testDistanceTo_InvalidPositions() throws Exception {
        PosRequest request = new PosRequest();

        Position position1 = new Position();
        position1.setLongitude(181);
        position1.setLatitude(91);

        Position position2 = new Position();
        position2.setLongitude(181);
        position2.setLatitude(91);

        mockMvc.perform(post("/distanceTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test //Test for when the request is empty
    public void testIsCloseTo_EmptyRequest() throws Exception {
        PosRequest request = new PosRequest();

        mockMvc.perform(post("/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test //Testing for scenario where one position is valid but the other one isn't
    public void testIsCloseTo_OneValidOneInvalid() throws Exception {
        PosRequest request = new PosRequest();

        Position position1 = new Position();
        position1.setLongitude(80);
        position1.setLatitude(90);

        mockMvc.perform(post("/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test //Testing for filled positions that are invalid (outside of position boundary, etc.)
    public void testIsCloseTo_InvalidPositions() throws Exception {
        PosRequest request = new PosRequest();

        Position position1 = new Position();
        position1.setLongitude(181);
        position1.setLatitude(91);

        Position position2 = new Position();
        position2.setLongitude(-181);
        position2.setLatitude(-91);

        mockMvc.perform(post("/isCloseTo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test //Test for when the request body is empty
    public void testNextPosition_EmptyRequest() throws Exception {

        AngRequest request = new AngRequest();

        mockMvc.perform(post("/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

    }

    @Test //Test when the angle is invalid
    public void testNextPosition_InvalidAngle() throws Exception {

        AngRequest request = new AngRequest();

        Position position = new Position();
        position.setLongitude(180);
        position.setLatitude(90);

        request.setAngle(361);
        request.setStart(position);

        mockMvc.perform(post("/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test //Test for when the position is invalid
    public void testNextPosition_InvalidPosition() throws Exception {

        AngRequest request = new AngRequest();

        Position position = new Position();
        position.setLongitude(180);
        position.setLatitude(91);

        request.setAngle(360);
        request.setStart(position);

        mockMvc.perform(post("/nextPosition")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

    }

 //testing more

}
