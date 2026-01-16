package com.cms.util;

import com.cms.generator.TestDataParserUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.restassured.response.Response;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

public class RequestResponseUtils {

    public List<String[]> mismatches;
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{\\{(.*?)}}");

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

    public boolean validateResponseSchema(Map<String, Object> responseSchema,
                                          String responseBody,
                                          String scenarioType,
                                          Map<String, Object> swagger) {
        try {
            ObjectMapper mapper = new ObjectMapper();

            String schemaJson = mapper.writeValueAsString(responseSchema);
            JsonNode schemaNode = mapper.readTree(schemaJson);
            JsonNode responseNode = mapper.readTree(responseBody);

            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
            JsonSchema schema = factory.getSchema(schemaNode);

            Set<ValidationMessage> validationResult = schema.validate(responseNode);

            String apiName = swagger.get("info") != null
                    ? ((Map<String, Object>) swagger.get("info")).get("title").toString()
                    : "API";

            if (validationResult.isEmpty()) {
                ExtentReportManager.logPassDetails(
                        apiName + " | " + scenarioType.toUpperCase() + " | Response schema validation PASSED");
                return true;
            } else {
                ExtentReportManager.logFailureDetails(
                        apiName + " | " + scenarioType.toUpperCase() + " | Response schema validation FAILED");

                for (ValidationMessage msg : validationResult) {
                    ExtentReportManager.logFailureDetails(msg.getMessage());
                }
                return false;
            }
        } catch (Exception e) {
            ExtentReportManager.logFailureDetails(
                    "Exception during " + scenarioType.toUpperCase() + " schema validation");
            ExtentReportManager.logExceptionDetails(e);
            return false;
        }
    }


    /**
     * Validates response against expected JSON schema
     */
    public boolean validateResponseSchema(Map<String, Object> schema, Response response) {
        return validateJsonSchema(schema, response.getBody().asString());
    }

    public static boolean validateJsonSchema(Map<String, Object> schemaMap, String responseBody) {
        try {
            ObjectMapper mapper = new ObjectMapper();

            String schemaJson = mapper.writeValueAsString(schemaMap);
            JsonNode schemaNode = mapper.readTree(schemaJson);
            JsonNode responseNode = mapper.readTree(responseBody);

            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
            JsonSchema schema = factory.getSchema(schemaNode);

            Set<ValidationMessage> validationResult = schema.validate(responseNode);

            if (validationResult.isEmpty()) {
                ExtentReportManager.logPassDetails("JSON Schema validation passed");
                return true;
            } else {
                ExtentReportManager.logFailureDetails("JSON Schema validation failed");
                for (ValidationMessage msg : validationResult) {
                    ExtentReportManager.logFailureDetails(msg.getMessage());
                }
                return false;
            }
        } catch (Exception e) {
            ExtentReportManager.logFailureDetails("Exception during JSON Schema validation");
            ExtentReportManager.logExceptionDetails(e);
            return false;
        }
    }

    public void validateSchema(Object schemaObj, String requestBodyContent, String context)
            throws JsonProcessingException {
        JsonNode schemaNode = objectMapper.valueToTree(schemaObj);
        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V4);
        JsonNode requestJson = objectMapper.readTree(requestBodyContent);
        JsonSchema jsonSchema = factory.getSchema(schemaNode);
        Set<ValidationMessage> result = jsonSchema.validate(requestJson);
        displayValidationResult(result, context);
    }

    private void displayValidationResult(Set<ValidationMessage> result, String context) {
        if (result.isEmpty()) {
            ExtentReportManager.logPassDetails(context + " - Schema validation successful");
        } else {
            for (ValidationMessage msg : result) {
                ExtentReportManager.logFailureDetails(context + " - " + msg.getMessage());
            }
        }
    }

    public void compareResponse(String expectedJson, String actualJson) throws JsonProcessingException {
        mismatches = new ArrayList<>();
        if (expectedJson == null && actualJson == null) return;
        if (expectedJson == null || actualJson == null) {
            mismatches.add(new String[]{"root", expectedJson, actualJson});
            logMismatches();
            return;
        }
        JsonNode expectedNode = objectMapper.readTree(expectedJson);
        JsonNode actualNode = objectMapper.readTree(actualJson);
        compareJsonNodes(expectedNode, actualNode, "");
        logMismatches();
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

    private void logMismatches() {
        if (mismatches != null && !mismatches.isEmpty()) {
            StringBuilder sb = new StringBuilder("<table border='1' style='border-collapse:collapse; width:100%'>");
            sb.append("<tr style='background-color:Moccasin'><th>Path</th><th>Expected</th><th>Actual</th></tr>");
            for (String[] mismatch : mismatches) {
                sb.append("<tr><td>").append(mismatch[0]).append("</td>")
                        .append("<td>").append(mismatch[1]).append("</td>")
                        .append("<td>").append(mismatch[2]).append("</td></tr>");
            }
            sb.append("</table>");
            ExtentReportManager.logFailureDetails("Expected Response doesn't match Actual Response");
            ExtentReportManager.logInfoDetails(sb.toString());
        } else {
            ExtentReportManager.logPassDetails("Expected Response matches Actual Response");
        }
    }

}
