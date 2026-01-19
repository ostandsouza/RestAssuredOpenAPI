package com.cms.validator;

import com.cms.reporting.ExtentReportManager;
import io.restassured.response.Response;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.ArraySchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;

import java.util.List;
import java.util.Map;

public class SwaggerSchemaValidator {
    private final OpenAPI openAPI;

    public SwaggerSchemaValidator(OpenAPI openAPI) {
        this.openAPI = openAPI;
    }

    public void validate(
            String rawPath,
            String method,
            int statusCode,
            Response response
    ) {
        String swaggerPath = normalizeSwaggerPath(rawPath);

        PathItem pathItem = openAPI.getPaths().get(swaggerPath);
        if (pathItem == null) {
            throw new IllegalStateException(
                    "Swagger path not found: " + swaggerPath
            );
        }

        PathItem.HttpMethod httpMethodEnum;
        try {
            httpMethodEnum = PathItem.HttpMethod.valueOf(method.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "Invalid HTTP method: " + method
            );
        }

        Operation operation = pathItem.readOperationsMap().get(httpMethodEnum);
        if (operation == null) {
            throw new IllegalStateException(
                    "Swagger operation not found: " +
                            httpMethodEnum + " " + swaggerPath
            );
        }

        ApiResponse apiResponse =
                operation.getResponses().get(String.valueOf(statusCode));

        if (apiResponse == null ||
                apiResponse.getContent() == null ||
                apiResponse.getContent().isEmpty()) {
            ExtentReportManager.logInfoDetails(
                    "No response schema defined for " + statusCode
            );
            return;
        }

        Schema<?> schema = apiResponse
                .getContent()
                .values()
                .iterator()
                .next()
                .getSchema();

        validateAgainstSchema(schema, response.jsonPath().get());

        ExtentReportManager.pass("Schema validated successfully");
    }

    @SuppressWarnings("unchecked")
    private void validateAgainstSchema(Schema<?> schema, Object body) {

        // Resolve $ref
        if (schema.get$ref() != null) {
            schema = resolveRef(schema.get$ref());
        }

        // null allowed
        if (body == null) return;

        // ARRAY
        if (schema instanceof ArraySchema arraySchema) {
            validateArraySchema(arraySchema, body);
            return;
        }

        // OBJECT
        if ("object".equals(schema.getType()) || schema.getProperties() != null) {
            validateObject(schema, body);
            return;
        }

        // PRIMITIVE
        validatePrimitive(schema, body);
    }

    @SuppressWarnings("unchecked")
    private void validateObject(Schema<?> schema, Object body) {

        if (!(body instanceof Map<?, ?> map)) {
            throw new AssertionError(
                    "Expected object but got " + body.getClass()
            );
        }

        // Required fields
        if (schema.getRequired() != null) {
            for (String req : schema.getRequired()) {
                if (!map.containsKey(req)) {
                    throw new AssertionError("Missing required field: " + req);
                }
            }
        }

        // 🔑 Recurse ONLY for object properties
        if (schema.getProperties() != null) {
            Map<String, Schema> props = schema.getProperties();
            for (Map.Entry<String, Schema> entry : props.entrySet()) {
                String field = entry.getKey();
                if (map.containsKey(field)) {
                    validateAgainstSchema(
                            entry.getValue(),
                            map.get(field)
                    );
                }
            }
        }
    }

    private void validatePrimitive(Schema<?> schema, Object body) {

        String type = schema.getType();

        switch (type) {
            case "string" -> {
                if (!(body instanceof String))
                    typeError("string", body);
            }
            case "integer" -> {
                if (!(body instanceof Integer || body instanceof Long))
                    typeError("integer", body);
            }
            case "number" -> {
                if (!(body instanceof Number))
                    typeError("number", body);
            }
            case "boolean" -> {
                if (!(body instanceof Boolean))
                    typeError("boolean", body);
            }
            default -> {
                // nullable / free-form
            }
        }
    }

    private void typeError(String expected, Object actual) {
        throw new AssertionError(
                "Type mismatch: expected " + expected + " but got " +
                        actual.getClass().getSimpleName()
        );
    }

    private void validateArraySchema(ArraySchema schema, Object body) {

        if (!(body instanceof List<?> list)) {
            throw new AssertionError("Expected array response but got: " + body.getClass());
        }

        Schema<?> itemSchema = schema.getItems();

        for (Object item : list) {
            validateAgainstSchema(itemSchema, item);
        }
    }

    private Schema<?> resolveRef(String ref) {
        String name = ref.replace("#/components/schemas/", "");
        return openAPI.getComponents().getSchemas().get(name);
    }

    private String normalizeSwaggerPath(String rawPath) {
        if (rawPath == null) return null;

        // Remove protocol + host
        rawPath = rawPath.replaceFirst("^https?://[^/]+", "");

        // Remove basePath (/query)
        if (rawPath.startsWith("/query")) {
            rawPath = rawPath.substring("/query".length());
        }

        // Remove query params
        int qIndex = rawPath.indexOf("?");
        if (qIndex != -1) {
            rawPath = rawPath.substring(0, qIndex);
        }

        return rawPath;
    }
}
