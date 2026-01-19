package com.cms.core;

import com.cms.reporting.ExtentReportManager;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StepExecutor {

    private final RestUtil apiExecutor;
    private final ExecutionContext context;

    public StepExecutor(RestUtil executor, ExecutionContext context) {
        this.apiExecutor = executor;
        this.context = context;
    }

    public void executeSteps(String baseUrl, Iterable<Map<String, Object>> steps, Map<String, Object> globalHeaders) {

        int stepIndex = 1;

        for (Map<String, Object> step : steps) {

            ExtentReportManager.logInfoDetails("Executing Step " + stepIndex);

            Map<String, Object> request = (Map<String, Object>) step.get("request");

            String verb = context.resolveString(
                    request.get("verb").toString()
            );

            String path = context.resolveString(
                    request.getOrDefault("path", "").toString()
            );

            ExtentReportManager.startStep(
                    "STEP " + stepIndex,
                    verb.toUpperCase() + " " + path
            );

            Map<String, Object> stepHeaders =
                    context.resolveMap((Map<String, Object>) step.get("headers"));

            Map<String, Object> finalHeader = new HashMap<>();

            if (globalHeaders != null) {
                globalHeaders.forEach((k, v) ->
                        finalHeader.put(k, context.resolveString(v.toString())));
            }

            if (stepHeaders != null) {
                stepHeaders.forEach((k, v) -> {

                            if (v == null) {
                                finalHeader.remove(k);
                                return;
                            }
                    String value = context.resolveString(v.toString());

                    // Explicit blank override
                    if (value.isBlank()) {
                        finalHeader.put(k, "");
                    } else {
                        finalHeader.put(k, value);
                    }
                });
            }

            Map<String, Object> queryParams =
                    context.resolveMap((Map<String, Object>) step.get("queryParams"));

            Map<String, Object> body =
                    context.resolveMap((Map<String, Object>) request.get("data"));

            if (path.startsWith("http://") || path.startsWith("https://")) {
                baseUrl = path;
                path = "";
            }

            Response response = apiExecutor.execute(
                    baseUrl,
                    path,
                    verb,
                    finalHeader,
                    queryParams,
                    body
            );
//
//            System.out.println("Response step: ===="+globalHeaders);
//            System.out.println("Response step: ===="+stepHeaders);
//            System.out.println("Output Step: ===="+response.getStatusCode());
//            System.out.println("Output Step: ===="+response.getBody().asPrettyString());

            extractVariables(step, response);

            stepIndex++;
        }
    }

    private void extractVariables(Map<String, Object> step, Response response) {

        Map<String, String> extract = (Map<String, String>) step.get("extract");
        if (extract == null || extract.isEmpty()) return;

        extract.forEach((jsonPath, variableName) -> {
            String resolvedPath =
                    context.resolveString(jsonPath);
            System.out.println("resolvedPath: ="+resolvedPath);
            System.out.println(response.getBody().prettyPrint());
            Object value = response.jsonPath().get(resolvedPath);
            System.out.println(value);

            // Normalize list values
            if (value instanceof List<?> list) {
                if (list.isEmpty()) {
                    throw new IllegalStateException(
                            "Empty list extracted for variable: " + variableName
                    );
                }
                if (list.size() == 1) {
                    value = list.get(0);
                }
            }

            context.put(variableName, value);

            ExtentReportManager.logInfoDetails(
                    "Extracted: " + variableName + " = " + value
            );
        });
    }
}
