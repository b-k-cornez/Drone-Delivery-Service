package uk.ac.ed.inf.ilp.softwareTesting.R3;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedConstruction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import uk.ac.ed.inf.ilp.constants.OrderStatus;
import uk.ac.ed.inf.ilp.data.*;
import uk.ac.ed.inf.ilp.services.RestaurantClient;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class R3MVCTests {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;

    @Test
    void cardCardInformationValidTest() throws Exception {
        // Menu contains Pizza A
        Restaurants r = buildRestaurantWithMenu(List.of(menuItem("Pizza A", 1000)), -3.1910, 55.9440);

        Order order = baseOrder("1");
        order.setPizzasInOrder(List.of(pizza("Pizza A", 1000)));
        order.setPriceTotalInPence(1100);

        //Valid Card Number
        order.getCreditCardInformation().setCreditCardNumber("1234567891011123");

        try (MockedConstruction<RestaurantClient> mockedRC =
                     mockConstruction(RestaurantClient.class, (mock, ctx) -> {
                         when(mock.getAllMenuItems()).thenReturn(r.getMenu());
                         when(mock.getRestaurants()).thenReturn(List.of(r));
                     })
        ) {
            OrderValidationResponse resp = postValidateOrder(order);
            assertValid(resp);
        }
    }

    @Test
    void cardNumberInvalidTest() throws Exception {
        // Menu contains Pizza A
        Restaurants r = buildRestaurantWithMenu(List.of(menuItem("Pizza A", 1000)), -3.1910, 55.9440);

        Order order = baseOrder("1");
        order.setPizzasInOrder(List.of(pizza("Pizza A", 1000)));
        order.setPriceTotalInPence(1100);

        //Invalid Card Number
        order.getCreditCardInformation().setCreditCardNumber("123");

        try (MockedConstruction<RestaurantClient> mockedRC =
                     mockConstruction(RestaurantClient.class, (mock, ctx) -> {
                         when(mock.getAllMenuItems()).thenReturn(r.getMenu());
                         when(mock.getRestaurants()).thenReturn(List.of(r));
                     })
        ) {
            OrderValidationResponse resp = postValidateOrder(order);
            assertInvalid(resp, "CARD_NUMBER_INVALID");
        }
    }

    @Test
    void expiryDateInvalidTest() throws Exception {
        // Menu contains Pizza A
        Restaurants r = buildRestaurantWithMenu(List.of(menuItem("Pizza A", 1000)), -3.1910, 55.9440);

        Order order = baseOrder("1");
        order.setPizzasInOrder(List.of(pizza("Pizza A", 1000)));
        order.setPriceTotalInPence(1100);

        //Invalid Card Number
        order.getCreditCardInformation().setCreditCardExpiry("03/24");

        try (MockedConstruction<RestaurantClient> mockedRC =
                     mockConstruction(RestaurantClient.class, (mock, ctx) -> {
                         when(mock.getAllMenuItems()).thenReturn(r.getMenu());
                         when(mock.getRestaurants()).thenReturn(List.of(r));
                     })
        ) {
            OrderValidationResponse resp = postValidateOrder(order);
            assertInvalid(resp, "EXPIRY_DATE_INVALID");
        }
    }

    @Test
    void cVVInvalidTest() throws Exception {
        // Menu contains Pizza A
        Restaurants r = buildRestaurantWithMenu(List.of(menuItem("Pizza A", 1000)), -3.1910, 55.9440);

        Order order = baseOrder("1");
        order.setPizzasInOrder(List.of(pizza("Pizza A", 1000)));
        order.setPriceTotalInPence(1100);

        //Invalid Card Number
        order.getCreditCardInformation().setCvv("1999");

        try (MockedConstruction<RestaurantClient> mockedRC =
                     mockConstruction(RestaurantClient.class, (mock, ctx) -> {
                         when(mock.getAllMenuItems()).thenReturn(r.getMenu());
                         when(mock.getRestaurants()).thenReturn(List.of(r));
                     })
        ) {
            OrderValidationResponse resp = postValidateOrder(order);
            assertInvalid(resp, "CVV_INVALID");
        }
    }

    @Test
    void totalIncorrectTest() throws Exception {
        Restaurants r = buildRestaurantWithMenu(List.of(menuItem("Pizza A", 1000)), -3.1910, 55.9440);

        Order order = baseOrder("1");
        order.setPizzasInOrder(List.of(pizza("Pizza A", 1000)));

        //Incorrect total (should be 1100)
        order.setPriceTotalInPence(1000);

        try (MockedConstruction<RestaurantClient> mockedRC =
                     mockConstruction(RestaurantClient.class, (mock, ctx) -> {
                         when(mock.getAllMenuItems()).thenReturn(r.getMenu());
                         when(mock.getRestaurants()).thenReturn(List.of(r));
                     })
        ) {
            OrderValidationResponse resp = postValidateOrder(order);
            assertInvalid(resp, "TOTAL_INCORRECT");
        }
    }

    @Test
    void pizzaNotDefinedTest() throws Exception {
        Restaurants r = buildRestaurantWithMenu(List.of(menuItem("Pizza A", 1000)), -3.1910, 55.9440);

        Order order = baseOrder("1");
        order.setPizzasInOrder(List.of(pizza("Pizza DOES NOT EXIST", 1000)));
        order.setPriceTotalInPence(1100);

        try (MockedConstruction<RestaurantClient> mockedRC =
                     mockConstruction(RestaurantClient.class, (mock, ctx) -> {
                         // Only Pizza A exists in menu
                         when(mock.getAllMenuItems()).thenReturn(r.getMenu());
                         when(mock.getRestaurants()).thenReturn(List.of(r));
                     })
        ) {
            OrderValidationResponse resp = postValidateOrder(order);
            assertInvalid(resp, "PIZZA_NOT_DEFINED");
        }
    }

    @Test
    void pizzaFromMultipleRestaurantsTest() throws Exception {
        MenuItems aa = menuItem("AA Pizza", 500);
        MenuItems bb = menuItem("BB Pizza", 600);
        Restaurants r = buildRestaurantWithMenu(List.of(aa, bb), -3.1910, 55.9440);

        Order order = baseOrder("1");
        order.setPizzasInOrder(List.of(
                pizza("AA Pizza", 500),
                pizza("BB Pizza", 600)
        ));
        order.setPriceTotalInPence(500 + 600 + 100);

        try (MockedConstruction<RestaurantClient> mockedRC =
                     mockConstruction(RestaurantClient.class, (mock, ctx) -> {

                         when(mock.getAllMenuItems()).thenReturn(r.getMenu());
                         when(mock.getRestaurants()).thenReturn(List.of(r));
                     })
        ) {
            OrderValidationResponse resp = postValidateOrder(order);
            assertInvalid(resp, "PIZZA_FROM_MULTIPLE_RESTAURANTS");
        }
    }

    @Test
    void validOrderTest() throws Exception {
        Restaurants r = buildRestaurantWithMenu(List.of(menuItem("Pizza A", 1000)), -3.1910, 55.9440);

        Order order = baseOrder("1");
        order.setPizzasInOrder(List.of(pizza("Pizza A", 1000)));
        order.setPriceTotalInPence(1100);

        try (MockedConstruction<RestaurantClient> mockedRC =
                     mockConstruction(RestaurantClient.class, (mock, ctx) -> {
                         when(mock.getAllMenuItems()).thenReturn(r.getMenu());
                         when(mock.getRestaurants()).thenReturn(List.of(r));
                     })
        ) {
            OrderValidationResponse resp = postValidateOrder(order);
            assertValid(resp);
        }
    }

    @ParameterizedTest
    @MethodSource("invalidCardCases")
    void validateOrderInvalidCardFields(
            String cardNumber,
            String expiry,
            String cvv,
            String expectedCode
    ) throws Exception {

        // Arrange: restaurant menu contains Pizza A
        Restaurants r = buildRestaurantWithMenu(
                List.of(menuItem("Pizza A", 1000)),
                -3.1910, 55.9440
        );

        // Arrange: base valid order
        Order order = baseOrder("1");
        order.setPizzasInOrder(List.of(pizza("Pizza A", 1000)));
        order.setPriceTotalInPence(1100); // 1000 + 100 order charge

        // Apply invalid card fields for this test case
        order.getCreditCardInformation().setCreditCardNumber(cardNumber);
        order.getCreditCardInformation().setCreditCardExpiry(expiry);
        order.getCreditCardInformation().setCvv(cvv);

        String json = objectMapper.writeValueAsString(order);

        try (MockedConstruction<RestaurantClient> mockedRC =
                     mockConstruction(RestaurantClient.class, (mock, ctx) -> {
                         when(mock.getAllMenuItems()).thenReturn(r.getMenu());
                         when(mock.getRestaurants()).thenReturn(List.of(r));
                     })
        ) {
            // Act: call /validateOrder
            String body = mockMvc.perform(post("/validateOrder")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            OrderValidationResponse resp = objectMapper.readValue(body, OrderValidationResponse.class);

            // Assert: invalid + expected code
            assertEquals(OrderStatus.INVALID.toString(), resp.getOrderStatus());
            assertEquals(expectedCode, resp.getOrderValidationCode());
        }
    }

    @ParameterizedTest
    @MethodSource("totalIncorrectCases")
    void validateOrderTotalCalculation(
            int pizzaSum,
            int claimedTotal,
            String expectedCode
    ) throws Exception {

        // Menu: Pizza A = 1000, Pizza B = 1000 (so we can create sums 1000 or 2000)
        Restaurants r = buildRestaurantWithMenu(
                List.of(menuItem("Pizza A", 1000), menuItem("Pizza B", 1000)),
                -3.1910, 55.9440
        );

        Order order = baseOrder("1");

        // Build pizzas list based on pizzaSum
        if (pizzaSum == 1000) {
            order.setPizzasInOrder(List.of(pizza("Pizza A", 1000)));
        } else if (pizzaSum == 2000) {
            order.setPizzasInOrder(List.of(pizza("Pizza A", 1000), pizza("Pizza B", 1000)));
        } else {
            throw new IllegalArgumentException("Unsupported pizzaSum in test data: " + pizzaSum);
        }

        order.setPriceTotalInPence(claimedTotal);

        String json = objectMapper.writeValueAsString(order);

        try (MockedConstruction<RestaurantClient> mockedRC =
                     mockConstruction(RestaurantClient.class, (mock, ctx) -> {
                         when(mock.getAllMenuItems()).thenReturn(r.getMenu());
                         when(mock.getRestaurants()).thenReturn(List.of(r));
                     })
        ) {
            String body = mockMvc.perform(post("/validateOrder")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            OrderValidationResponse resp = objectMapper.readValue(body, OrderValidationResponse.class);

            if ("NO_ERROR".equals(expectedCode)) {
                assertEquals(OrderStatus.VALID.toString(), resp.getOrderStatus());
                assertEquals("NO_ERROR", resp.getOrderValidationCode());
            } else {
                assertEquals(OrderStatus.INVALID.toString(), resp.getOrderStatus());
                assertEquals(expectedCode, resp.getOrderValidationCode());
            }
        }
    }

    @ParameterizedTest
    @MethodSource("pizzaExistenceCases")
    void validateOrderPizzaExistence(String pizzaName, int pizzaPriceInOrder, int total, String expectedCode) throws Exception {

        // Menu contains only Pizza A
        Restaurants r = buildRestaurantWithMenu(
                List.of(menuItem("Pizza A", 1000)),
                -3.1910, 55.9440
        );

        Order order = baseOrder("1");
        order.setPizzasInOrder(List.of(pizza(pizzaName, pizzaPriceInOrder)));
        order.setPriceTotalInPence(total);

        String json = objectMapper.writeValueAsString(order);

        try (MockedConstruction<RestaurantClient> mockedRC =
                     mockConstruction(RestaurantClient.class, (mock, ctx) -> {
                         when(mock.getAllMenuItems()).thenReturn(r.getMenu());
                         when(mock.getRestaurants()).thenReturn(List.of(r));
                     })
        ) {
            String body = mockMvc.perform(post("/validateOrder")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            OrderValidationResponse resp = objectMapper.readValue(body, OrderValidationResponse.class);

            if ("NO_ERROR".equals(expectedCode)) {
                assertEquals(OrderStatus.VALID.toString(), resp.getOrderStatus());
                assertEquals("NO_ERROR", resp.getOrderValidationCode());
            } else {
                assertEquals(OrderStatus.INVALID.toString(), resp.getOrderStatus());
                assertEquals(expectedCode, resp.getOrderValidationCode());
            }
        }
    }

    @ParameterizedTest
    @MethodSource("sameRestaurantCases")
    void validateOrder_sameRestaurantConstraint_behavesAsExpected(
            List<Object[]> pizzasSpec,
            int total,
            String expectedCode
    ) throws Exception {

        // Menu contains all pizzas used by the test cases
        List<MenuItems> menu = List.of(
                menuItem("AA Pizza", 500),
                menuItem("AA Special", 600),
                menuItem("BB Pizza", 600)
        );

        Restaurants r = buildRestaurantWithMenu(menu, -3.1910, 55.9440);

        Order order = baseOrder("1");

        // Build pizzas from pizzasSpec
        List<OrderContent> pizzas = pizzasSpec.stream().map(arr -> {
            String name = (String) arr[0];
            int price = (int) arr[1];
            return pizza(name, price);
        }).toList();

        order.setPizzasInOrder(pizzas);
        order.setPriceTotalInPence(total);

        String json = objectMapper.writeValueAsString(order);

        try (MockedConstruction<RestaurantClient> mockedRC =
                     mockConstruction(RestaurantClient.class, (mock, ctx) -> {
                         when(mock.getAllMenuItems()).thenReturn(r.getMenu());
                         when(mock.getRestaurants()).thenReturn(List.of(r));
                     })
        ) {
            String body = mockMvc.perform(post("/validateOrder")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            OrderValidationResponse resp = objectMapper.readValue(body, OrderValidationResponse.class);

            if ("NO_ERROR".equals(expectedCode)) {
                assertEquals(OrderStatus.VALID.toString(), resp.getOrderStatus());
                assertEquals("NO_ERROR", resp.getOrderValidationCode());
            } else {
                assertEquals(OrderStatus.INVALID.toString(), resp.getOrderStatus());
                assertEquals(expectedCode, resp.getOrderValidationCode());
            }
        }
    }





    //Helper Functions

    private static Restaurants buildRestaurantWithMenu(List<MenuItems> menu, double lng, double lat) {
        Restaurants r = new Restaurants();
        r.setName("Test Restaurant");

        Position pos = new Position();
        pos.setLongitude(lng);
        pos.setLatitude(lat);
        r.setLocation(pos);

        r.setMenu(menu);
        r.setOpeningDays(List.of("MONDAY","TUESDAY","WEDNESDAY","THURSDAY","FRIDAY","SATURDAY","SUNDAY"));
        return r;
    }

    private static MenuItems menuItem(String name, int price) {
        MenuItems mi = new MenuItems();
        mi.setItemName(name);
        mi.setPrice(price);
        return mi;
    }

    private static CreditCardInformation validCard() {
        CreditCardInformation cc = new CreditCardInformation();
        cc.setCreditCardNumber("1234567890123456");
        cc.setCreditCardExpiry("12/30");
        cc.setCvv("123");
        return cc;
    }

    private static OrderContent pizza(String name, int price) {
        OrderContent oc = new OrderContent();
        oc.setName(name);
        oc.setPriceInPence(price);
        return oc;
    }

    private static Order baseOrder(String orderNo) {
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setOrderDate(LocalDate.now());
        order.setCreditCardInformation(validCard());
        return order;
    }

    private OrderValidationResponse postValidateOrder(Order order) throws Exception {
        String json = objectMapper.writeValueAsString(order);

        String body = mockMvc.perform(post("/validateOrder")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readValue(body, OrderValidationResponse.class);
    }

    private static void assertInvalid(OrderValidationResponse resp, String expectedCode) {
        assertNotNull(resp);
        assertEquals(OrderStatus.INVALID.toString(), resp.getOrderStatus());
        assertEquals(expectedCode, resp.getOrderValidationCode());
    }

    private static void assertValid(OrderValidationResponse resp) {
        assertNotNull(resp);
        assertEquals(OrderStatus.VALID.toString(), resp.getOrderStatus());
        assertEquals("NO_ERROR", resp.getOrderValidationCode());
    }

    static Stream<Arguments> invalidCardCases() {
        return Stream.of(
                // cardNumber,         expiry,   cvv,   expectedValidationCode
                Arguments.of("123",              "12/30", "123", "CARD_NUMBER_INVALID"),
                Arguments.of("1234567890123456", "12/30", "12",  "CVV_INVALID"),
                Arguments.of("1234567890123456", "13/30", "123", "EXPIRY_DATE_INVALID")
        );
    }

    static Stream<Arguments> totalIncorrectCases() {
        // pizzaPricesSum, claimedTotal, expectedCode
        // (Correct total = sum(pizzas) + 100 order charge)
        return Stream.of(
                Arguments.of(1000, 1000, "TOTAL_INCORRECT"), // forgot order charge
                Arguments.of(1000, 1099, "TOTAL_INCORRECT"), // off by 1
                Arguments.of(2000, 2100, "NO_ERROR")         // valid baseline in same parameterized test
        );
    }

    static Stream<Arguments> pizzaExistenceCases() {
        return Stream.of(
                Arguments.of("Pizza A", 1000, 1100, "NO_ERROR"),
                Arguments.of("Pizza DOES NOT EXIST", 1000, 1100, "PIZZA_NOT_DEFINED")
        );
    }

    static Stream<Arguments> sameRestaurantCases() {
        return Stream.of(
                // pizzasInOrder, expectedCode
                Arguments.of(
                        List.of(
                                new Object[]{"AA Pizza", 500},
                                new Object[]{"AA Special", 600}
                        ),
                        500 + 600 + 100,
                        "NO_ERROR"
                ),
                Arguments.of(
                        List.of(
                                new Object[]{"AA Pizza", 500},
                                new Object[]{"BB Pizza", 600}
                        ),
                        500 + 600 + 100,
                        "PIZZA_FROM_MULTIPLE_RESTAURANTS"
                )
        );
    }
}
