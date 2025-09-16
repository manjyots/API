package org.vodqa;

import io.restassured.http.ContentType;
import org.junit.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public class RestAssuredAdditionalTest extends ApiTestBase {

  @Test
  public void testUsersListMatchesSchema() {
    given().
      accept(ContentType.JSON).
    when().
      get("/users").
    then().
      assertThat().
      statusCode(200).
      contentType(ContentType.JSON).
      body(matchesJsonSchemaInClasspath("user-list-schema.json"));
  }

  @Test
  public void testSingleUserMatchesSchema() {
    given().
      accept(ContentType.JSON).
    when().
      get("/users/1").
    then().
      assertThat().
      statusCode(200).
      contentType(ContentType.JSON).
      body(matchesJsonSchemaInClasspath("user-schema.json"));
  }

  @Test
  public void testUnknownUserReturns404() {
    given().
      accept(ContentType.JSON).
    when().
      get("/users/9999").
    then().
      assertThat().
      statusCode(404);
  }
}

