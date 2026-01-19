package com.cms.model;

public class Assertion {

    private String jsonPath;
    private String equals;   // expected value

    public String getJsonPath() {
        return jsonPath;
    }

    public void setJsonPath(String jsonPath) {
        this.jsonPath = jsonPath;
    }

    public String getExpected() {
        return equals;
    }

    public void setEquals(String equals) {
        this.equals = equals;
    }
}
