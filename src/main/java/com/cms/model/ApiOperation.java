package com.cms.model;

import io.swagger.v3.oas.models.Operation;

public class ApiOperation {
    private final String httpMethod;
    private final Operation operation;

    public ApiOperation(String httpMethod, Operation operation) {
        this.httpMethod = httpMethod;
        this.operation = operation;
    }

    public String getHttpMethod() {
        return httpMethod;
    }

    public Operation getOperation() {
        return operation;
    }
}
