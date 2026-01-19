package com.cms.model;

import java.util.List;
import java.util.Map;

public class TestCase {
    public String method;
    public Map<String, Object> headers;
    public Map<String, Object> queryParams;
    public Map<String, Object> body;
    public int expectedStatus;
    public Map<String, Object> expectedResponse;
    private List<Assertion> assertions;

    public List<Assertion> getAssertions() {
        return assertions;
    }

    public void setAssertions(List<Assertion> assertions) {
        this.assertions = assertions;
    }
}