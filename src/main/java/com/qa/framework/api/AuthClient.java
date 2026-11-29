package com.qa.framework.api;

import com.qa.framework.config.ConfigReader;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

/** POST /auth -> returns a token used for update / delete calls. */
public class AuthClient extends ApiClient {

    @Step("Request auth token")
    public Response createToken(String username, String password) {
        Map<String, String> body = new HashMap<>();
        body.put("username", username);
        body.put("password", password);
        return request().body(body).post("/auth");
    }

    /** Uses the credentials from config / environment variables. */
    public String getToken() {
        Response r = createToken(ConfigReader.get("api.username"), ConfigReader.get("api.password"));
        String token = r.jsonPath().getString("token");
        if (token == null) {
            throw new IllegalStateException("Auth failed: " + r.asString());
        }
        return token;
    }
}
