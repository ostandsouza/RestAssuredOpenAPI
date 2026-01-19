package com.cms.parser;

import com.cms.model.ApiEndpoint;
import com.cms.model.ApiOperation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.parser.OpenAPIV3Parser;

import java.util.HashMap;
import java.util.Map;

public class SwaggerParserUtil {

    public final OpenAPI openAPI;

    public SwaggerParserUtil(String swaggerPath) {
        openAPI = new OpenAPIV3Parser().read(swaggerPath);
        if (openAPI == null) {
            throw new RuntimeException("Failed to load swagger.json");
        }
    }

    public Map<String, ApiEndpoint> parse() {
        Map<String, ApiEndpoint> endpoints = new HashMap<>();

        openAPI.getPaths().forEach((path, item) -> {
            Map<String, ApiOperation> ops = new HashMap<>();

            add("GET", item.getGet(), ops);
            add("POST", item.getPost(), ops);
            add("PUT", item.getPut(), ops);
            add("DELETE", item.getDelete(), ops);

            endpoints.put(path, new ApiEndpoint(path, ops));
        });

        return endpoints;
    }

    private void add(String method, Operation op, Map<String, ApiOperation> map) {
        if (op != null) {
            map.put(method, new ApiOperation(method, op));
        }
    }
}