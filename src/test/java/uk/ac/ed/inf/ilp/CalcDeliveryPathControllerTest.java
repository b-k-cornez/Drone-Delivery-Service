package uk.ac.ed.inf.ilp;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import uk.ac.ed.inf.ilp.constants.OrderStatus;
import uk.ac.ed.inf.ilp.controller.OrderValidationController;
import uk.ac.ed.inf.ilp.data.*;

import java.time.LocalDate;

@SpringBootTest
@AutoConfigureMockMvc
public class CalcDeliveryPathControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderValidationController orderValidationController;

    @Test //Tests that an invalid order wil return a 400 error
    public void testCalcDeliveryPath_InvalidOrder() throws Exception {
        // Setup invalid order response
        when(orderValidationController.validateOrder(any(), any()))
                .thenReturn(new ResponseEntity<>(createInvalidOrderValidationResponse(), HttpStatus.BAD_REQUEST));

        LocalDate currentDate = LocalDate.now();

        mockMvc.perform(post("/calcDeliveryPath")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"pizzasInOrder\": [{\"name\": \"Pizza\"}], \"creditCardInformation\": { \"creditCardNumber\": \"1234567890123456\", \"creditCardExpiry\": \"12/25\", \"cvv\": \"123\" }, \"orderDate\": \"" + currentDate + "\" }"))
                .andExpect(status().isBadRequest());  // Expect Bad Request if the order is invalid
    }

    // Create invalid order validation response
    private OrderValidationResponse createInvalidOrderValidationResponse() {
        OrderValidationResponse response = new OrderValidationResponse();
        response.setOrderStatus(OrderStatus.INVALID.toString());
        return response;
    }
}
