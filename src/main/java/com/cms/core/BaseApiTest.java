package com.cms.core;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentHtmlReporter;
import com.cms.generator.TestDataParserUtil;
import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;

import java.util.HashMap;
import java.util.Map;

public class BaseApiTest {
    protected static ExtentReports extentReports;
    protected ExtentTest test;
    protected static Map<String, Object> globalPlaceholders = new HashMap<>();
    protected static RequestSpecification requestSpec;

    protected static Map<String, Object> testData;

    static {
        try {
            // Initialize ExtentReports
            ExtentHtmlReporter htmlReporter = new ExtentHtmlReporter("extentreports/ExtentReport.html");
            extentReports = new ExtentReports();
            extentReports.attachReporter(htmlReporter);

            // Load testing.json
            testData = TestDataParserUtil.loadTestData("testing/testing.json");

            // Generate token if authBaseUrl present
            if (testData.containsKey("authBaseUrl")) {
                String authUrl = (String) testData.get("authBaseUrl");
                String token = TestDataParserUtil.generateToken(authUrl, testData);
                globalPlaceholders.put("token", token);
            }

            // Setup RestAssured RequestSpecification
            requestSpec = RestAssured.given().log().all();
            Map<String, Object> headers = TestDataParserUtil.getCommonHeaders(testData);
            for (String key : headers.keySet()) {
                requestSpec.header(key, headers.get(key));
            }

            // Replace placeholders in headers
            TestDataParserUtil.replacePlaceholdersInMap(headers, globalPlaceholders);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void startTest(String testName) {
        test = extentReports.createTest(testName);
    }

    protected void endTest() {
        extentReports.flush();
    }
}
