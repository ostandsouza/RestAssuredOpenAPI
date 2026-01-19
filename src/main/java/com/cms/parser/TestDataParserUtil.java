package com.cms.parser;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class TestDataParserUtil {

    private final JsonNode root;

    private static final ObjectMapper mapper = new ObjectMapper();

    public TestDataParserUtil(String path) {
        try {
            root = new ObjectMapper().readTree(new File(path));
        } catch (Exception e) {
            throw new RuntimeException("Unable to read testing.json", e);
        }
    }

    public String getApiBaseUrl(String env) {
        return root.path("apiBaseUrl")
                .asText()
                .replace("{{env}}", env);
    }

    public String getAuthBaseUrl() {
        if(root.has("authBaseUrl"))
            return root.path("authBaseUrl").asText();
        return "";
    }

    public Map<String, Object> getGlobalHeaders() {
        return jsonToMap(root.path("headers"));
    }

    public JsonNode getTestCases(String path, String env) {
        return root.path(path).path(env);
    }

    public List<Map<String, Object>> jsonToList(JsonNode node) {
        if (node == null || node.isNull()) {
            return List.of();
        }

        try {
            return mapper.convertValue(
                    node,
                    new TypeReference<List<Map<String, Object>>>() {}
            );
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Failed to convert JSON steps to List", e);
        }
    }

    public Map<String, Object> jsonToMap(JsonNode node) {
        if (node == null || node.isNull()) {
            return null;
        }

        try {
            return mapper.convertValue(
                    node,
                    new TypeReference<Map<String, Object>>() {}
            );
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Failed to convert JSON node to Map", e);
        }
    }

    public Object jsonToObject(JsonNode node) {
        if (node == null || node.isNull()) return null;

        try {
            return mapper.convertValue(node, Object.class);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Failed to convert JSON node to Object", e);
        }
    }

    public Set<String> getTestedEndpoints(String env) {

        Set<String> endpoints = new LinkedHashSet<>();

        root.fields().forEachRemaining(entry -> {
            String key = entry.getKey();

            // Skip global keys
            if (!key.startsWith("/")) return;

            JsonNode endpointNode = entry.getValue();
            if (!endpointNode.has(env)) return;

            JsonNode envNode = endpointNode.get(env);
            if (envNode.has("positive") || envNode.has("negative")) {
                endpoints.add(key);
            }
        });

        return endpoints;
    }
}