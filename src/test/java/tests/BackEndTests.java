package tests;

import dto_back.*;
import io.qameta.allure.*;
import io.qameta.allure.junit5.AllureJunit5;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@Epic("BackEnd тесты")
@Feature("API тестирование")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@ExtendWith(AllureJunit5.class)
public class BackEndTests {

    private RequestSpecification spec;
    private String token;
    private int bookingId;

    @BeforeAll
    public void setUp() {
        spec = given()
                .baseUri("https://restful-booker.herokuapp.com")
                .header("Accept", "application/json")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
                .contentType(ContentType.JSON)
                .filter(new AllureRestAssured())
                .log().all();

        AuthRequest authRequest = new AuthRequest("admin", "password123");

        AuthResponse authResponse = given(spec)
                .body(authRequest)
                .when().post("/auth")
                .then()
                .statusCode(200)
                .extract().as(AuthResponse.class);

        token = authResponse.getToken();

        assertAll("Проверка токена",
                () -> assertNotNull(token, "Токен не должен быть null"),
                () -> assertFalse(token.isEmpty(), "Токен не должен быть пустым")
        );
    }

    @Test
    @Order(1)
    @Story("Создание бронирования")
    @Description("Тест метода CreateBooking")
    public void testCreateBooking() {
        BookingDates bookingDates = new BookingDates("2026-01-01", "2026-01-05");
        Booking booking = new Booking("Ivan", "Ivanov", 123, true, bookingDates, "Breakfast");

        BookingResponse bookingResponse = given(spec)
                .body(booking)
                .when().post("/booking")
                .then()
                .statusCode(200)
                .extract().as(BookingResponse.class);

        bookingId = bookingResponse.getBookingid();
        Booking createdBooking = bookingResponse.getBooking();

        assertAll("Проверка созданного бронирования",
                () -> assertTrue(bookingId > 0, "Booking ID должен быть больше 0"),
                () -> assertEquals("Ivan", createdBooking.getFirstname(), "Имя должно быть Ivan"),
                () -> assertEquals("Ivanov", createdBooking.getLastname(), "Фамилия должна быть Ivanov"),
                () -> assertEquals(123, createdBooking.getTotalprice(), "Цена должна быть 123"),
                () -> assertTrue(createdBooking.isDepositpaid(), "Депозит должен быть оплачен"),
                () -> assertEquals("2026-01-01", createdBooking.getBookingdates().getCheckin(), "Дата заезда не совпадает"),
                () -> assertEquals("2026-01-05", createdBooking.getBookingdates().getCheckout(), "Дата выезда не совпадает"),
                () -> assertEquals("Breakfast", createdBooking.getAdditionalneeds(), "Дополнительные пожелания не совпадают")
        );
    }

    @Test
    @Order(2)
    @Story("Получение бронирований")
    @Description("Тест метода GetBookings")
    public void testGetBookings() {
        BookingSummary[] bookings = given(spec)
                .when().get("/booking")
                .then()
                .statusCode(200)
                .extract().as(BookingSummary[].class);

        assertAll("Проверка списка бронирований",
                () -> assertTrue(bookings.length > 0, "Список бронирований не должен быть пустым"),
                () -> assertTrue(bookings[0].getBookingid() > 0, "Первый bookingid должен быть больше 0")
        );

        Booking booking = given(spec)
                .when().get("/booking/" + bookingId)
                .then()
                .statusCode(200)
                .extract().as(Booking.class);

        assertAll("Проверка полученного бронирования",
                () -> assertEquals("Ivan", booking.getFirstname(), "Имя должно быть Ivan"),
                () -> assertEquals("Ivanov", booking.getLastname(), "Фамилия должна быть Ivanov")
        );
    }

    @Test
    @Order(3)
    @Story("Обновление бронирования")
    @Description("Тест метода UpdateBooking")
    public void testUpdateBooking() {
        BookingDates updatedDates = new BookingDates("2025-02-01", "2025-02-10");
        Booking updatedBooking = new Booking("Anton", "Antonov", 321, false, updatedDates, "Lunch");

        Booking responseBooking = given(spec)
                .cookie("token", token)
                .body(updatedBooking)
                .when().put("/booking/" + bookingId)
                .then()
                .statusCode(200)
                .extract().as(Booking.class);

        assertAll("Проверка обновлённого бронирования",
                () -> assertEquals("Anton", responseBooking.getFirstname(), "Имя должно быть Anton"),
                () -> assertEquals("Antonov", responseBooking.getLastname(), "Фамилия должна быть Antonov"),
                () -> assertEquals(321, responseBooking.getTotalprice(), "Цена должна быть 321"),
                () -> assertFalse(responseBooking.isDepositpaid(), "Депозит не должен быть оплачен"),
                () -> assertEquals("2025-02-01", responseBooking.getBookingdates().getCheckin(), "Дата заезда не совпадает"),
                () -> assertEquals("2025-02-10", responseBooking.getBookingdates().getCheckout(), "Дата выезда не совпадает"),
                () -> assertEquals("Lunch", responseBooking.getAdditionalneeds(), "Дополнительные пожелания не совпадают")
        );
    }

    @Test
    @Order(4)
    @Story("Удаление бронирования")
    @Description("Тест метода DeleteBooking")
    public void testDeleteBooking() {
        given(spec)
                .auth().preemptive().basic("admin", "password123")
                .when().delete("/booking/" + bookingId)
                .then()
                .statusCode(201);

        given(spec)
                .when().get("/booking/" + bookingId)
                .then()
                .statusCode(404);
    }
}