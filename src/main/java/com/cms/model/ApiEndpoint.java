package com.cms.model;

import java.util.Map;

public class ApiEndpoint {
    private final String path;
    private final Map<String, ApiOperation> operations;

    public ApiEndpoint(String path, Map<String, ApiOperation> operations) {
        this.path = path;
        this.operations = operations;
    }

    public String getPath() {
        return path;
    }

    public Map<String, ApiOperation> getOperations() {
        return operations;
    }
}