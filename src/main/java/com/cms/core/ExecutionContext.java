package com.cms.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ExecutionContext {
    private final Map<String, Object> variables = new ConcurrentHashMap<>();
    private static final Pattern VAR_PATTERN = Pattern.compile("\\{\\{(.+?)}}");
    private final ExecutionContext parent;

    public ExecutionContext() {
        this.parent = null;
    }

    public ExecutionContext(ExecutionContext parent) {
        this.parent = parent;
    }

    public void put(String key, Object value) {
        if (value != null) {
            variables.put(key, value);
        }
    }

    public void putAll(Map<String, Object> map) {
        if (map != null) {
            variables.putAll(map);
        }
    }

    public String get(String key) {
        if (variables.containsKey(key)) {
            return variables.get(key).toString();
        }
        if (parent != null) {
            return parent.get(key);
        }
        return null;
    }

    public boolean contains(String key) {
        return variables.containsKey(key)
                || (parent != null && parent.contains(key));
    }
    /* =========================
       PLACEHOLDER RESOLUTION
       ========================= */

    public String resolveString(String text) {
        if (text == null) return null;

        Matcher matcher = VAR_PATTERN.matcher(text);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            String varName = matcher.group(1);
            String value = get(varName);
            if (value == null) {
                throw new IllegalStateException("No value found for placeholder: " + varName);
            }
            matcher.appendReplacement(sb, value);
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> resolveMap(Map<String, Object> map) {
        if (map == null) return null;

        Map<String, Object> resolved = new HashMap<>();
        map.forEach((k, v) -> resolved.put(k, resolveValue(v)));
        return resolved;
    }

    public List<Object> resolveList(List<Object> list) {
        if (list == null) return null;

        List<Object> resolved = new ArrayList<>();
        for (Object value : list) {
            resolved.add(resolveValue(value));
        }
        return resolved;
    }

    @SuppressWarnings("unchecked")
    public Object resolveValue(Object value) {

        if (value instanceof String) {
            return resolveString((String) value);
        }

        if (value instanceof Map) {
            return resolveMap((Map<String, Object>) value);
        }

        if (value instanceof List) {
            return resolveList((List<Object>) value);
        }

        return value; // primitives
    }
}
