import com.cms.core.ExecutionContext;
import com.cms.core.RestUtil;
import com.cms.core.StepExecutor;
import com.cms.reporting.ExtentReportManager;
import com.cms.util.*;
import com.cms.validator.JsonPathAssertor;
import com.fasterxml.jackson.databind.JsonNode;
import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.*;

public class RestAssuredTestNGGenerator extends BaseApiTest {

    RestUtil executor =
            new RestUtil(
                    new RequestLogger(new MaskingService()),
                    new ResponseLogger(new MaskingService())
            );

    @DataProvider(name = "apiPaths")
    public Object[] apiPaths() {
        return testData.getTestedEndpoints(env).toArray();
    }

    @Test(dataProvider = "apiPaths")
    public void executeAllApis(String endpoint) {
        //NEW CONTEXT PER TEST CASE
        ExecutionContext testContext =
                new ExecutionContext(globalContext);
        ExtentReportManager.createTest(endpoint);
        ExtentReportManager.startPath(endpoint);
        JsonNode envNode = testData.getTestCases(endpoint, env);
        if (envNode.isMissingNode()) return;
        runCases(endpoint, envNode.path("positive"),"positive",testContext);
        runCases(endpoint, envNode.path("negative"),"Negative",testContext);
    }

    private void runCases(String path, JsonNode casesNode, String type, ExecutionContext testContext) {
        int tcIndex = 1;
        for (JsonNode tc : casesNode) {

            ExtentReportManager.startCase(
                    type.toUpperCase() + "_TC_" + tcIndex + (tc.path("description") == null ? "" : "("+ tc.path("description")+ ")")
            );
            Response response;
            if (tc.has("steps")) {
                StepExecutor stepExecutor =
                        new StepExecutor(executor, testContext);

                stepExecutor.executeSteps(
                        testData.getApiBaseUrl(env),
                        testData.jsonToList(tc.get("steps")),
                        testData.getGlobalHeaders()
                );
                ExtentReportManager.endStep();
            }
            if (tc.has("request")) {
                JsonNode req = tc.path("request");
                JsonNode res = tc.path("response");

                response = executor.execute(
                        testData.getApiBaseUrl(env),
                        testContext.resolveString(path),
                        testContext.resolveString(req.path("verb").asText()),
                        testContext.resolveMap(mergeHeaders(
                                        testData.getGlobalHeaders(),testData.jsonToMap(tc.path("headers")),testContext)),
                        testContext.resolveMap(testData.jsonToMap(tc.path("queryParams"))),
                        testContext.resolveMap(testData.jsonToMap(req.path("data")))
                );

                RequestResponseUtils.validate(
                        response,
                        res.path("statusCode").asInt(),
                        testContext.resolveValue(testData.jsonToObject(res.path("data"))),
                        path,
                        req.path("verb").asText()
                );

                // JSONPath Assertions
                if (res.has("assertions")) {
                    for (JsonNode a : res.path("assertions")) {
                        String jsonPath = a.path("jsonPath").asText();
                        String expected = testContext.resolveString(a.path("expected").asText());

                        JsonPathAssertor.assertEquals(response, jsonPath, expected);

                        ExtentReportManager.logInfoDetails(
                                "Assert " + jsonPath + " = " + expected
                        );
                    }
                }
            }
            tcIndex++;
        }
    }

    public Map<String, Object> mergeHeaders(
            Map<String, Object> globalHeaders,
            Map<String, Object> testHeaders,
            ExecutionContext context) {

        Map<String, Object> result = new HashMap<>();

        if (globalHeaders != null) {
            globalHeaders.forEach((k, v) ->
                    result.put(k, context.resolveString(v.toString())));
        }

        if (testHeaders != null) {
            testHeaders.forEach((k, v) -> {

                if (v == null) {
                    result.remove(k);
                    return;
                }

                String value = context.resolveString(v.toString());

                // Explicit blank override
                if (value.isBlank()) {
                    result.put(k, "");
                } else {
                    result.put(k, value);
                }
            });
        }

        return result;
    }
}