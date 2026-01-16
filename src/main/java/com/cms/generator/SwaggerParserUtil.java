package com.cms.generator;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.parser.OpenAPIV3Parser;

import java.util.HashMap;
import java.util.Map;

public class SwaggerParserUtil {

    private OpenAPI openAPI;

    public SwaggerParserUtil(String swaggerFilePath) {
        openAPI = new OpenAPIV3Parser().read(swaggerFilePath);
        if (openAPI == null) {
            throw new RuntimeException("Failed to parse swagger file: " + swaggerFilePath);
        }
    }

    /**
     * Get all endpoints and HTTP methods
     * @return Map<endpoint, Map<HTTP_METHOD, PathItem>>
     */
    public Map<String, Map<String, PathItem>> getAllEndpoints() {
        Map<String, Map<String, PathItem>> endpoints = new HashMap<>();

        if (openAPI.getPaths() != null) {
            for (String path : openAPI.getPaths().keySet()) {
                PathItem pathItem = openAPI.getPaths().get(path);
                Map<String, PathItem> verbs = new HashMap<>();

                if (pathItem.getGet() != null) verbs.put("GET", pathItem);
                if (pathItem.getPost() != null) verbs.put("POST", pathItem);
                if (pathItem.getPut() != null) verbs.put("PUT", pathItem);
                if (pathItem.getDelete() != null) verbs.put("DELETE", pathItem);
                if (pathItem.getPatch() != null) verbs.put("PATCH", pathItem);

                endpoints.put(path, verbs);
            }
        }

        return endpoints;
    }

    /**
     * Get request body schema for an endpoint + verb
     */
    public Schema<?> getRequestBodySchema(String endpoint, String verb) {
        if (openAPI.getPaths().get(endpoint) == null) return null;
        PathItem pathItem = openAPI.getPaths().get(endpoint);

        switch (verb.toUpperCase()) {
            case "POST":
                return pathItem.getPost() != null && pathItem.getPost().getRequestBody() != null
                        ? pathItem.getPost().getRequestBody().getContent().get("application/json").getSchema()
                        : null;
            case "PUT":
                return pathItem.getPut() != null && pathItem.getPut().getRequestBody() != null
                        ? pathItem.getPut().getRequestBody().getContent().get("application/json").getSchema()
                        : null;
            case "PATCH":
                return pathItem.getPatch() != null && pathItem.getPatch().getRequestBody() != null
                        ? pathItem.getPatch().getRequestBody().getContent().get("application/json").getSchema()
                        : null;
            case "GET":
            case "DELETE":
                return null;
            default:
                return null;
        }
    }

    /**
     * Get response body schema for an endpoint + verb + status code
     */
    public Schema<?> getResponseBodySchema(String endpoint, String verb, String statusCode) {
        if (openAPI.getPaths().get(endpoint) == null) return null;
        PathItem pathItem = openAPI.getPaths().get(endpoint);

        io.swagger.v3.oas.models.responses.ApiResponses responses = null;

        switch (verb.toUpperCase()) {
            case "POST": responses = pathItem.getPost().getResponses(); break;
            case "PUT": responses = pathItem.getPut().getResponses(); break;
            case "PATCH": responses = pathItem.getPatch().getResponses(); break;
            case "GET": responses = pathItem.getGet().getResponses(); break;
            case "DELETE": responses = pathItem.getDelete().getResponses(); break;
        }

        if (responses != null && responses.get(statusCode) != null) {
            if (responses.get(statusCode).getContent() != null &&
                    responses.get(statusCode).getContent().get("application/json") != null) {
                return responses.get(statusCode).getContent().get("application/json").getSchema();
            }
        }
        return null;
    }

    /**
     * Get header, query, path params for endpoint + verb
     */
    public Map<String, String> getParameters(String endpoint, String verb) {
        Map<String, String> params = new HashMap<>();
        if (openAPI.getPaths().get(endpoint) == null) return params;
        PathItem pathItem = openAPI.getPaths().get(endpoint);
        io.swagger.v3.oas.models.parameters.Parameter[] swaggerParams = null;

        switch (verb.toUpperCase()) {
            case "GET": swaggerParams = pathItem.getGet() != null ? pathItem.getGet().getParameters().toArray(new io.swagger.v3.oas.models.parameters.Parameter[0]) : null; break;
            case "POST": swaggerParams = pathItem.getPost() != null ? pathItem.getPost().getParameters().toArray(new io.swagger.v3.oas.models.parameters.Parameter[0]) : null; break;
            case "PUT": swaggerParams = pathItem.getPut() != null ? pathItem.getPut().getParameters().toArray(new io.swagger.v3.oas.models.parameters.Parameter[0]) : null; break;
            case "DELETE": swaggerParams = pathItem.getDelete() != null ? pathItem.getDelete().getParameters().toArray(new io.swagger.v3.oas.models.parameters.Parameter[0]) : null; break;
            case "PATCH": swaggerParams = pathItem.getPatch() != null ? pathItem.getPatch().getParameters().toArray(new io.swagger.v3.oas.models.parameters.Parameter[0]) : null; break;
        }

        if (swaggerParams != null) {
            for (io.swagger.v3.oas.models.parameters.Parameter p : swaggerParams) {
                params.put(p.getName(), p.getIn()); // value = location (header, path, query)
            }
        }
        return params;
    }
}