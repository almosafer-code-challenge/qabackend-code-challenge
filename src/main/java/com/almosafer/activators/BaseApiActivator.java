package com.almosafer.activators;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.http.Method;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Properties;
import java.util.logging.Logger;

public class BaseApiActivator {

    private static final Logger logger = Logger.getLogger(BaseApiActivator.class.getName());
    Map<String, String> headerParameters;
    Map<String, String> queryParameters;
    Map<String, String> pathParameters;
    private String baseUrl;
    private String requestBody;

    public BaseApiActivator() {
        RestAssured.useRelaxedHTTPSValidation();
        this.baseUrl = getDefaultBaseUrl();
    }

    public BaseApiActivator(String baseUrl) {
        RestAssured.useRelaxedHTTPSValidation();
        this.baseUrl = baseUrl;
    }

    @BeforeEach
    public void resetParameters() {
        headerParameters = null;
        queryParameters = null;
        pathParameters = null;
        requestBody = null;
    }


    public void setHeaders(Map<String, String> headerMap) {
        this.headerParameters = headerMap;
    }

    public void setQueryParameters(Map<String, String> queryParameterMap) {
        this.queryParameters = queryParameterMap;
    }

    public void setPathParameters(Map<String, String> pathParameterMap) {
        this.pathParameters = pathParameterMap;
    }

    public void setRequestBody(String requestBody) {
        this.requestBody = requestBody;
    }

    public Response sendAPIRequest(Method httpMethod, String resourceURL) {

        RequestSpecification requestSpecs = RestAssured.given().baseUri(baseUrl);

        if (queryParameters != null) requestSpecs.queryParams(queryParameters);
        if (headerParameters != null) requestSpecs.headers(headerParameters);
        if (pathParameters != null) requestSpecs.pathParams(pathParameters);
        if (requestBody != null) requestSpecs.body(requestBody).contentType(ContentType.JSON);

        Response response = requestSpecs.when().log().all().request(httpMethod, resourceURL);
        logResponse(response);
        return response;
    }

    private void logResponse(Response response) {
        System.out.println("Response Code: " + response.statusCode() + "\n" + response.asString());
    }

    // Asserting value of full string
    public void assertFieldEquals(Response response, String jsonPath, String expectedValue) {
        // Extract the field value from the JSON response
        String actualValue = response.getBody().jsonPath().getString(jsonPath);

        // Assert that the value exactly matches the expected value
        Assertions.assertEquals(expectedValue, actualValue);
        System.out.println("Expected:" + expectedValue + " Actual:" + actualValue);
    }

    // Asserts any Json path is not null
    public void assertFieldNotNull(Response response, String jsonPath) {
        // Extract the field value from the JSON response
        Object actualValue = response.getBody().jsonPath().get(jsonPath);
        Assertions.assertNotNull(actualValue);
        System.out.println("Field is not null");
    }


    // Compares Strings: the actual with the expected for any part of the response body ( Partial )
    public void assertPartialValue(Response response, String jsonPath, String expectedSubstring) {
        // Extract the field value from the JSON response
        String actualValue = response.getBody().jsonPath().getString(jsonPath);

        // Assert that the value contains the expected substring
        Assertions.assertTrue(actualValue.contains(expectedSubstring));
        System.out.println("partial value is found in the response");
    }



    private String getDefaultBaseUrl() {
        Properties props = new Properties();
        try (InputStream input = BaseApiActivator.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input != null) {
                props.load(input);
                return props.getProperty("base_url");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return "";
    }

    public void assertThatStatusCodeEquals(Response response, int expectedStatusCode) {
        Assertions.assertEquals(expectedStatusCode, response.getStatusCode(), "The code of the Response is different than expected");
    }

    public String convertPojoToString(Object requestPojo) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.writeValueAsString(requestPojo);
        } catch (IOException e) {
            throw new RuntimeException("Failed to serialize POJO to JSON", e);
        }
    }
}
