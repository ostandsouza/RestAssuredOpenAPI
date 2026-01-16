package com.cms.util;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class RestUtil {

    /**
     * Executes HTTP request with given details
     *
     * @param method      HTTP method (GET, POST, PUT, DELETE)
     * @param baseUrl     Base URL
     * @param endpoint    Endpoint path
     * @param headers     Map of headers
     * @param queryParams Map of query parameters
     * @param pathParams  Map of path parameters
     * @param body        Request body (if applicable)
     * @return Response from RestAssured
     */
    public Response executeHttpRequest(String method,
                                       String baseUrl,
                                       String endpoint,
                                       Map<String, Object> headers,
                                       Map<String, Object> queryParams,
                                       Map<String, Object> pathParams,
                                       Map<String, Object> body) {

        RestAssured.baseURI = baseUrl;
        RequestSpecification request = RestAssured.given();

        // Set headers
        if (headers != null && !headers.isEmpty()) {
            headers.forEach((k, v) -> request.header(k, v));
        }

        // Set query params
        if (queryParams != null && !queryParams.isEmpty()) {
            queryParams.forEach((k, v) -> request.queryParam(k, v));
        }

        // Set path params
        if (pathParams != null && !pathParams.isEmpty()) {
            pathParams.forEach((k, v) -> request.pathParam(k, v));
        }

        // Set body for POST/PUT/PATCH
        if (body != null && !body.isEmpty() && (method.equalsIgnoreCase("POST")
                || method.equalsIgnoreCase("PUT")
                || method.equalsIgnoreCase("PATCH"))) {
            request.body(body);
        }

        Response response;

        switch (method.toUpperCase()) {
            case "GET":
                response = request.get(endpoint);
                break;
            case "POST":
                response = request.post(endpoint);
                break;
            case "PUT":
                response = request.put(endpoint);
                break;
            case "PATCH":
                response = request.patch(endpoint);
                break;
            case "DELETE":
                response = request.delete(endpoint);
                break;
            default:
                throw new IllegalArgumentException("Invalid HTTP method: " + method);
        }

        return response;
    }

    /**
     * Masks sensitive values in headers or request body for logging
     *
     * @param map Input map (headers/body)
     * @return Map with sensitive fields masked
     */
    public static Map<String, Object> maskSensitive(Map<String, Object> map) {
        if (map == null) return new HashMap<>();
        Map<String, Object> masked = new HashMap<>();
        Set<String> sensitiveKeys = Set.of("Authorization", "auth", "password", "token", "apiKey");

        map.forEach((k, v) -> {
            if (sensitiveKeys.contains(k)) {
                masked.put(k, "********");
            } else {
                masked.put(k, v);
            }
        });
        return masked;
    }
}
