package ru.stellarburgers.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.junit.Test;
import ru.stellarburgers.model.UserLoginRequest;

import static org.junit.Assert.*;

@Feature("Login user tests")
public class UserLoginTests extends BaseTest {

    @Test
    @Description("Test that can login with existing user")
    public void testLoginWithExistingUser() {
        Response response = apiSteps.register(createdUser);
        assertEquals(200, response.statusCode());
        accessToken = response.jsonPath().getString("accessToken");
        assertNotNull(accessToken);

        UserLoginRequest userLoginRequest = new UserLoginRequest(createdUser.getEmail(), createdUser.getPassword());
        response = apiSteps.login(userLoginRequest);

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
    @Description("Test that can not login with wrong user")
    public void testNotLoginWithWrongEmailAndPassword() {
        UserLoginRequest login = new UserLoginRequest("wrong_" + System.nanoTime() + "@example.com", "wrong_password");

        Response response = apiSteps.login(login);

        assertEquals(401, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        String message = response.jsonPath().getString("message");
        assertNotNull(message);
        assertFalse(message.trim().isEmpty());
    }
}
