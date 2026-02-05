package uk.ac.ed.inf.ilp;

import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.client.RestTemplate;
import uk.ac.ed.inf.ilp.controller.OrderValidationController;
import uk.ac.ed.inf.ilp.data.Order;
import uk.ac.ed.inf.ilp.data.OrderValidationResponse;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;


@SpringBootTest
@AutoConfigureMockMvc
public class OrderValidationTest {

    private final String ordersEndpoint = "https://ilp-rest-2024.azurewebsites.net/orders";

    @Autowired
    OrderValidationController controller = new OrderValidationController();

    @TestFactory //Goes through all the provided orders and test that the output is valid
    public Collection<DynamicTest> getOrders() {

        Order[] orders = getTestCases();

        HttpServletResponse mockResponse = new MockHttpServletResponse();

        return Arrays.stream(orders)
                .map(order -> DynamicTest.dynamicTest(
                "Testing Order" + order.getOrderNo(),
                                () -> {
                                    ResponseEntity<OrderValidationResponse> response = controller.validateOrder(order, mockResponse);

                                    assertEquals(order.getOrderValidationCode(), response.getBody().getOrderValidationCode());
                                }

                        )).collect(Collectors.toList());
    }

    public Order[] getTestCases() {
        RestTemplate restTemplate = new RestTemplate();
        return restTemplate.getForObject(ordersEndpoint, Order[].class);
    }
}
