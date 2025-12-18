package ru.stellarburgers.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.junit.Test;
import ru.stellarburgers.model.OrderCreateRequest;

import java.util.List;

import static org.junit.Assert.*;

@Feature("Get order tests")
public class OrderGetUserOrdersTests extends BaseTest {

    @Test
    @Description("Test get orders authorized user")
    public void testGetOrdersForAuthorizedUser() {
        accessToken = registerUserAndGetToken();
        List<String> ids = getAnyTwoIngredientIds();
        Response response = apiSteps.createOrder(accessToken, new OrderCreateRequest(ids));
        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));

        response = apiSteps.getUserOrders(accessToken);

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertNotNull(response.jsonPath().get("orders"));
        assertNotNull(response.jsonPath().get("total"));
        assertNotNull(response.jsonPath().get("totalToday"));
    }

    @Test
    @Description("Test can not get orders for not authorized user")
    public void testReturnErrorWhenGettingOrdersWithoutAuth() {
        Response response = apiSteps.getUserOrdersNoAuth();

        assertEquals(401, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        String message = response.jsonPath().getString("message");
        assertNotNull(message);
        assertFalse(message.trim().isEmpty());
    }
}
