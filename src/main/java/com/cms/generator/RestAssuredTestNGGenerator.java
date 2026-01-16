package com.cms.generator;

import com.cms.util.RequestResponseUtils;
import com.cms.util.RestUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.*;
import com.aventstack.extentreports.*;
import com.aventstack.extentreports.reporter.ExtentHtmlReporter;
import org.yaml.snakeyaml.Yaml;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.*;

public class RestAssuredTestNGGenerator {
    private RestUtil restUtil = new RestUtil();
    private RequestResponseUtils utils = new RequestResponseUtils();

    private ExtentReports extent;
    private ExtentTest test;

    private Map<String, Object> swagger;
    private Map<String, Object> testData;

    @BeforeSuite
    public void setupSuite() throws Exception {
        ExtentHtmlReporter htmlReporter = new ExtentHtmlReporter("TestExecutionReport.html");
        extent = new ExtentReports();
        extent.attachReporter(htmlReporter);

        // Load swagger & test data
        swagger = loadSwagger("swagger.yaml");
        testData = loadTestData("testing.json");
    }

    @AfterSuite
    public void teardownSuite() {
        extent.flush();
    }

    @DataProvider(name = "apiEndpoints")
    public Object[][] getEndpoints() {
        List<Map<String, Object>> paths = getPaths(swagger);
        Object[][] data = new Object[paths.size()][1];
        for (int i = 0; i < paths.size(); i++) {
            data[i][0] = paths.get(i);
        }
        return data;
    }

    @Test(dataProvider = "apiEndpoints")
    public void testEndpoint(Map<String, Object> pathItem) throws Exception {
        String baseUrl = (String) swagger.get("baseUrl");
        String endpoint = (String) pathItem.get("path");
        String httpMethod = ((String) pathItem.get("method")).toUpperCase();

        Map<String, Object> headers = (Map<String, Object>) pathItem.getOrDefault("headers", new HashMap<>());
        Map<String, Object> queryParams = (Map<String, Object>) pathItem.getOrDefault("queryParams", new HashMap<>());
        Map<String, Object> pathParams = (Map<String, Object>) pathItem.getOrDefault("pathParams", new HashMap<>());
        Map<String, Object> body = (Map<String, Object>) pathItem.getOrDefault("body", new HashMap<>());

        // Replace placeholders from test data
        headers = RequestResponseUtils.replacePlaceholders(headers, testData);
        queryParams = RequestResponseUtils.replacePlaceholders(queryParams, testData);
        pathParams = RequestResponseUtils.replacePlaceholders(pathParams, testData);
        body = RequestResponseUtils.replacePlaceholders(body, testData);

        // Replace path params in endpoint
        endpoint = replacePathParams(endpoint, pathParams);

        // Start test logging
        test = extent.createTest("API Test: " + httpMethod + " " + endpoint);

        Response response = restUtil.executeHttpRequest(httpMethod, baseUrl, endpoint, headers, queryParams, pathParams, body);

        // Log request + response
        test.info("Request Headers: " + RestUtil.maskSensitive(headers));
        test.info("Request Body: " + (body.isEmpty() ? "{}" : body.toString()));
        test.info("Response Status: " + response.getStatusCode());
        test.info("Response Body: " + response.getBody().asString());

        // Validate response schema
        Map<String, Object> responseSchema = (Map<String, Object>) pathItem.getOrDefault("responseSchema", new HashMap<>());
        boolean valid = utils.validateResponseSchema(responseSchema, response.getBody().asString(), "positive", swagger);

        test.pass("Schema validation: " + (valid ? "PASSED" : "FAILED"));

        // Assert 2xx status
        Assert.assertTrue(response.getStatusCode() / 100 == 2, "Expected 2xx status code");

        // Assert schema valid
        Assert.assertTrue(valid, "Response schema validation failed");
    }

    // ------------------------
    // Helper methods
    // ------------------------

    private String replacePathParams(String endpoint, Map<String, Object> pathParams) {
        if (pathParams != null && !pathParams.isEmpty()) {
            for (Map.Entry<String, Object> entry : pathParams.entrySet()) {
                endpoint = endpoint.replace("{" + entry.getKey() + "}", entry.getValue().toString());
            }
        }
        return endpoint;
    }

    private Map<String, Object> loadSwagger(String path) {
        try (InputStream in = new FileInputStream(path)) {
            Yaml yaml = new Yaml();
            return yaml.load(in);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load swagger.yaml from: " + path, e);
        }
    }

    private Map<String, Object> loadTestData(String path) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(new File(path), new TypeReference<Map<String, Object>>() {
            });
        } catch (Exception e) {
            throw new RuntimeException("Failed to load testing.json from: " + path, e);
        }
    }

    private List<Map<String, Object>> getPaths(Map<String, Object> swagger) {
        List<Map<String, Object>> result = new ArrayList<>();

        Map<String, Object> paths = (Map<String, Object>) swagger.get("paths");
        if (paths == null) return result;

        for (Map.Entry<String, Object> pathEntry : paths.entrySet()) {
            String endpoint = pathEntry.getKey();
            Map<String, Object> methods = (Map<String, Object>) pathEntry.getValue();

            for (Map.Entry<String, Object> methodEntry : methods.entrySet()) {
                String verb = methodEntry.getKey().toLowerCase();
                Map<String, Object> operation = (Map<String, Object>) methodEntry.getValue();

                Map<String, Object> node = new LinkedHashMap<>();
                node.put("path", endpoint);
                node.put("verb", verb);
                node.put("operation", operation);

                result.add(node);
            }
        }
        return result;
    }
}

