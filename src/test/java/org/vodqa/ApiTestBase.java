package org.vodqa;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.http.Fault;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.AfterClass;
import org.junit.BeforeClass;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.put;
import static com.github.tomakehurst.wiremock.client.WireMock.delete;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;

public abstract class ApiTestBase {

  protected static WireMockServer wireMockServer;

  @BeforeClass
  public static void globalSetUp() {
    wireMockServer = new WireMockServer(WireMockConfiguration.options().dynamicPort());
    wireMockServer.start();
    WireMock.configureFor("localhost", wireMockServer.port());

    RestAssured.baseURI = "http://localhost:" + wireMockServer.port();

    // Stub: GET /users -> list of users with ids 1..5
    String usersArray = "[" +
        "{\"userId\":1,\"userName\":\"Robert\",\"employer\":\"facebook\",\"location\":{\"state\":\"California\",\"city\":\"San Jose\"}}," +
        "{\"userId\":2,\"userName\":\"Alice\",\"employer\":\"meta\",\"location\":{\"state\":\"California\",\"city\":\"Menlo Park\"}}," +
        "{\"userId\":3,\"userName\":\"Bob\",\"employer\":\"Google\",\"location\":{\"state\":\"California\",\"city\":\"Mountain View\"}}," +
        "{\"userId\":4,\"userName\":\"Carol\",\"employer\":\"Amazon\",\"location\":{\"state\":\"Washington\",\"city\":\"Seattle\"}}," +
        "{\"userId\":5,\"userName\":\"Steve\",\"employer\":\"Apple\",\"location\":{\"state\":\"California\",\"city\":\"San Francisco\"}}" +
        "]";

    wireMockServer.stubFor(get(urlEqualTo("/users"))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", ContentType.JSON.toString())
            .withBody(usersArray)));

    // Stub: GET /users/1
    wireMockServer.stubFor(get(urlEqualTo("/users/1"))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", ContentType.JSON.toString())
            .withBody("{\"userId\":1,\"userName\":\"Robert\",\"employer\":\"facebook\",\"location\":{\"state\":\"California\",\"city\":\"San Jose\"}}")));

    // Stub: GET /users/5
    wireMockServer.stubFor(get(urlEqualTo("/users/5"))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", ContentType.JSON.toString())
            .withBody("{\"userId\":5,\"userName\":\"Steve\",\"employer\":\"Apple\",\"location\":{\"state\":\"California\",\"city\":\"San Francisco\"}}")));

    // Stub: GET /users/9999 -> 404
    wireMockServer.stubFor(get(urlEqualTo("/users/9999"))
        .willReturn(aResponse().withStatus(404)));

    // Stub: POST /users -> echoes minimal array with userName Andy
    String postRequestBody = "[{\"userName\":\"Andy\",\"employer\":\"Google\",\"location\":{\"state\":\"California\",\"city\":\"Mountain View\"}}]";
    wireMockServer.stubFor(post(urlEqualTo("/users"))
        .withRequestBody(equalToJson(postRequestBody, true, true))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", ContentType.JSON.toString())
            .withBody(postRequestBody)));

    // Stub: PUT /users/1 -> returns updated name
    wireMockServer.stubFor(put(urlEqualTo("/users/1"))
        .withRequestBody(equalToJson("{\"userName\":\"Taylor\"}", true, true))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", ContentType.JSON.toString())
            .withBody("{\"userId\":1,\"userName\":\"Taylor\"}")));

    // Stub: DELETE /users/6 -> 200 OK
    wireMockServer.stubFor(delete(urlEqualTo("/users/6"))
        .willReturn(aResponse().withStatus(200)));
  }

  @AfterClass
  public static void globalTearDown() {
    if (wireMockServer != null) {
      wireMockServer.stop();
    }
  }
}

