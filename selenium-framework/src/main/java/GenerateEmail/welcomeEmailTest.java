package GenerateEmail;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import org.json.JSONObject;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.assertEquals;

public class welcomeEmailTest {

    // Method to generate access token
    public String getAccessToken() {
        RestAssured.baseURI = "https://ims-na1-stg1.adobelogin.com";

        Response response = given()
            .header("Content-Type", "application/x-www-form-urlencoded")
            .cookie("relay=b7013e11-fe8c-4abc-9326-24cbd4a674cf; ftrset=505")
            .formParam("client_id", "APO1")
            .formParam("client_secret", "ab5f0c0d-e270-40e5-acdf-8612e1cadb99")
            .formParam("code", "eyJhbGciOiJSUzI1NiJ9.eyJpZCI6ImFwbzEiLCJzY29wZSI6IkFkb2JlSUQscmVhZF9wcm9maWxlLEFQTy4oLispLG9wZW5pZCIsImFzIjpudWxsLCJjcmVhdGVkX2F0IjoiMTMwNDY4NDE4NjQ5NCIsImV4cGlyZXNfaW4iOiIyNTkyMDAwMDAwMDAiLCJ1c2VyX2lkIjoiYXBvMUBBZG9iZUlEIiwiY2xpZW50X2lkIjoiQVBPMSIsInR5cGUiOiJhdXRob3JpemF0aW9uX2NvZGUifQ.XK_Bv6FWa_YCxnwcgEWiWbDl07ZzHSxsNQH58DUbpHHZsQ6LQrTpwJtwGOZQaPbWbj8Nbke2n3YlqpCiq5oBgAeZCzJ03zVKVPw8nzoBZkXchjLZLyfYgamHmDkoGfaRj2xyUWrX_-qgovzVWoCYdMLXmq1pJw_2mOv4gytlQQth0BU1QQMpdXwB3n80XfDRPSXjSUgT9t7_jt8uPESKBuGy3huG8rPkUVhH5faJuexGg_EjfYQ6-mnboX7RwkCEQh8CrrA2nZKyrRnzbs7LPjJuySNhdaWtna-EONCr404KM9Lrxm9-H5OAOFGp46WZ80pfqE1W_GhLCf3c2VqP_A")
            .formParam("grant_type", "authorization_code")
            .post("/ims/token/v1");

        String accessToken = response.jsonPath().getString("access_token");
        System.out.println("Access Token: " + accessToken);
        return accessToken;
    }

    // Test method to send welcome email using the token
    @Test
    public void sendWelcomeEmail() {
        String token = getAccessToken();
        String emailID = "shaliniv@adobe.com";

        RestAssured.baseURI = "https://stage.postoffice.adobe.com";

        Response response = given()
            .header("Accept", "application/json")
            .header("Authorization", "Bearer " + token)
            .header("Content-Type", "application/json")
            .cookie("Path", "/")
            .body("{ \"toList\": \"" + emailID + "\" }")
            .post("/po-server/message?templateName=ims_cc_welcome&channel=email");

        System.out.println("Response Code: " + response.getStatusCode());
        System.out.println("Response Body: " + response.getBody().asString());

        assertEquals(response.getStatusCode(), 200, "Expected status code 200");

        // Parse the JSON response
        JSONObject jsonObject = new JSONObject(response.getBody().asString());

        // Extract requestId
        String requestID = jsonObject.getString("requestId");

        // Print the result
        System.out.println("Request ID: " + requestID);

    }
}