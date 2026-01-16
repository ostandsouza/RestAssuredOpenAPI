package com.cms.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import io.restassured.http.Header;
import java.util.*;

public class MaskingService {
    private final List<String> sensitiveKeys = Arrays.asList(
            "token", "id", "bucket", "url", "key", "next", "prev", "offset", "client", "secret"
    );

    public List<Header> maskHeaders(List<Header> headers) {
        if (headers == null) return headers;
        List<Header> masked = new ArrayList<>();
        for (Header h : headers) {
            String value = h.getValue();
            if (containsSensitiveKey(h.getName()) && !isPlaceholder(value)) {
                value = "**********";
            }
            masked.add(new Header(h.getName(), value));
        }
        return masked;
    }

    public Map<String, Object> maskParams(Map<String, Object> params) {
        if (params == null) return params;
        Map<String, Object> masked = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : params.entrySet()) {
            Object value = e.getValue();
            if (containsSensitiveKey(e.getKey()) && value != null && !isPlaceholder(value.toString())) {
                value = "**********";
            }
            masked.put(e.getKey(), value);
        }
        return masked;
    }

    public String maskJsonBody(String jsonBody) {
        if (jsonBody == null || jsonBody.isEmpty()) return jsonBody;
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(jsonBody);
            maskNode(root);
            return mapper.writeValueAsString(root);
        } catch (Exception e) {
            return jsonBody;
        }
    }

    private void maskNode(JsonNode node) {
        if (node.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> f = fields.next();
                if (containsSensitiveKey(f.getKey()) && !f.getValue().isArray()) {
                    ((ObjectNode) node).put(f.getKey(), "**********");
                } else {
                    maskNode(f.getValue());
                }
            }
        } else if (node.isArray()) {
            for (JsonNode elem : node) {
                maskNode(elem);
            }
        }
    }

    private boolean containsSensitiveKey(String key) {
        if (key == null) return false;
        String k = key.toLowerCase();
        return sensitiveKeys.stream().anyMatch(k::contains);
    }

    private boolean isPlaceholder(String value) {
        return value.startsWith("{{") || value.isBlank() || value.startsWith("Invalid");
    }
}
