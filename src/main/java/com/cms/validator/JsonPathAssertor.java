package com.cms.validator;

import io.restassured.response.Response;
import org.testng.Assert;

public class JsonPathAssertor {

    public static void assertEquals(Response response, String jsonPath, Object expected) {
        Object actual = response.jsonPath().get(jsonPath);

        Assert.assertNotNull(actual, "JSONPath not found: " + jsonPath);
        Assert.assertEquals(actual.toString(), expected.toString(),
                "Mismatch at JSONPath: " + jsonPath);
    }
}
