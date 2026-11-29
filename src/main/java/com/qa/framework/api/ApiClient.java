package com.qa.framework.api;

import com.qa.framework.config.ConfigReader;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

/**
 * API LAYER - shared request settings (base URL, JSON headers, logging, Allure attachment).
 * Every API client extends this so the settings live in ONE place.
 */
public abstract class ApiClient {

    protected RequestSpecification request() {
        RequestSpecification spec = new RequestSpecBuilder()
                .setBaseUri(ConfigReader.get("api.baseUrl"))
                .setContentType(ContentType.JSON)
                .setAccept("application/json")
                .addFilter(new AllureRestAssured())   // request + response appear in the Allure report
                .log(LogDetail.URI)
                .build();
        return given().spec(spec);
    }
}
