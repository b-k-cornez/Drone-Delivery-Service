package uk.ac.ed.inf.ilp.softwareTesting.R2;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;

import uk.ac.ed.inf.ilp.constants.OrderStatus;
import uk.ac.ed.inf.ilp.controller.InRegionController;
import uk.ac.ed.inf.ilp.controller.OrderValidationController;
import uk.ac.ed.inf.ilp.data.*;
import uk.ac.ed.inf.ilp.services.NoFlyZoneClient;
import uk.ac.ed.inf.ilp.services.RestaurantClient;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;



@SpringBootTest
@AutoConfigureMockMvc
public class R2MVCTests {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    private static final double STEP = 0.00015;
    private static final double EPS = 1e-9;

    private static final double APPLETON_LNG = -3.186874;
    private static final double APPLETON_LAT = 55.944494;

    @Test
    void validOrderAndPathTest() throws Exception {

        Restaurants r = new Restaurants();
        r.setName("Test Restaurant");
        Position restPos = new Position();
        restPos.setLongitude(-3.1910);
        restPos.setLatitude(55.9440);
        r.setLocation(restPos);

        MenuItems mi = new MenuItems();
        mi.setItemName("Pizza A");
        mi.setPrice(1000);
        r.setMenu(List.of(mi));
        r.setOpeningDays(List.of("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"));


        OrderValidationResponse ov = new OrderValidationResponse();
        ov.setOrderStatus(OrderStatus.VALID.toString());

        OrderContent oc = new OrderContent();
        oc.setName("Pizza A");
        oc.setPriceInPence(1000);

        CreditCardInformation cc = new CreditCardInformation();
        cc.setCreditCardNumber("1234567890123456");
        cc.setCreditCardExpiry("12/30");
        cc.setCvv("123");

        Order order = new Order();
        order.setOrderNo("1");
        order.setOrderDate(LocalDate.now());
        order.setPizzasInOrder(List.of(oc));
        order.setCreditCardInformation(cc);
        order.setPriceTotalInPence(1100);

        String json = objectMapper.writeValueAsString(order);

        try (
                MockedConstruction<OrderValidationController> mockedOV =
                        mockConstruction(OrderValidationController.class, (mock, ctx) -> {
                            when(mock.validateOrder(any(), any(HttpServletResponse.class)))
                                    .thenReturn(ResponseEntity.ok(ov));
                        });
                MockedConstruction<RestaurantClient> mockedRC =
                        mockConstruction(RestaurantClient.class, (mock, ctx) -> {
                            when(mock.getRestaurants()).thenReturn(List.of(r));
                        });
                MockedConstruction<NoFlyZoneClient> mockedNFZ =
                        mockConstruction(NoFlyZoneClient.class, (mock, ctx) -> {
                            when(mock.getNoFlyZones()).thenReturn(List.of()); // empty no-fly zones
                        })
        ) {
            String body = mockMvc.perform(post("/calcDeliveryPath")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            List<Position> path = objectMapper.readValue(body, new TypeReference<List<Position>>() {});

            org.junit.jupiter.api.Assertions.assertNotNull(path);
            assertFalse(path.isEmpty(), "Path should not be empty for valid order");
        }
    }

    @Test
    void invalidOrderTest() throws Exception {

        OrderValidationResponse ov = new OrderValidationResponse();
        ov.setOrderStatus(OrderStatus.INVALID.toString());

        OrderContent oc = new OrderContent();
        oc.setName("Pizza A");
        oc.setPriceInPence(1000);

        Order order = new Order();
        order.setOrderNo("1");
        order.setOrderDate(LocalDate.now());
        order.setPizzasInOrder(List.of(oc));
        order.setPriceTotalInPence(0);

        String json = objectMapper.writeValueAsString(order);

        try (MockedConstruction<OrderValidationController> mockedOV =
                     mockConstruction(OrderValidationController.class, (mock, ctx) -> {
                         when(mock.validateOrder(any(), any(HttpServletResponse.class)))
                                 .thenReturn(ResponseEntity.ok(ov));
                     })
        ) {
            mockMvc.perform(post("/calcDeliveryPath")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    void pathAvoidsNoFlyZones() throws Exception {

        Restaurants r = buildRestaurant("Pizza A", 1000, -3.1910, 55.9440);
        OrderValidationResponse ov = validationResponse(OrderStatus.VALID);
        Order order = buildOrder("1", "Pizza A", 1000, 1100);
        String json = objectMapper.writeValueAsString(order);

        // Make a simple square no-fly zone
        Region nfz = new Region();
        nfz.setName("Test NFZ");

        Position a = new Position();
        a.setLongitude(-3.1900);
        a.setLatitude(55.9440);
        Position b = new Position();
        b.setLongitude(-3.1895);
        b.setLatitude(55.9440);
        Position c = new Position();
        c.setLongitude(-3.1895);
        c.setLatitude(55.9445);
        Position d = new Position();
        d.setLongitude(-3.1900);
        d.setLatitude(55.9445);

        nfz.setVertices(List.of(a, b, c, d));

        InRegionController inRegion = new InRegionController();

        try (
                MockedConstruction<OrderValidationController> mockedOV =
                        mockConstruction(OrderValidationController.class, (mock, ctx) ->
                                when(mock.validateOrder(any(), any(HttpServletResponse.class)))
                                        .thenReturn(ResponseEntity.ok(ov))
                        );
                MockedConstruction<RestaurantClient> mockedRC =
                        mockConstruction(RestaurantClient.class, (mock, ctx) ->
                                when(mock.getRestaurants()).thenReturn(List.of(r))
                        );
                MockedConstruction<NoFlyZoneClient> mockedNFZ =
                        mockConstruction(NoFlyZoneClient.class, (mock, ctx) ->
                                when(mock.getNoFlyZones()).thenReturn(List.of(nfz))
                        )
        ) {
            String body = mockMvc.perform(post("/calcDeliveryPath")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            List<Position> path = objectMapper.readValue(body, new TypeReference<List<Position>>() {
            });
            assertFalse(path.isEmpty());

            for (Position p : path) {
                assertFalse(inRegion.isInside(nfz.getVertices(), p.getLatitude(), p.getLongitude()),
                        "Waypoint is inside no-fly zone: " + p.getLongitude() + "," + p.getLatitude());
            }
        }
    }

    @Test
    void pathTerminatesNearAppletonTest() throws Exception {

        Restaurants r = buildRestaurant("Pizza A", 1000, -3.1910, 55.9440);
        OrderValidationResponse ov = validationResponse(OrderStatus.VALID);
        Order order = buildOrder("1", "Pizza A", 1000, 1100);
        String json = objectMapper.writeValueAsString(order);

        try (
                MockedConstruction<OrderValidationController> mockedOV =
                        mockConstruction(OrderValidationController.class, (mock, ctx) ->
                                when(mock.validateOrder(any(), any(HttpServletResponse.class)))
                                        .thenReturn(ResponseEntity.ok(ov))
                        );
                MockedConstruction<RestaurantClient> mockedRC =
                        mockConstruction(RestaurantClient.class, (mock, ctx) ->
                                when(mock.getRestaurants()).thenReturn(List.of(r))
                        );
                MockedConstruction<NoFlyZoneClient> mockedNFZ =
                        mockConstruction(NoFlyZoneClient.class, (mock, ctx) ->
                                when(mock.getNoFlyZones()).thenReturn(List.of())
                        )
        ) {
            String body = mockMvc.perform(post("/calcDeliveryPath")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            List<Position> path = objectMapper.readValue(body, new TypeReference<List<Position>>() {});
            assertFalse(path.isEmpty());

            assertTrue(path.size() < 10000, "Path seems not to terminate (too many steps): " + path.size());

            Position last = path.get(path.size() - 1);

            double appletonLng = -3.186874;
            double appletonLat = 55.944494;

            double dist = euclidean(last.getLongitude(), last.getLatitude(), appletonLng, appletonLat);
            assertTrue(dist <= 0.00015, "Path did not end near Appleton. dist=" + dist);
        }
    }

    //Testing for valid path for different restaurants

    @ParameterizedTest
    @MethodSource("restaurantCases")
    void validOrderForDifferentRestaurants(Restaurants r) throws Exception {
        // pick the first menu item name/price from the restaurant
        MenuItems mi = r.getMenu().get(0);
        String pizza = mi.getItemName();
        int price = mi.getPrice();
        int total = price + 100; // order charge

        OrderValidationResponse ov = validationResponse(OrderStatus.VALID);
        Order order = buildOrder("1", pizza, price, total);
        String json = objectMapper.writeValueAsString(order);

        try (
                MockedConstruction<OrderValidationController> mockedOV =
                        mockConstruction(OrderValidationController.class, (mock, ctx) ->
                                when(mock.validateOrder(any(), any(HttpServletResponse.class)))
                                        .thenReturn(ResponseEntity.ok(ov))
                        );
                MockedConstruction<RestaurantClient> mockedRC =
                        mockConstruction(RestaurantClient.class, (mock, ctx) ->
                                when(mock.getRestaurants()).thenReturn(List.of(r))
                        );
                MockedConstruction<NoFlyZoneClient> mockedNFZ =
                        mockConstruction(NoFlyZoneClient.class, (mock, ctx) ->
                                when(mock.getNoFlyZones()).thenReturn(List.of())
                        )
        ) {
            String body = mockMvc.perform(post("/calcDeliveryPath")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            List<Position> path = objectMapper.readValue(body, new TypeReference<List<Position>>() {});
            assertFalse(path.isEmpty());
        }
    }

    //Testing path generation with blocking no-fly zones

    @ParameterizedTest
    @MethodSource("restaurantStartPositions")
    void multipleRestaurantsTestWithBlockingNoFlyZone(Position restaurantPos) throws Exception {

        Restaurants r = buildRestaurant("Pizza A", 1000, restaurantPos.getLongitude(), restaurantPos.getLatitude());
        OrderValidationResponse ov = validationResponse(OrderStatus.VALID);
        Order order = buildOrder("1", "Pizza A", 1000, 1100);
        String json = objectMapper.writeValueAsString(order);

        double midLng = (restaurantPos.getLongitude() + APPLETON_LNG) / 2.0;
        double midLat = (restaurantPos.getLatitude() + APPLETON_LAT) / 2.0;

        double halfWidthLng = 0.00030; // adjust bigger if needed
        double halfWidthLat = 0.00030;

        Region nfz = new Region();
        nfz.setName("Blocking NFZ");

        Position a = pos(midLng - halfWidthLng, midLat - halfWidthLat);
        Position b = pos(midLng + halfWidthLng, midLat - halfWidthLat);
        Position c = pos(midLng + halfWidthLng, midLat + halfWidthLat);
        Position d = pos(midLng - halfWidthLng, midLat + halfWidthLat);

        nfz.setVertices(List.of(a, b, c, d));

        InRegionController inRegion = new InRegionController();

        long t0 = System.nanoTime();

        try (
                MockedConstruction<OrderValidationController> mockedOV =
                        mockConstruction(OrderValidationController.class, (mock, ctx) ->
                                when(mock.validateOrder(any(), any(HttpServletResponse.class)))
                                        .thenReturn(ResponseEntity.ok(ov))
                        );
                MockedConstruction<RestaurantClient> mockedRC =
                        mockConstruction(RestaurantClient.class, (mock, ctx) ->
                                when(mock.getRestaurants()).thenReturn(List.of(r))
                        );
                MockedConstruction<NoFlyZoneClient> mockedNFZ =
                        mockConstruction(NoFlyZoneClient.class, (mock, ctx) ->
                                when(mock.getNoFlyZones()).thenReturn(List.of(nfz))
                        )
        ) {

            String body = mockMvc.perform(post("/calcDeliveryPath")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            List<Position> path = objectMapper.readValue(body, new TypeReference<List<Position>>() {});
            assertFalse(path.isEmpty(), "Path should not be empty");

            //Check the amount of moves made is under 10000
            assertTrue(path.size() < 10000, "Path seems not to terminate: steps=" + path.size());

            Position first = path.get(0);
            double startDist = euclidean(first.getLongitude(), first.getLatitude(),
                    restaurantPos.getLongitude(), restaurantPos.getLatitude());
            assertTrue(startDist <= STEP + EPS,
                    "Path does not start at/near restaurant. dist=" + startDist);


            for (Position p : path) {
                assertFalse(inRegion.isInside(nfz.getVertices(), p.getLatitude(), p.getLongitude()),
                        "Waypoint is inside NFZ: " + p.getLongitude() + "," + p.getLatitude());
            }


            for (int i = 1; i < path.size(); i++) {
                Position prev = path.get(i - 1);
                Position curr = path.get(i);

                double dStep = euclidean(prev.getLongitude(), prev.getLatitude(),
                        curr.getLongitude(), curr.getLatitude());

                assertTrue(dStep <= STEP + EPS,
                        "Step too long at index " + i + ": " + dStep);
            }

            //Termination near Appleton
            Position last = path.get(path.size() - 1);
            double endDist = euclidean(last.getLongitude(), last.getLatitude(), APPLETON_LNG, APPLETON_LAT);
            assertTrue(endDist <= STEP + EPS,
                    "Path did not terminate near Appleton. dist=" + endDist);
        } finally {
            long t1 = System.nanoTime();
            double ms = (t1 - t0) / 1_000_000.0;
            System.out.println("R2 runtime ms (restaurant=" + restaurantPos.getLongitude() + "," + restaurantPos.getLatitude() + "): " + ms);
        }
    }


    //Helper Functions

    private static Restaurants buildRestaurant(String pizzaName, int pizzaPrice, double lng, double lat) {
        Restaurants r = new Restaurants();
        r.setName("Test Restaurant");

        Position restPos = new Position();
        restPos.setLongitude(lng);
        restPos.setLatitude(lat);
        r.setLocation(restPos);

        MenuItems mi = new MenuItems();
        mi.setItemName(pizzaName);
        mi.setPrice(pizzaPrice);

        r.setMenu(List.of(mi));
        r.setOpeningDays(List.of(
                "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"
        ));
        return r;
    }

    private static CreditCardInformation buildValidCard() {
        CreditCardInformation cc = new CreditCardInformation();
        cc.setCreditCardNumber("1234567890123456");
        cc.setCreditCardExpiry("12/30");
        cc.setCvv("123");
        return cc;
    }

    private static Order buildOrder(String orderNo, String pizzaName, int pizzaPrice, int totalPriceInPence) {
        OrderContent oc = new OrderContent();
        oc.setName(pizzaName);
        oc.setPriceInPence(pizzaPrice);

        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setOrderDate(LocalDate.now());
        order.setPizzasInOrder(List.of(oc));
        order.setCreditCardInformation(buildValidCard());
        order.setPriceTotalInPence(totalPriceInPence);
        return order;
    }

    private static OrderValidationResponse validationResponse(OrderStatus status) {
        OrderValidationResponse ov = new OrderValidationResponse();
        ov.setOrderStatus(status.toString());
        return ov;
    }

    //Additional Helpers

    private static double euclidean(double x1, double y1, double x2, double y2) {
        double dx = x1 - x2, dy = y1 - y2;
        return Math.sqrt(dx*dx + dy*dy);
    }

    static Stream<Restaurants> restaurantCases() {
        return Stream.of(
                buildRestaurant("Pizza A", 1000, -3.1910, 55.9440),
                buildRestaurant("Pizza B", 1100, -3.1880, 55.9435),
                buildRestaurant("Pizza C", 900,  -3.1840, 55.9450)
        );
    }

    private static Position pos(double lng, double lat) {
        Position p = new Position();
        p.setLongitude(lng);
        p.setLatitude(lat);
        return p;
    }

    static Stream<Position> restaurantStartPositions() {
        return Stream.of(
                pos(-3.1910, 55.9440),  // west-ish
                pos(-3.1880, 55.9435),  // slightly south-east
                pos(-3.1845, 55.9450)   // east/north-ish
        );
    }

}

