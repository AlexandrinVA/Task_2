package ru.stellarburgers.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.junit.Test;
import ru.stellarburgers.model.OrderCreateRequest;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

@Feature("Create order tests")
public class OrderCreateTests extends BaseTest {

    @Test
    @Description("Test creatin of order with ingredients with authorixation")
    public void testCreateOrderWithAuthorizationAndIngredients() {
        accessToken = registerUserAndGetToken();
        List<String> listOfIngredients = getAnyTwoIngredientIds();

        Response response = apiSteps.createOrder(accessToken, new OrderCreateRequest(listOfIngredients));

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertNotNull(response.jsonPath().get("order.number"));
    }

    @Test
    @Description("Test creatin of order with ingredients without authorixation")
    public void testCreateOrderWithoutAuthorizationWithIngredients() {
        List<String> listOfIngredients = getAnyTwoIngredientIds();

        Response response = apiSteps.createOrderNoAuth(new OrderCreateRequest(listOfIngredients));

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertNotNull(response.jsonPath().get("order.number"));
    }

    @Test
    @Description("Test not creatin of order without ingredients")
    public void testNotCreateOrderWithoutIngredients() {
        accessToken = registerUserAndGetToken();

        Response response = apiSteps.createOrder(accessToken, new OrderCreateRequest(Collections.emptyList()));

        assertEquals(400, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        String message = response.jsonPath().getString("message");
        assertNotNull(message);
        assertFalse(message.trim().isEmpty());
    }

    @Test
    @Description("Test creatin of order with invalid ingredients")
    public void testReturnErrorWhenIngredientHashIsInvalid() {
        accessToken = registerUserAndGetToken();
        Response response = apiSteps.createOrder(accessToken, new OrderCreateRequest(List.of("invalid_ingredient_hash")));
        assertEquals(500, response.statusCode());
    }
}
