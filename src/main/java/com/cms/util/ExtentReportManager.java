package com.cms.util;

import java.util.List;
import java.util.Map;
import com.aventstack.extentreports.reporter.ExtentHtmlReporter;

public class ExtentReportManager {

    // Initialize report
    public static void initReport(String reportPath) {
//        ExtentHtmlReporter.initReports(reportPath);
    }

    // Create a test
    public static void createTest(String testName, String description) {
//        ExtentHtmlReporter.createTest(testName, description);
    }

    // Flush report
    public static void flushReport() {
//        ExtentHtmlReporter.flushReports();
    }

    // ------------------------------
    // Logging methods
    // ------------------------------

    public static void logInfoDetails(String message) {
//        ExtentHtmlReporter.logInfo(message);
    }

    public static void logPassDetails(String message) {
//        ExtentHtmlReporter.logPass(message);
    }

    public static void logFailureDetails(String message) {
//        ExtentHtmlReporter.logFail(message);
    }

    public static void logWarningDetails(String message) {
//        ExtentHtmlReporter.logWarning(message);
    }

    public static void logExceptionDetails(Exception e) {
        if (e != null) {
//            ExtentHtmlReporter.logFail("<pre>" + e.toString() + "</pre>");
            e.printStackTrace();
        }
    }

    // ------------------------------
    // Structured loggers
    // ------------------------------

    // Log request/response headers
    public static void logHeaders(List<?> headers) {
        if (headers != null && !headers.isEmpty()) {
            for (Object header : headers) {
//                ExtentHtmlReporter.logInfo(header.toString());
            }
        }
    }

    // Log query or path params
    public static void logQueryParams(Map<String, String> queryParams) {
//        ExtentHtmlReporter.logParams((Map) queryParams, "Query");
    }

    public static void logPathParams(Map<String, String> pathParams) {
//        ExtentHtmlReporter.logParams((Map) pathParams, "Path");
    }

    // Log JSON body (request or response)
    public static void logJson(String json) {
//        ExtentHtmlReporter.logJson(json);
    }
}
