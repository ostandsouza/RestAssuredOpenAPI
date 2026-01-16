package com.cms.generator;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestDataParserUtil {

    private static ObjectMapper mapper = new ObjectMapper();

    public static Map<String, Object> loadTestData(String filePath) throws Exception {
        return mapper.readValue(new File(filePath), Map.class);
    }

    public static Map<String, Object> getCommonHeaders(Map<String, Object> testData) {
        if (testData.containsKey("headers")) {
            return (Map<String, Object>) testData.get("headers");
        }
        return new HashMap<>();
    }

    public static void replacePlaceholdersInMap(Map<String, Object> map, Map<String, Object> placeholders) {
        if (map == null) return;
        for (String key : map.keySet()) {
            Object value = map.get(key);
            if (value instanceof String) {
                String str = (String) value;
                for (String ph : placeholders.keySet()) {
                    str = str.replace("{{" + ph + "}}", placeholders.get(ph).toString());
                }
                map.put(key, str);
            }
        }
    }

    /**
     * Mock token generator - you can integrate your AuthManagement logic here
     */
    public static String generateToken(String authUrl, Map<String, Object> testData) {
        // For demo, returning a placeholder token
        return "demo-token-123";
    }

    /**
     * Extract positive test cases for a specific endpoint + env
     */
    public static List<Map<String, Object>> getPositiveTests(Map<String, Object> testData, String endpoint, String env) {
        if (testData.containsKey(endpoint)) {
            Map<String, Object> endpointData = (Map<String, Object>) testData.get(endpoint);
            if (endpointData.containsKey(env)) {
                Map<String, Object> envData = (Map<String, Object>) endpointData.get(env);
                return (List<Map<String, Object>>) envData.get("positive");
            }
        }
        return null;
    }

    /**
     * Extract negative test cases for a specific endpoint + env
     */
    public static List<Map<String, Object>> getNegativeTests(Map<String, Object> testData, String endpoint, String env) {
        if (testData.containsKey(endpoint)) {
            Map<String, Object> endpointData = (Map<String, Object>) testData.get(endpoint);
            if (endpointData.containsKey(env)) {
                Map<String, Object> envData = (Map<String, Object>) endpointData.get(env);
                return (List<Map<String, Object>>) envData.get("negative");
            }
        }
        return null;
    }
}

