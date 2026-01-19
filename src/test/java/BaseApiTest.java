import com.cms.auth.KeycloakAuthService;
import com.cms.parser.SwaggerParserUtil;
import com.cms.parser.TestDataParserUtil;
import com.cms.core.ExecutionContext;
import com.cms.reporting.ExtentReportManager;
import com.cms.util.RequestResponseUtils;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

public class BaseApiTest {
    protected static String env;
    protected static TestDataParserUtil testData =
            new TestDataParserUtil("src/test/resources/querry_testing.json");
    protected static SwaggerParserUtil swagger =
            new SwaggerParserUtil("src/test/resources/querry_swagger.json");
    protected static ExecutionContext globalContext;

    @BeforeSuite(alwaysRun = true)
    public void globalSetup() {
        globalContext = new ExecutionContext();
        env = System.getProperty("env", "sit");
        globalContext.put("env", env);
        globalContext.put("token", System.getProperty("token"));

        // Init Extent
        ExtentReportManager.initReport();
        RequestResponseUtils.init(swagger.openAPI);

        if(!testData.getAuthBaseUrl().isEmpty()) {
            KeycloakAuthService.authenticate(testData.getAuthBaseUrl(), globalContext);
        }
    }

    @AfterSuite(alwaysRun = true)
    public void globalTearDown() {
        ExtentReportManager.flush();
    }
}
