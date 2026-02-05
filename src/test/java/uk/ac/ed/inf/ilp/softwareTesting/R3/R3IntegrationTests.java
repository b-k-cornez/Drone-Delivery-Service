package uk.ac.ed.inf.ilp.softwareTesting.R3;

import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletResponse;
import uk.ac.ed.inf.ilp.constants.OrderStatus;
import uk.ac.ed.inf.ilp.controller.OrderValidationController;
import uk.ac.ed.inf.ilp.data.*;
import uk.ac.ed.inf.ilp.services.RestaurantClient;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;


@SpringBootTest
public class R3IntegrationTests {

    @Test
    void validOrderTest() {
        Restaurants r = buildRestaurantWithMenu(List.of(menuItem("Pizza A", 1000)), -3.1910, 55.9440);

        Order order = baseOrder("1");
        order.setPizzasInOrder(List.of(pizza("Pizza A", 1000)));
        order.setPriceTotalInPence(1100);

        OrderValidationResponse resp = callValidate(order, r).getBody();
        assertValid(resp);
    }

    @Test
    void cardNumberInvalidTest() {
        Restaurants r = buildRestaurantWithMenu(List.of(menuItem("Pizza A", 1000)), -3.1910, 55.9440);

        Order order = baseOrder("1");
        order.setPizzasInOrder(List.of(pizza("Pizza A", 1000)));
        order.setPriceTotalInPence(1100);
        order.getCreditCardInformation().setCreditCardNumber("123"); // invalid

        OrderValidationResponse resp = callValidate(order, r).getBody();
        assertInvalid(resp, "CARD_NUMBER_INVALID");
    }

    @Test
    void totalIncorrectTest() {
        Restaurants r = buildRestaurantWithMenu(List.of(menuItem("Pizza A", 1000)), -3.1910, 55.9440);

        Order order = baseOrder("1");
        order.setPizzasInOrder(List.of(pizza("Pizza A", 1000)));
        order.setPriceTotalInPence(1000); // should be 1100

        OrderValidationResponse resp = callValidate(order, r).getBody();
        assertInvalid(resp, "TOTAL_INCORRECT");
    }

    @Test
    void pizzaNotDefinedTest() {
        Restaurants r = buildRestaurantWithMenu(List.of(menuItem("Pizza A", 1000)), -3.1910, 55.9440);

        Order order = baseOrder("1");
        order.setPizzasInOrder(List.of(pizza("Pizza DOES NOT EXIST", 1000)));
        order.setPriceTotalInPence(1100);

        OrderValidationResponse resp = callValidate(order, r).getBody();
        assertInvalid(resp, "PIZZA_NOT_DEFINED");
    }

    @Test
    void multipleRestaurantsTest() {
        MenuItems aa = menuItem("AA Pizza", 500);
        MenuItems bb = menuItem("BB Pizza", 600);
        Restaurants r = buildRestaurantWithMenu(List.of(aa, bb), -3.1910, 55.9440);

        Order order = baseOrder("1");
        order.setPizzasInOrder(List.of(
                pizza("AA Pizza", 500),
                pizza("BB Pizza", 600)
        ));
        order.setPriceTotalInPence(500 + 600 + 100);

        OrderValidationResponse resp = callValidate(order, r).getBody();
        assertInvalid(resp, "PIZZA_FROM_MULTIPLE_RESTAURANTS");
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

    private ResponseEntity<OrderValidationResponse> callValidate(Order order, Restaurants r) {
        OrderValidationController controller = new OrderValidationController();
        HttpServletResponse servletResp = new MockHttpServletResponse();

        try (MockedConstruction<RestaurantClient> mocked =
                     mockConstruction(RestaurantClient.class, (mock, ctx) -> {
                         when(mock.getAllMenuItems()).thenReturn(r.getMenu());
                         when(mock.getRestaurants()).thenReturn(List.of(r));
                     })
        ) {
            return controller.validateOrder(order, servletResp);
        }
    }




}
