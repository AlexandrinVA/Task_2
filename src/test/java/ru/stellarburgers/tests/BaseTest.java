package ru.stellarburgers.tests;

import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import ru.stellarburgers.model.UserRegisterRequest;
import ru.stellarburgers.steps.ApiSteps;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.*;

public abstract class BaseTest {

    protected ApiSteps apiSteps;
    protected String accessToken;
    protected UserRegisterRequest createdUser;

    @Before
    public void setUp() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru";
        /*RestAssured.filters(
                new RequestLoggingFilter(LogDetail.ALL),
                new ResponseLoggingFilter(LogDetail.ALL),
                new AllureRestAssured());*/
        apiSteps = new ApiSteps();
        createdUser = createNewUser();
    }

    @Step("Create new user")
    protected UserRegisterRequest createNewUser() {
        String id = UUID.randomUUID().toString().replace("-", "");
        String email = "user_" + id + "@example.com";
        String password = "P@ss" + id;
        String name = "User " + id.substring(0, 8);

        return new UserRegisterRequest(email, password, name);
    }

    @Step("Register user and get access token")
    protected String registerUserAndGetToken() {
        UserRegisterRequest user = createNewUser();
        Response response = apiSteps.register(user);
        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        String token = response.jsonPath().getString("accessToken");
        assertNotNull(token);
        return token;
    }

    @Step("Get any ingredient ids")
    protected List<String> getAnyTwoIngredientIds() {
        Response response = apiSteps.getIngredients();
        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));

        List<String> list = response.jsonPath().getList("data._id");
        assertNotNull(list);
        assertTrue(list.size() >= 2);
        return Arrays.asList(list.get(0), list.get(1));
    }

    @After
    public void tearDown() {
        try {
            if (accessToken != null && !accessToken.trim().isEmpty()) {
                apiSteps.deleteUser(accessToken);
            }
        } catch (Exception ignored) {
        }
    }
}
