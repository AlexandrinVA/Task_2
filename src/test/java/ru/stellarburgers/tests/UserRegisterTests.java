package ru.stellarburgers.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.junit.Test;

import static org.junit.Assert.*;

@Feature("Register user tests")
public class UserRegisterTests extends BaseTest {

    @Test
    @Description("Test that can register with user")
    public void testRegisterUniqueUser() {
        Response response = apiSteps.register(createdUser);

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));

        String accessToken = response.jsonPath().getString("accessToken");
        String refreshToken = response.jsonPath().getString("refreshToken");

        assertNotNull(accessToken);
        assertNotNull(refreshToken);

        assertEquals(createdUser.getEmail(), response.jsonPath().getString("user.email"));
        assertEquals(createdUser.getName(), response.jsonPath().getString("user.name"));
    }

    @Test
    @Description("Test that can not register with existing user")
    public void testNotRegisterAlreadyExistingUser() {
        Response first = apiSteps.register(createdUser);
        assertEquals(200, first.statusCode());
        accessToken = first.jsonPath().getString("accessToken");

        Response second = apiSteps.register(createdUser);

        assertEquals(403, second.statusCode());
        assertFalse(second.jsonPath().getBoolean("success"));
        String message2 = second.jsonPath().getString("message");
        assertNotNull(message2);
        assertFalse(message2.trim().isEmpty());
    }

    @Test
    @Description("Test that can not register with no field")
    public void testNotRegisterUserWhenRequiredFieldMissing() {
        createdUser.setName(null);

        Response response = apiSteps.register(createdUser);

        assertEquals(403, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        String message = response.jsonPath().getString("message");
        assertNotNull(message);
        assertFalse(message.trim().isEmpty());
    }
}
