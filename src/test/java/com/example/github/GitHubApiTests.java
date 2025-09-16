package com.example.github;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class GitHubApiTests {

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = "https://api.github.com";
        RestAssured.useRelaxedHTTPSValidation();
    }

    @Test
    @DisplayName("GET /users/{username} returns expected user details for valid username")
    void getUserByUsername_returnsExpectedDetails() {
        String username = "octocat";

        given()
            .accept("application/vnd.github.v3+json")
        .when()
            .get("/users/{username}", username)
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body("login", equalTo(username))
            .body("id", greaterThan(0))
            .body("type", equalTo("User"))
            .body("html_url", startsWith("https://github.com/"));
    }

    @Test
    @DisplayName("GET /users/{username}/followers returns followers with correct status and body")
    void getFollowers_returnsCorrectStatusAndBody() {
        String username = "manjyots";

        ValidatableResponse response =
            given()
                .accept("application/vnd.github.v3+json")
            .when()
                .get("/users/{username}/followers", username)
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("size()", greaterThanOrEqualTo(0))
                .body("login", everyItem(not(isEmptyOrNullString())))
                .body("id", everyItem(greaterThan(0)))
                .body("type", everyItem(equalTo("User")));
    }

    @Test
    @Tag("authenticated")
    @EnabledIfEnvironmentVariable(named = "GITHUB_TOKEN", matches = ".+")
    @DisplayName("GET /user returns accurate user info for authenticated user")
    void getAuthenticatedUser_returnsAccurateInfo() {
        String token = System.getenv("GITHUB_TOKEN");

        given()
            .accept("application/vnd.github.v3+json")
            .header("Authorization", "token " + token)
        .when()
            .get("/user")
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body("login", not(isEmptyOrNullString()))
            .body("id", greaterThan(0))
            .body("type", equalTo("User"))
            .body("plan", anyOf(nullValue(), notNullValue()));
    }
}

