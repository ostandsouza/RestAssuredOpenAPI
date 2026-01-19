package com.cms.reporting;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.markuputils.CodeLanguage;
import com.aventstack.extentreports.markuputils.ExtentColor;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import io.restassured.http.Header;
import org.testng.ITestResult;

public class ExtentReportManager {


    private static ExtentReports extent;
//    private static final ThreadLocal<ExtentTest> test = new ThreadLocal<>();
    private static final ThreadLocal<ExtentTest> suiteNode = new ThreadLocal<>();
    private static final ThreadLocal<ExtentTest> pathNode = new ThreadLocal<>();
    private static final ThreadLocal<ExtentTest> caseNode = new ThreadLocal<>();
    private static final ThreadLocal<ExtentTest> stepNode = new ThreadLocal<>();

    private ExtentReportManager() {
    }

    /* =========================
       INITIALIZATION
       ========================= */

    public static void initReport() {

        if (extent != null) return;

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String reportPath = "target/extent-report/ApiAutomationReport_" + timestamp + ".html";

        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
        spark.config().setTheme(Theme.STANDARD);
        spark.config().setDocumentTitle("API Automation Report");
        spark.config().setReportName("OpenAPI Driven RestAssured Tests");
        spark.config().setTimeStampFormat("dd MMM yyyy HH:mm:ss");

        extent = new ExtentReports();
        extent.attachReporter(spark);

        extent.setSystemInfo("Framework", "OpenAPI + RestAssured");
        extent.setSystemInfo("Executed By", System.getProperty("user.name").toUpperCase());
        extent.setSystemInfo("OS", System.getProperty("os.name"));
        extent.setSystemInfo("Java Version", System.getProperty("java.version"));
    }

    /* =========================
       TEST MANAGEMENT
       ========================= */

    public static void createTest(String testName) {
        ExtentTest root = extent.createTest(testName);
        suiteNode.set(root);
        caseNode.set(root);
    }

    public static ExtentTest getTest() {
        if (stepNode.get() != null) {
            return stepNode.get();
        }
        if (caseNode.get() != null) {
            return caseNode.get();
        }
        return suiteNode.get();
    }

    public static void removeTest() {
        suiteNode.remove();
        pathNode.remove();
        caseNode.remove();
        stepNode.remove();
    }

    /* ---------- Node creation ---------- */

    public static void startSuite(String name) {
        removeTest();
        ExtentTest root = extent.createTest(name);
        suiteNode.set(root);
    }

    public static void startPath(String path) {
        pathNode.set(suiteNode.get().createNode("Path: " + path));
    }

    public static void startCase(String name) {
        caseNode.set(pathNode.get().createNode("Case: " + name));
        stepNode.remove();
    }

    public static void startStep(String method, String path) {
        stepNode.remove();
        stepNode.set(caseNode.get()
                .createNode(method.toUpperCase() + " " + path));
    }

    public static void endStep() {
        stepNode.remove();
    }

    /* ---------- Logging ---------- */

    public static void info(String message) {
        getTest().info(message);
    }

    public static void pass(String message) {
        getTest().pass(message);
    }

    public static void fail(String message) {
        getTest().fail(message);
    }

    public static void json(String json) {
        getTest().info(MarkupHelper.createCodeBlock(json, CodeLanguage.JSON));
    }
    /* =========================
       LOGGING METHODS
       ========================= */

    public static void logInfoDetails(String message) {
        getTest().info(message);
    }

    public static void logPass(String message) {
        getTest().pass(MarkupHelper.createLabel(message, ExtentColor.GREEN));
    }

    public static void logFail(String message) {
        getTest().fail(MarkupHelper.createLabel(message, ExtentColor.RED));
    }

    public static void logWarning(String message) {
        getTest().warning(MarkupHelper.createLabel(message, ExtentColor.ORANGE));
    }

    public static void logJson(String json) {
        getTest().info(MarkupHelper.createCodeBlock(json, CodeLanguage.JSON));
    }

    public static void logHeaders(List<Header> headers) {
        StringBuilder sb = new StringBuilder();
        headers.forEach(h ->
                sb.append(h.getName())
                        .append(": ")
                        .append(h.getValue())
                        .append("\n")
        );
        getTest().info(MarkupHelper.createCodeBlock(sb.toString()));
    }

    /* =========================
       RESULT HANDLING
       ========================= */

    public static void logTestResult(ITestResult result) {

        switch (result.getStatus()) {
            case ITestResult.SUCCESS:
                logPass("Test Passed");
                break;

            case ITestResult.FAILURE:
                logFail("Test Failed");
                getTest().fail(result.getThrowable());
                break;

            case ITestResult.SKIP:
                logWarning("Test Skipped");
                if (result.getThrowable() != null) {
                    getTest().skip(result.getThrowable());
                }
                break;

            default:
                break;
        }
    }

    /* =========================
       FLUSH
       ========================= */

    public static void flush() {
        if (extent != null) {
            extent.flush();
        }
    }
}
