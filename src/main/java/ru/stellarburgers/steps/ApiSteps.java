package ru.stellarburgers.steps;

import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.Filter;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import ru.stellarburgers.model.OrderCreateRequest;
import ru.stellarburgers.model.UserLoginRequest;
import ru.stellarburgers.model.UserRegisterRequest;
import ru.stellarburgers.model.UserUpdateRequest;

import static io.restassured.RestAssured.given;

public class ApiSteps {

    private static RequestSpecification requestSpecification;

    public ApiSteps() {
        //Filter allureFilter = new AllureRestAssured();

        requestSpecification = RestAssured.given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .log().all();
                //.filter(allureFilter);
    }

    @Step("Register user")
    public Response register(UserRegisterRequest body) {
        return given(requestSpecification)
                .body(body)
                .when()
                .post("/api/auth/register")
                .then()
                .extract()
                .response();
    }

    @Step("Login user")
    public Response login(UserLoginRequest body) {
        return given(requestSpecification)
                .body(body)
                .when()
                .post("/api/auth/login")
                .then()
                .extract()
                .response();
    }

    @Step("Update user")
    public Response updateUser(String accessToken, UserUpdateRequest body) {
        return given(requestSpecification)
                .header("authorization", accessToken)
                .body(body)
                .when()
                .patch("/api/auth/user")
                .then()
                .extract()
                .response();
    }

    @Step("Update user without auth")
    public Response updateUserNoAuth(UserUpdateRequest body) {
        return given(requestSpecification)
                .body(body)
                .when()
                .patch("/api/auth/user")
                .then()
                .extract()
                .response();
    }

    @Step("Delete user")
    public Response deleteUser(String accessToken) {
        return given(requestSpecification)
                .header("authorization", accessToken)
                .when()
                .delete("/api/auth/user")
                .then()
                .extract()
                .response();
    }

    @Step("Get ingredients")
    public Response getIngredients() {
        return given(requestSpecification)
                .when()
                .get("/api/ingredients")
                .then()
                .extract()
                .response();
    }

    @Step("Create order")
    public Response createOrder(String accessToken, OrderCreateRequest body) {
        return given(requestSpecification)
                .header("authorization", accessToken)
                .body(body)
                .when()
                .post("/api/orders")
                .then()
                .extract()
                .response();
    }

    @Step("Create order without auth")
    public Response createOrderNoAuth(OrderCreateRequest body) {
        return given(requestSpecification)
                .body(body)
                .when()
                .post("/api/orders")
                .then()
                .extract()
                .response();
    }

    @Step("Get user orders")
    public Response getUserOrders(String accessToken) {
        return given(requestSpecification)
                .header("authorization", accessToken)
                .when()
                .get("/api/orders")
                .then()
                .extract()
                .response();
    }

    @Step("Get user orders without auth")
    public Response getUserOrdersNoAuth() {
        return given(requestSpecification)
                .when()
                .get("/api/orders")
                .then()
                .extract()
                .response();
    }
}
