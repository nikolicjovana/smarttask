package com.smarttask.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

@QuarkusTest
public class AuthResourceTest {

    private String testUsername;
    private String testPassword = "password123";
    private String testEmail;

    @BeforeEach
    public void setUp() {
        long timestamp = System.currentTimeMillis();
        testUsername = "testuser" + timestamp;
        testEmail = "test" + timestamp + "@example.com";
    }

    @Test
    public void testRegister() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"" + testUsername + "\",\"email\":\"" + testEmail + "\",\"password\":\"" + testPassword + "\",\"firstName\":\"Test\",\"lastName\":\"User\"}")
                .when().post("/api/auth/register")
                .then()
                .statusCode(201)
                .body("token", notNullValue())
                .body("username", equalTo(testUsername))
                .body("userId", notNullValue());
    }

    @Test
    public void testRegisterWithMissingFields() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"testuser\"}")
                .when().post("/api/auth/register")
                .then()
                .statusCode(400);
    }

    @Test
    public void testRegisterWithMissingUsername() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"email\":\"test@example.com\",\"password\":\"password123\"}")
                .when().post("/api/auth/register")
                .then()
                .statusCode(400)
                .body("error", containsString("Username is required"));
    }

    @Test
    public void testRegisterWithMissingEmail() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"testuser\",\"password\":\"password123\"}")
                .when().post("/api/auth/register")
                .then()
                .statusCode(400)
                .body("error", containsString("Email is required"));
    }

    @Test
    public void testRegisterWithMissingPassword() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"testuser\",\"email\":\"test@example.com\"}")
                .when().post("/api/auth/register")
                .then()
                .statusCode(400)
                .body("error", containsString("Password is required"));
    }

    @Test
    public void testRegisterDuplicateUsername() {
        // First registration
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"" + testUsername + "\",\"email\":\"" + testEmail + "\",\"password\":\"" + testPassword + "\"}")
                .when().post("/api/auth/register")
                .then()
                .statusCode(201);

        // Try to register again with same username
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"" + testUsername + "\",\"email\":\"different@example.com\",\"password\":\"" + testPassword + "\"}")
                .when().post("/api/auth/register")
                .then()
                .statusCode(400);
    }

    @Test
    public void testLogin() {
        // First register
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"" + testUsername + "\",\"email\":\"" + testEmail + "\",\"password\":\"" + testPassword + "\"}")
                .when().post("/api/auth/register")
                .then()
                .statusCode(201);

        // Then login
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"" + testUsername + "\",\"password\":\"" + testPassword + "\"}")
                .when().post("/api/auth/login")
                .then()
                .statusCode(200)
                .body("token", notNullValue())
                .body("username", equalTo(testUsername))
                .body("userId", notNullValue());
    }

    @Test
    public void testLoginWithInvalidCredentials() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"nonexistent\",\"password\":\"wrongpassword\"}")
                .when().post("/api/auth/login")
                .then()
                .statusCode(401)
                .body("error", containsString("Invalid credentials"));
    }

    @Test
    public void testLoginWithWrongPassword() {
        // First register
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"" + testUsername + "\",\"email\":\"" + testEmail + "\",\"password\":\"" + testPassword + "\"}")
                .when().post("/api/auth/register")
                .then()
                .statusCode(201);

        // Try login with wrong password
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"" + testUsername + "\",\"password\":\"wrongpassword\"}")
                .when().post("/api/auth/login")
                .then()
                .statusCode(401)
                .body("error", containsString("Invalid credentials"));
    }

    @Test
    public void testLoginWithMissingUsername() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"password\":\"password123\"}")
                .when().post("/api/auth/login")
                .then()
                .statusCode(400)
                .body("error", containsString("Username is required"));
    }

    @Test
    public void testLoginWithMissingPassword() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"testuser\"}")
                .when().post("/api/auth/login")
                .then()
                .statusCode(400)
                .body("error", containsString("Password is required"));
    }

    public static String getAuthToken(String username, String password) {
        Response response = given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}")
                .when().post("/api/auth/login");

        if (response.getStatusCode() == 200) {
            return response.jsonPath().getString("token");
        }

        // If login fails, try to register first
        given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"" + username + "\",\"email\":\"" + username + "@test.com\",\"password\":\"" + password + "\"}")
                .when().post("/api/auth/register");

        // Then login
        response = given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}")
                .when().post("/api/auth/login");

        return response.jsonPath().getString("token");
    }
}

