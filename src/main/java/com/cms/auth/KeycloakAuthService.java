package com.cms.auth;

import com.cms.core.ExecutionContext;

public class KeycloakAuthService {

    public static void authenticate(String authUrl, ExecutionContext context) {

//        ExtentReportManager.logInfoDetails(
//                "Authenticating via Keycloak: " + authUrl
//        );

//        Response response =
//                RestAssured.given().log().all()
//                        .contentType(ContentType.URLENC)
//                        .formParam("grant_type", "client_credentials")
//                        .formParam("client_id", "process-dashboard")
//                        .formParam("client_secret", "")
//                        .post(authUrl+ "/realms/idap/protocol/openid-connect/token");
//
//        System.out.println(response.getBody().prettyPrint());

//        Response response =
//                RestAssured.given().baseUri(authUrl)
//                        .contentType(ContentType.JSON)
//                        .headers(new HashMap<>(){{
//                            put("appClientId","pvr1dnvs0gntbsr95dvkdco8l");
//                        }})
//                        .body(new HashMap<String, String>(){{
//                put("email", "oston.prithesh.dsouza-ext@continental.com");
//                put("password", "Abc@123456");
//            }})
//            .post("/user-login");

//        ExtentReportManager.logInfoDetails(
//                "Authenticating APi Status Code: " + response.statusCode()
//        );
//
//        if (response.statusCode() != 200) {
//            throw new RuntimeException(
//                    "Keycloak auth failed: " + response.asString()
//            );
//        }

//        String token = response.jsonPath().getString("access_token");
        String token = "Bearer eyJhbGciOiJSUzI1NiIsInR5cCIgOiAiSldUIiwia2lkIiA6ICJUaWdTUzlleFdjemdtR2dyU1dRc3VBSVNnY0d2LWZUb2xzYjFpQ1A0bXVzIn0.eyJleHAiOjE3Njg4ODMzNTksImlhdCI6MTc2ODg0MDE2MCwiYXV0aF90aW1lIjoxNzY4ODQwMTU5LCJqdGkiOiIyMjRjZjBhMS0yZjg4LTQ2MDktYmUzYi0xYmQ3NWI0NDg5YzEiLCJpc3MiOiJodHRwczovL3NpdC1pZGVudGl0eS5pbmZpbml0ZS11cHRpbWUuY29tL3JlYWxtcy9pZGFwIiwic3ViIjoiZjozZmIzOWIwNy1jMGNhLTQwMmEtYmE4Yi05MGU1YmI4OTNmMTM6MTI1NiIsInR5cCI6IkJlYXJlciIsImF6cCI6InByb2Nlc3MtZGFzaGJvYXJkIiwic2Vzc2lvbl9zdGF0ZSI6IjNmMmRjNGY1LWUyM2ItNGJiOS05OWM1LTI4ZDRhZDljMjE5MyIsImFsbG93ZWQtb3JpZ2lucyI6WyIqIl0sInNjb3BlIjoib3BlbmlkIGVtYWlsIHByb2ZpbGUiLCJzaWQiOiIzZjJkYzRmNS1lMjNiLTRiYjktOTljNS0yOGQ0YWQ5YzIxOTMiLCJlbWFpbF92ZXJpZmllZCI6ZmFsc2UsIm5hbWUiOiJDb3ZhY3Npc19EZXYgQWRtaW4iLCJpZGFwX3JvbGUiOiJST0xFX0FETUlOIiwicHJlZmVycmVkX3VzZXJuYW1lIjoiY292YWNzaXNfYWRtaW5AdGVjaHByZXNjaWVudC5jb20iLCJnaXZlbl9uYW1lIjoiQ292YWNzaXNfRGV2IiwibG9jYWxlIjoiZW4iLCJmYW1pbHlfbmFtZSI6IkFkbWluIiwiZW1haWwiOiJjb3ZhY3Npc19hZG1pbkB0ZWNocHJlc2NpZW50LmNvbSJ9.0bSOoqEYuwmV72_z6mDvD18IJxF0SCEZdieBp1Y0Q1CegCVoYS3w3RYIGgTUXbFJ7mFzrxwyZRfvwWXMpDBjEmqY-n2smCv83spUc66OhPUae66pRJZiuX_T1e_bo21uW1sCJcBQCNr63XFV-zoJt-A_JPW08AgNBVpis0613jB2ALaz3DmYWUNocy3msE0P9-ZszFgmwCuZlBZ2yCXDGrAG6pCTqRjSYpYA45h3gMmVHabArE4Vr24Sjie_B5DZHti161IH9_WBEwfjE-J9-bmtSVVnFYoAiFP0_kCMUV8N8lS3yxFtN2yhfvegj8scbpam4477HQCoUhO4U_zk6w";
//        context.put("token", response.jsonPath().getString("token_type")+" "+token);
        context.put("token", token);

//        ExtentReportManager.logInfoDetails(
//                "Keycloak token acquired successfully"
//        );
    }
}
