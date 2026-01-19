package com.cms.model;

import java.util.Map;

public class Step {

    public String method;
    public String path;
    public Map<String, Object> headers;
    public Map<String, Object> queryParams;
    public Map<String, Object> body;
    public Map<String, String> extract;
}
