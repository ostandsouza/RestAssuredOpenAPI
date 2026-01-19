package com.cms.util;

import com.cms.reporting.ExtentReportManager;
import com.cms.validator.SwaggerSchemaValidator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.restassured.response.Response;
import io.swagger.v3.oas.models.OpenAPI;
import org.testng.Assert;

public class RequestResponseUtils {

    public List<String[]> mismatches;
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{\\{(.*?)}}");

    private static SwaggerSchemaValidator schemaValidator;

    public static void init(OpenAPI openAPI) {
        if (openAPI == null) {
            throw new IllegalArgumentException("OpenAPI instance cannot be null");
        }
        schemaValidator = new SwaggerSchemaValidator(openAPI);
    }

    /**
     * Replace placeholders in body, headers, or params.
     * Placeholder format: {{key}}
     *
     * @param content Map<String,Object> (body, headers, queryParams, pathParams)
     * @param values  Map<String,Object> replacement values
     * @return Map<String,Object> with placeholders replaced
     */
    public static Map<String, Object> replacePlaceholders(Map<String, Object> content, Map<String, Object> values) {
        if (content == null || content.isEmpty()) return content;

        content.replaceAll((key, val) -> {
            if (val instanceof String s) {
                return replaceStringPlaceholders(s, values);
            }
            return val;
        });

        return content;
    }

    /**
     * Replace placeholders in a string
     */
    private static String replaceStringPlaceholders(String input, Map<String, Object> values) {
        if (input == null || input.isEmpty()) return input;

        Matcher matcher = PLACEHOLDER_PATTERN.matcher(input);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String key = matcher.group(1);
            Object replacement = values.getOrDefault(key, matcher.group(0));
            matcher.appendReplacement(sb, replacement.toString());
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    /**
     * Convert a Map<String,Object> to pretty JSON string
     */
    public static String getJsonString(Map<String, Object> map) {
        if (map == null || map.isEmpty()) return "{}";
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(map);
        } catch (Exception e) {
            return map.toString();
        }
    }

    /**
     * Replace placeholders in JSON body string directly
     */
    public static String replaceJsonPlaceholders(String jsonBody, Map<String, Object> values) {
        if (jsonBody == null || jsonBody.isEmpty()) return jsonBody;

        Matcher matcher = PLACEHOLDER_PATTERN.matcher(jsonBody);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String key = matcher.group(1);
            Object replacement = values.getOrDefault(key, matcher.group(0));
            matcher.appendReplacement(sb, replacement.toString());
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    /**
     * Merge two Maps: baseMap overwritten by overrideMap
     */
    public static Map<String, Object> mergeMaps(Map<String, Object> baseMap, Map<String, Object> overrideMap) {
        if (baseMap == null) return overrideMap;
        if (overrideMap != null) baseMap.putAll(overrideMap);
        return baseMap;
    }

    public static void validate(
            Response response,
            int expectedStatus,
            Object expectedBody,
            String path,
            String method
    ) {

        // 1️Status
        if(response.getStatusCode() == expectedStatus)
            ExtentReportManager.pass("Status code matched: " + expectedStatus);
        else  ExtentReportManager.fail(
                "Expected " + expectedStatus + " but got " + response.getStatusCode()
        );
        response.then().statusCode(expectedStatus);

        // 2️Body validation
        if (expectedBody != null) {
            validateBody(expectedBody, "", response);
            ExtentReportManager.pass("Response Body matches with expected result");
        }

        // 3️Swagger schema validation
        if (schemaValidator != null) {
            schemaValidator.validate(
                    path,
                    method,
                    expectedStatus,
                    response
            );
        }
    }

    private void compareJsonNodes(JsonNode expected, JsonNode actual, String parentPath) {
        if (expected.isObject() && actual.isObject()) {
            Iterator<String> fields = expected.fieldNames();
            while (fields.hasNext()) {
                String field = fields.next();
                String path = parentPath.isEmpty() ? field : parentPath + "." + field;
                if (actual.has(field)) compareJsonNodes(expected.get(field), actual.get(field), path);
                else mismatches.add(new String[]{path, expected.get(field).toString(), "Missing"});
            }
        } else if (expected.isArray() && actual.isArray()) {
            for (int i = 0; i < expected.size(); i++) {
                String path = parentPath + "[" + i + "]";
                JsonNode expectedItem = expected.get(i);
                boolean found = false;
                for (int j = 0; j < actual.size(); j++) {
                    if (expectedItem.equals(actual.get(j))) {
                        found = true;
                        break;
                    }
                }
                if (!found) mismatches.add(new String[]{path, expectedItem.toString(), "Not found"});
            }
        } else {
            if (!expected.equals(actual)) mismatches.add(new String[]{parentPath, expected.toString(), actual.toString()});
        }
    }

    private static void validateBody(
            Object expected,
            String jsonPath,
            Response response
    ) {

        if (expected instanceof Map<?, ?> map) {
            map.forEach((k, v) ->
                    validateBody(v, jsonPath + "." + k, response)
            );
            return;
        }

        if (expected instanceof List<?> list) {
            for (int i = 0; i < list.size(); i++) {
                validateBody(list.get(i), jsonPath + "[" + i + "]", response);
            }
            return;
        }
        Object actual = response.jsonPath().get(jsonPath.startsWith(".")?jsonPath.substring(1):jsonPath);

        Assert.assertNotNull(actual, "Value missing at path: " + jsonPath);
        Assert.assertEquals(actual.toString(), expected.toString(),
                "Mismatch at JSONPath: " + jsonPath);
    }

}
