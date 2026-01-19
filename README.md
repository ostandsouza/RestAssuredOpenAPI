# OpenAPI Driven API Automation Framework

An extensible **API automation framework** built using **RestAssured + TestNG**, driven by **OpenAPI (Swagger)** specifications and **JSON-based test definitions**, with rich **Extent HTML reporting**.

This framework supports:
- Dynamic API execution from OpenAPI specs
- Multi-step API chaining
- Runtime variable extraction & substitution
- Schema validation using Swagger definitions
- Environment-specific test execution
- Detailed ExtentReports with hierarchical logging

---

## Key Features

### OpenAPI (Swagger) Driven
- Reads `swagger.json`
- Automatically validates response schema
- Resolves `$ref` schemas recursively
- Supports array, object, and primitive validation

### JSON-Based Test Definition
- No Java test writing required
- APIs, steps, headers, assertions defined in JSON
- Easy for QA & non-developers

### Step Chaining & Context Propagation
- Extract values from one API
- Reuse in subsequent steps
- Supports nested JSONPath & Groovy expressions

### Extent HTML Reporting
- Hierarchical structure:
  Suite
  └── Path
  └── Test Case
  ├── Step 1
  ├── Step 2
  └── Main API
- Request/response logging
- Schema validation results
- Assertion failures with stack traces

### Environment Support
- SIT / UAT / PROD
- Environment-specific base URLs
- Shared global headers

## Project Structure
├── src
│ ├── main
│ │ ├── java
│ │ │ ├── core
│ │ │ │ ├── RestUtil.java
│ │ │ │ ├── StepExecutor.java
│ │ │ │ └── ExecutionContext.java
│ │ │ ├── validator
│ │ │ │ └── SwaggerSchemaValidator.java
│ │ │ │ └── JsonPathAssertor.java
│ │ │ ├── reporting
│ │ │ │ └── ExtentReportManager.java
│ │ │ ├── parser
│ │ │ │ └── SwaggerParserUtil.java
│ │ │ │ └── TestDataParserUtil.java
│ │ │ └── utils
│ │ │ │ └──TestListener.java
│ │ │ │ └──ResponseLogger.java
│ │ │ │ └──RequestResponseUtils.java
│ │ │ │ └──RequestLogger.java
│ │ │ │ └──MaskingService.java
│ │ │ ├── auth
│ │ │ │ └── KeycloakAuthService.java
│ └── test
│ ├── java
│ │ └── RestAssuredTestNGGenerator.java
│ └── resources
│ ├── swagger.json
│ ├── testcases.json
│ └── environments.json
├── pom.xml
└── README.md

---

## 📄 Test Case Definition Format

### Example: `testcases.json`

```json
"/api/kpis/aggregates": {
  "sit": {
    "positive": [
      {
        "steps": [
          {
            "request": {
              "verb": "get",
              "path": "/admin/isLoggedIn"
            },
            "extract": {
              "scopeSelector.subOrganizations[0].id": "orgId"
            }
          }
        ],
        "request": {
          "verb": "post",
          "data": {
            "equipments": [
              {
                "id": "{{equipmentID}}"
              }
            ]
          }
        },
        "headers": {
          "x-org-id": "{{orgId}}"
        },
        "response": {
          "statusCode": 200,
          "data": {
            "equipments": [
              {
                "id": "{{equipmentID}}"
              }
            ]
          }
        }
      }
    ]
  }
}
