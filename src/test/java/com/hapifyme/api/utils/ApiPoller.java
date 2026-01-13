package com.hapifyme.api.utils;

import io.restassured.response.Response;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static io.restassured.RestAssured.given;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class ApiPoller {

    public static String pollForConfirmationToken(String username, String apiKey) {
        final String url = "/user/retrieve_token.php";

        return await()
                .atMost(Duration.ofSeconds(120))
                .pollInterval(Duration.ofSeconds(4))
                .ignoreExceptions()
                .until(() -> {
                    Response response = given()
                            .header("Authorization", apiKey)   // only this
                            .queryParam("username_or_email",username)
                            .when()
                            .get(url);

                    System.out.printf("[POLL] Status: %d | Body: %s%n",
                            response.getStatusCode(),
                            response.asPrettyString());

                    if (response.getStatusCode() == 200) {
                        String token = response.jsonPath().getString("confirmation_token");
                        if (token != null && !token.trim().isEmpty()) {
                            System.out.println("TOKEN FOUND: " + token);
                            return token;
                        }
                    }
                    return null;
                }, notNullValue(String.class));
    }

}