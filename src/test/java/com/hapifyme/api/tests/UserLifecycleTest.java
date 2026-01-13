package com.hapifyme.api.tests;

import com.hapifyme.api.models.*;
import com.hapifyme.api.utils.ApiPoller;
import com.hapifyme.api.utils.DataGenerator;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class UserLifecycleTest {

    private String baseUrl = "https://test.hapifyme.com/api"; // Hardcoded base URL
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private String apiKey;
    private String userId;
    private String confirmationToken;
    private String bearerToken;

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = baseUrl;

        // Generate random data
        email = DataGenerator.generateRandomEmail();
        password = DataGenerator.generateRandomPassword();
        firstName = DataGenerator.generateRandomFirstName();
        lastName = DataGenerator.generateRandomLastName();
    }
    private String registeredUsername;
    @Test(priority = 1)
    public void testRegisterUser() {
        System.out.println("Etapa 1: REGISTER (api key + userid)");
        UserRegisterRequest request = new UserRegisterRequest(email, password, firstName, lastName);

        Response response = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(request)
                .post("/user/register.php");

        System.out.println("Register Response Status: " + response.getStatusCode());
        System.out.println("Register Response Body: " + response.asPrettyString());

        Assert.assertEquals(response.getStatusCode(), 201, "Register status code should be 201");

        UserRegisterResponse registerResponse = response.as(UserRegisterResponse.class);
        apiKey = registerResponse.getApiKey();
        userId = registerResponse.getUserId();
        email = registerResponse.getEmail();
        firstName = registerResponse.getFirstName();
        lastName = registerResponse.getLastName();
        registeredUsername = registerResponse.getUsername();

        Assert.assertNotNull(apiKey, "API key should not be null");
        Assert.assertNotNull(userId, "User ID should not be null");
    }

    @Test(priority = 2, dependsOnMethods = "testRegisterUser")
    public void testPollForConfirmationToken() {
        System.out.println("Etapa 2: Asteptam token-ul de confirmare");
        confirmationToken = ApiPoller.pollForConfirmationToken(registeredUsername, apiKey);
        Assert.assertNotNull(confirmationToken, "Confirmation token should not be null");
    }

    @Test(priority = 3, dependsOnMethods = "testPollForConfirmationToken")
    public void testConfirmEmail() {
        System.out.println("Etapa 3: Confirmam contul");
        Response response = RestAssured.given()
                .queryParam("token", confirmationToken)
                .get("/user/confirm_email.php");

        Assert.assertEquals(response.getStatusCode(), 200, "Confirm email status code should be 200");
    }

    @Test(priority = 4, dependsOnMethods = "testConfirmEmail")
    public void testLoginUser() {
        System.out.println("Etapa 4: LOGIN (Bearer token)");
        UserLoginRequest request = new UserLoginRequest(registeredUsername, password);

        Response response = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(request)
                .post("/user/login.php");

        Assert.assertEquals(response.getStatusCode(), 200, "Login status code should be 200");

        UserLoginResponse loginResponse = response.as(UserLoginResponse.class);
        bearerToken = loginResponse.getToken();

        Assert.assertNotNull(bearerToken, "Bearer token should not be null");
    }

    @Test(priority = 5, dependsOnMethods = "testLoginUser")
    public void testGetAndValidateProfile() {
        System.out.println("Etapa 5: Read & Validate");
        Response response = RestAssured.given()
                .header("Authorization", apiKey)
                .get("/user/get_profile.php");

        Assert.assertEquals(response.getStatusCode(), 200, "Get profile status code should be 200");

        UserProfileResponse profile = response.as(UserProfileResponse.class);
        Assert.assertEquals(profile.getEmail(), email, "Email should match");
        Assert.assertEquals(profile.getFirstName(), firstName, "First name should match");
        Assert.assertEquals(profile.getLastName(), lastName, "Last name should match");
    }

    @Test(priority = 6, dependsOnMethods = "testGetAndValidateProfile")
    public void testUpdateProfile() {
        System.out.println("Etapa 6: Update profile");
        String newFirstName = DataGenerator.generateRandomFirstName();
        String newLastName = DataGenerator.generateRandomLastName();

        UserUpdateRequest request = new UserUpdateRequest(newFirstName, newLastName);

        Response response = RestAssured.given()
                .header("Authorization", apiKey)
                .contentType(ContentType.JSON)
                .body(request)
                .put("/user/update_profile.php");

        Assert.assertEquals(response.getStatusCode(), 200, "Update profile status code should be 200");

        // Update local variables for validation in next steps if needed
        firstName = newFirstName;
        lastName = newLastName;
    }

    @Test(priority = 7, dependsOnMethods = "testUpdateProfile")
    public void testDeleteProfile() {
        System.out.println("Etapa 7: Delete profile with bearer token");
        Response response = RestAssured.given()
                .header("Authorization", "Bearer " + bearerToken)
                .delete("/user/delete_profile.php");

        Assert.assertEquals(response.getStatusCode(), 200, "Delete profile status code should be 200");
    }

    @Test(priority = 8, dependsOnMethods = "testDeleteProfile")
    public void testNegativeGetProfileAfterDelete() {
        System.out.println("Etapa 8: Negative Testing: Get profile");
        Response response = RestAssured.given()
                .queryParam("api_key", apiKey)
                .get("/user/get_profile.php");

        System.out.println("Status primit după ștergere: " + response.getStatusCode());

        Assert.assertTrue(response.getStatusCode() == 404 || response.getStatusCode() == 401,
                "Utilizatorul ar trebui să fie șters.");
    }
}