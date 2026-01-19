package com.cms.util;

import com.cms.reporting.ExtentReportManager;
import io.restassured.response.Response;

public class ResponseLogger {

    private final MaskingService maskingService;

    public ResponseLogger(MaskingService maskingService) {
        this.maskingService = maskingService;
    }

    public void logResponse(Response response) {
        if (response == null) return;

        ExtentReportManager.logInfoDetails("Response Status: " + response.getStatusCode());
        ExtentReportManager.logInfoDetails("Response Headers:");
        ExtentReportManager.logHeaders(response.getHeaders().asList());

        String maskedBody = maskingService.maskJsonBody(response.getBody().asString());
        ExtentReportManager.logInfoDetails("Response Body:");
        ExtentReportManager.logJson(maskedBody);
    }
}
