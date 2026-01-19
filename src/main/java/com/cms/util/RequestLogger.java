package com.cms.util;

import com.cms.reporting.ExtentReportManager;
import io.restassured.http.Header;

import java.util.Map;

public class RequestLogger {

    private final MaskingService maskingService;

    public RequestLogger(MaskingService maskingService) {
        this.maskingService = maskingService;
    }

    public void logRequest(String baseUrl, String path, Map<String, Object> headers,
                           Map<String, Object> queryParams, Map<String, Object> pathParams,
                           Map<String, Object> body) {

        ExtentReportManager.logInfoDetails("Base URL: " + baseUrl);
        ExtentReportManager.logInfoDetails("Endpoint: " + path);
        ExtentReportManager.logInfoDetails("Headers: " + headers);
        ExtentReportManager.logInfoDetails("Query Params: " + queryParams);

        logHeaders(headers);
        logQueryParams(queryParams);
        logPathParams(pathParams);
        logBody(body);
    }

    private void logHeaders(Map<String, Object> headers) {
        if (headers != null && !headers.isEmpty()) {
            Map<String, Object> masked = maskingService.maskParams(headers);
            ExtentReportManager.logInfoDetails("Request Headers:");
            ExtentReportManager.logHeaders(masked.entrySet().stream()
                    .map(e -> new Header(e.getKey(), e.getValue().toString())).toList());
        }
    }

    private void logQueryParams(Map<String, Object> queryParams) {
        if (queryParams != null && !queryParams.isEmpty()) {
            Map<String, Object> masked = maskingService.maskParams(queryParams);
            ExtentReportManager.logInfoDetails("Request Query Params: " + masked);
        }
    }

    private void logPathParams(Map<String, Object> pathParams) {
        if (pathParams != null && !pathParams.isEmpty()) {
            Map<String, Object> masked = maskingService.maskParams(pathParams);
            ExtentReportManager.logInfoDetails("Request Path Params: " + masked);
        }
    }

    private void logBody(Map<String, Object> body) {
        if (body != null && !body.isEmpty()) {
            String json = maskingService.maskJsonBody(RequestResponseUtils.getJsonString(body));
            ExtentReportManager.logInfoDetails("Request Body:");
            ExtentReportManager.logJson(json);
        }
    }
}
