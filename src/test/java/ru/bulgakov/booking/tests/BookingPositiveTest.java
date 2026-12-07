package ru.bulgakov.booking.tests;

import io.restassured.common.mapper.TypeRef;
import io.restassured.response.Response;
import net.datafaker.Faker;
import org.junit.jupiter.api.*;
import ru.bulgakov.booking.config.BookingConfig;
import ru.bulgakov.booking.dto.*;
import ru.bulgakov.booking.steps.BookingSteps;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static ru.bulgakov.booking.config.BookingApiConfig.getBookingConfig;
import static ru.bulgakov.booking.steps.BookingSteps.randomBooking;

public class BookingPositiveTest extends BaseApiTest {
    private static final Faker faker = new Faker();
    private static final BookingConfig CFG = getBookingConfig();

    private final BookingApiClient bookingApiClient = new BookingApiClient();
    private final BookingSteps bookingSteps = new BookingSteps();
    private final List<Integer> createdBookingIds = new ArrayList<>();


    @Test
    @Tags({@Tag("api"), @Tag("positive")})
    @DisplayName("Авторизация пользователя")
    void authTest() {
        Response response = bookingApiClient.auth(CFG.username(), CFG.password());

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.as(AuthResponse.class).getToken()).isNotNull();
    }

    @Test
    @Tags({@Tag("api"), @Tag("positive")})
    @DisplayName("Создание бронирования")
    void createBookingTest() {
        BookingDTO booking = randomBooking();
        Response response = bookingApiClient.createBooking(booking);
        assertThat(response.getStatusCode()).isEqualTo(200);

        CreateBookingResponse createBookingResponse = response.as(CreateBookingResponse.class);
        assertThat(createBookingResponse).isNotNull();
        createdBookingIds.add(createBookingResponse.getBookingid());

        BookingSteps.bookingShouldBeEqual(booking, createBookingResponse.getBooking());
    }

    @Test
    @Tags({@Tag("api"), @Tag("positive")})
    @DisplayName("Получение бронирования по id")
    void getBookingTest() {
        CreateBookingResponse createResponse = bookingSteps.createBooking();

        createdBookingIds.add(createResponse.getBookingid());

        Response getResponse = bookingApiClient.getBooking(createdBookingIds.get(0));
        assertThat(getResponse.getStatusCode()).isEqualTo(200);

        BookingSteps.bookingShouldBeEqual(createResponse.getBooking(), getResponse.as(BookingDTO.class));
    }

    @Test
    @DisplayName("Получение списка бронирований по фамилии")
    void getBookingsByLastName() {
        int bookingsQuantity = 5;
        String lastname = faker.name().lastName();

        bookingSteps.generateBookings(bookingsQuantity, lastname, createdBookingIds);

        Response resp = bookingApiClient.getBookingsWithFilters(Map.of("lastname", lastname));
        assertThat(resp.getStatusCode()).isEqualTo(200);

        List<BookingId> bookings = resp.as(new TypeRef<List<BookingId>>() {});
        BookingSteps.bookingListShouldBeValid(bookings, createdBookingIds, bookingsQuantity);
    }

    @Test
    @Tags({@Tag("api"), @Tag("positive")})
    @DisplayName("Полное обновление бронирования")
    void updateBookingTest() {
        CreateBookingResponse bookingResponse = bookingSteps.createBooking();
        createdBookingIds.add(bookingResponse.getBookingid());

        BookingDTO newBooking = randomBooking().toBuilder()
                .depositpaid(!bookingResponse.getBooking().getDepositpaid())
                .build();

        Response updateResponse = bookingApiClient.updateBooking(newBooking, createdBookingIds.get(0));
        assertThat(updateResponse.getStatusCode()).isEqualTo(200);

        BookingDTO updatedBookingDTO = updateResponse.as(BookingDTO.class);

        BookingSteps.bookingShouldBeEqual(newBooking, updatedBookingDTO);

        Response bookingDTOFromGetResponse = bookingApiClient.getBooking(createdBookingIds.get(0));
        assertThat(bookingDTOFromGetResponse.getStatusCode()).isEqualTo(200);

        BookingSteps.bookingShouldBeEqual(newBooking, bookingDTOFromGetResponse.as(BookingDTO.class));
    }

    @Test
    @Tags({@Tag("api"), @Tag("positive")})
    @DisplayName("Частичное обновление бронирования")
    void partialUpdateBookingTest() {
        createdBookingIds.add(bookingSteps.createBooking().getBookingid());

        BookingDTO newBooking = new BookingDTO(
                faker.football().players(),
                faker.number().numberBetween(10001, 12000),
                "2026-02-01");

        Response updateResponse = bookingApiClient.partialUpdateBooking(newBooking, createdBookingIds.get(0));
        assertThat(updateResponse.getStatusCode()).isEqualTo(200);

        BookingDTO updatedBookingDTO = updateResponse.as(BookingDTO.class);

        assertAll(
                () -> assertThat(newBooking.getFirstname())
                        .isEqualTo(updatedBookingDTO.getFirstname()),
                () -> assertThat(newBooking.getTotalprice())
                        .isEqualTo(updatedBookingDTO.getTotalprice()),
                () -> assertThat(newBooking.getBookingdates().getCheckin())
                        .isEqualTo(updatedBookingDTO.getBookingdates().getCheckin())
        );
    }

    @Test
    @Tags({@Tag("api"), @Tag("positive")})
    @DisplayName("Удаление бронирования")
    void deleteBookingTest() {
        Integer bookingId = bookingSteps.createBooking().getBookingid();


        Response deleteResp = bookingApiClient.deleteBooking(bookingId);
        assertThat(deleteResp.getStatusCode()).isEqualTo(201);

        Response getResp = bookingApiClient.getBooking(bookingId);
        assertThat(getResp.getStatusCode()).isEqualTo(404);
    }


    @Test
    @Tags({@Tag("api"), @Tag("positive")})
    @DisplayName("Обновление имени в бронировании")
    void updateFirstnameFromBookingTest() {
        CreateBookingResponse bookingResponse = bookingSteps.createBooking();

        createdBookingIds.add(bookingResponse.getBookingid());

        BookingDTO newBookingName = BookingDTO.builder()
                .firstname(faker.gameOfThrones().dragon())
                .build();

        Response updateResponse = bookingApiClient.partialUpdateBooking(newBookingName, createdBookingIds.get(0));
        assertThat(updateResponse.getStatusCode()).isEqualTo(200);

        BookingDTO expectedBooking = BookingDTO.builder()
                .firstname(newBookingName.getFirstname())
                .additionalneeds(bookingResponse.getBooking().getAdditionalneeds())
                .depositpaid(bookingResponse.getBooking().getDepositpaid())
                .bookingdates(bookingResponse.getBooking().getBookingdates())
                .lastname(bookingResponse.getBooking().getLastname())
                .totalprice(bookingResponse.getBooking().getTotalprice())
                .build();

        Response actualResponse = bookingApiClient.getBooking(createdBookingIds.get(0));
        assertThat(actualResponse.getStatusCode()).isEqualTo(200);

        BookingDTO actualBooking = actualResponse.as(BookingDTO.class);

        BookingSteps.bookingShouldBeEqual(expectedBooking, actualBooking);
    }

    @AfterEach
    void cleanup() {
        assertAll(
                "Удаление тестовых бронирований",
                createdBookingIds.stream()
                        .map(id -> () ->
                                assertThat(bookingApiClient.deleteBooking(id).statusCode())
                                        .as("Удаление бронирования id=%s", id)
                                        .isEqualTo(201))
        );
    }
}
