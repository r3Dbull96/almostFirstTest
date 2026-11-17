package ru.bulgakov.theCat.clients;

import io.qameta.allure.Step;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import ru.bulgakov.theCat.config.TheCatConfig;

import static io.restassured.RestAssured.given;
import static ru.bulgakov.theCat.config.TheCatApiConfig.getTheCatConfig;

public class TheCatApiClient {
    private static final TheCatConfig CFG = getTheCatConfig();

    private static final RequestSpecification spec = new RequestSpecBuilder()
            .setBaseUri(CFG.catBaseUrl())
            .addHeader("x-api-key", CFG.xApiKey())
            .build();

    @Step("Получить кошек выбранной породы")
    public Response getFilteredCats(String breed) {
        return given(spec)
                .when()
                .get("breeds/" + breed)
                .then()
                .extract().response();
    }

}
