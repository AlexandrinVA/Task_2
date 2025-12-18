package ru.stellarburgers.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.junit.Test;
import ru.stellarburgers.model.UserLoginRequest;
import ru.stellarburgers.model.UserUpdateRequest;

import java.util.UUID;

import static org.junit.Assert.*;

@Feature("Update user tests")
public class UserUpdateTests extends BaseTest {

    @Test
    @Description("Test that can update email with authorization")
    public void testUpdateEmailWithAuthorization() {
        Response registerResponse = apiSteps.register(createdUser);
        assertEquals(200, registerResponse.statusCode());
        accessToken = registerResponse.jsonPath().getString("accessToken");

        String newEmail = "updated_" + UUID.randomUUID().toString().replace("-", "") + "@example.com";
        UserUpdateRequest userUpdateRequest = new UserUpdateRequest();
        userUpdateRequest
                .setName(createdUser.getName())
                .setPassword(createdUser.getPassword())
                .setEmail(newEmail);

        Response response = apiSteps.updateUser(accessToken, userUpdateRequest);

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertEquals(newEmail, response.jsonPath().getString("user.email"));
        assertEquals(createdUser.getName(), response.jsonPath().getString("user.name"));
    }

    @Test
    @Description("Test that can update name with authorization")
    public void testUpdateNameWithAuthorization() {
        Response registerResponse = apiSteps.register(createdUser);
        assertEquals(200, registerResponse.statusCode());
        accessToken = registerResponse.jsonPath().getString("accessToken");

        String newName = "Имя " + UUID.randomUUID().toString().substring(0, 8);
        UserUpdateRequest userUpdateRequest = new UserUpdateRequest();
        userUpdateRequest
                .setEmail(createdUser.getEmail())
                .setPassword(createdUser.getPassword())
                .setName(newName);

        Response response = apiSteps.updateUser(accessToken, userUpdateRequest);

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertEquals(createdUser.getEmail(), response.jsonPath().getString("user.email"));
        assertEquals(newName, response.jsonPath().getString("user.name"));
    }

    @Test
    @Description("Test that can update password with authorization")
    public void testUpdatePasswordWithAuthorization() {
        Response registerResponse = apiSteps.register(createdUser);
        assertEquals(200, registerResponse.statusCode());
        accessToken = registerResponse.jsonPath().getString("accessToken");

        String newPassword = "NewP@ss_" + UUID.randomUUID().toString().replace("-", "");
        UserUpdateRequest userUpdateRequest = new UserUpdateRequest();
        userUpdateRequest
                .setEmail(createdUser.getEmail())
                .setName(createdUser.getName())
                .setPassword(newPassword);

        Response response = apiSteps.updateUser(accessToken, userUpdateRequest);

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertEquals(createdUser.getEmail(), response.jsonPath().getString("user.email"));
        assertEquals(createdUser.getName(), response.jsonPath().getString("user.name"));

        UserLoginRequest userLoginRequest = new UserLoginRequest(createdUser.getEmail(), newPassword);
        Response loginResponse = apiSteps.login(userLoginRequest);

        assertEquals(200, loginResponse.statusCode());
        assertTrue(loginResponse.jsonPath().getBoolean("success"));
    }

    @Test
    @Description("Test that can not update email without authorization")
    public void testNotUpdateEmailWithoutAuthorization() {
        UserUpdateRequest userUpdateRequest = new UserUpdateRequest();
        userUpdateRequest.setEmail("noauth_" + UUID.randomUUID().toString().replace("-", "") + "@example.com");

        Response response = apiSteps.updateUserNoAuth(userUpdateRequest);

        assertEquals(401, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("You should be authorised", response.jsonPath().getString("message"));
    }

    @Test
    @Description("Test that can not update name without authorization")
    public void testNotUpdateNameWithoutAuthorization() {
        UserUpdateRequest userUpdateRequest = new UserUpdateRequest();
        userUpdateRequest.setName("WithoutAuthorization");

        Response response = apiSteps.updateUserNoAuth(userUpdateRequest);

        assertEquals(401, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("You should be authorised", response.jsonPath().getString("message"));
    }

    @Test
    @Description("Test that can not update password without authorization")
    public void testNotUpdatePasswordWithoutAuthorization() {
        UserUpdateRequest userUpdateRequest = new UserUpdateRequest();
        userUpdateRequest.setPassword("new_password");

        Response response = apiSteps.updateUserNoAuth(userUpdateRequest);

        assertEquals(401, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("You should be authorised", response.jsonPath().getString("message"));
    }
}
