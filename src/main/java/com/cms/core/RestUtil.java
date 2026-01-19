package com.cms.core;

import com.cms.util.RequestLogger;
import com.cms.util.ResponseLogger;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class RestUtil {


    private final RequestLogger requestLogger;
    private final ResponseLogger responseLogger;

    public RestUtil(RequestLogger requestLogger,
                           ResponseLogger responseLogger) {
        this.requestLogger = requestLogger;
        this.responseLogger = responseLogger;
    }

    public Response execute(String baseUrl,
                            String path,
                            String method,
                            Map<String, Object> headers,
                            Map<String, Object> queryParams,
                            Map<String, Object> body) {

        headers = headers != null ? headers : Collections.emptyMap();
        queryParams = queryParams != null ? queryParams : Collections.emptyMap();

        RequestSpecification req = RestAssured
                .given()
                .baseUri(baseUrl)
                .headers(headers)
                .queryParams(queryParams)
                .contentType("application/json");

        if (body != null) {
            req.body(body);
        }

        requestLogger.logRequest(baseUrl, path, headers, queryParams, null, body);

        Response response = switch (method.toUpperCase()) {
            case "POST" -> req.post(path);
            case "GET" -> req.get(path);
            case "PUT" -> req.put(path);
            case "DELETE" -> req.delete(path);
            default -> throw new IllegalArgumentException("Unsupported method");
        };

        responseLogger.logResponse(response);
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
