package ru.bulgakov.theCat.tests;

import io.restassured.response.Response;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.bulgakov.theCat.clients.TheCatApiClient;
import ru.bulgakov.theCat.dto.CatBreedDto;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

public class TheCatPositiveTest extends BaseApiTest {
    private final TheCatApiClient theCatApiClient = new TheCatApiClient();


    @ParameterizedTest(name = "{0}")
    @Tags({@Tag("parameterized"), @Tag("api"), @Tag("positive")})
    @MethodSource("getListOfCatBreeds")
    void getCatBreedByIdTest(String testName, String breedId, String breedName, String origin, String countryCode) {
        Response response = theCatApiClient.getFilteredCats(breedId);
        assertThat(response.getStatusCode())
                .as("Проверить статус-код ответа")
                .isEqualTo(200);


        CatBreedDto actualBreed = response.as(CatBreedDto.class);
        CatBreedDto expectedBreed =  CatBreedDto.builder()
                .id(breedId)
                .name(breedName)
                .origin(origin)
                .countryCode(countryCode)
                .build();

        assertAll(
                () -> assertThat(actualBreed.getId())
                        .as("Проверка id породы")
                        .isEqualTo(expectedBreed.getId()),
                () -> assertThat(actualBreed.getName())
                        .as("Проверка имени породы")
                        .isEqualTo(expectedBreed.getName()),
                () -> assertThat(actualBreed.getOrigin())
                        .as("Проверка происхождения")
                        .isEqualTo(expectedBreed.getOrigin()),
                () -> assertThat(actualBreed.getCountryCode())
                        .as("Проверка кода страны происхождения")
                        .isEqualTo(expectedBreed.getCountryCode())
        );
    }

    static Stream<Arguments> getListOfCatBreeds() {
        return Stream.of(
                Arguments.of("Получить информацию о абиссинской породе", "abys", "Abyssinian", "Egypt", "EG"),
                Arguments.of("Получить информацию о бенгальской породе", "beng", "Bengal", "United States", "US")
        );
    }
}
