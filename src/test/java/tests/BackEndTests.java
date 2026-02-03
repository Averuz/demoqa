package tests;

import io.qameta.allure.*;
import io.qameta.allure.junit5.AllureJunit5;
import org.json.JSONObject;
import org.json.JSONArray;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

@Epic("BackEnd тесты")
@Feature("API тестирование")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(OrderAnnotation.class)
@ExtendWith(AllureJunit5.class)

public class BackEndTests {
    private String token;
    private int bookingId;

    @Attachment(value = "Response Body", type = "text/plain")
    public String saveResponseBody(String response) {
        return response;
    }

    private String sendRequest(String method, String endpoint, String body, String authToken) throws IOException {
        URL url = new URL("https://restful-booker.herokuapp.com" + endpoint);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod(method);
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Accept", "application/json");

        if (authToken != null && !authToken.isEmpty()) {
            connection.setRequestProperty("Cookie", "token=" + authToken);
        }

        if (body != null && !body.isEmpty() && !method.equals("GET")) {
            connection.setDoOutput(true);
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = body.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }
        }

        int responseCode = connection.getResponseCode();
        StringBuilder response = new StringBuilder();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(responseCode < 400 ? connection.getInputStream() : connection.getErrorStream(), StandardCharsets.UTF_8))) {
            String responseLine;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }
        }

        connection.disconnect();

        if (responseCode >= 200 && responseCode < 300) {
            return response.toString();
        } else {
            throw new IOException("HTTP " + responseCode + ": " + response.toString());
        }
    }

    @BeforeAll
    @Description("Настройка и получение токена")
    public void setUp() throws IOException {
        // Получение токена аутентификации
        String authBody = "{\"username\":\"admin\",\"password\":\"password123\"}";
        String response = sendRequest("POST", "/auth", authBody, null);

        JSONObject jsonResponse = new JSONObject(response);
        token = jsonResponse.getString("token");
        assertNotNull(token, "Токен не должен быть null");
    }

    @Test
    @Order(1)
    @Story("Создание бронирования")
    @Description("Тест метода CreateBooking")
    public void testCreateBooking() throws IOException {
        String bookingBody = "{"
                + "\"firstname\":\"Ivan\","
                + "\"lastname\":\"Ivanov\","
                + "\"totalprice\":123,"
                + "\"depositpaid\":true,"
                + "\"bookingdates\":{"
                + "\"checkin\":\"2026-01-01\","
                + "\"checkout\":\"2026-01-05\""
                + "},"
                + "\"additionalneeds\":\"Breakfast\""
                + "}";

        String response = sendRequest("POST", "/booking", bookingBody, null);
        saveResponseBody(response);
        JSONObject jsonResponse = new JSONObject(response);

        bookingId = jsonResponse.getInt("bookingid");
        JSONObject booking = jsonResponse.getJSONObject("booking");

        assertTrue(bookingId > 0, "Booking ID должен быть больше 0");
        assertEquals("Ivan", booking.getString("firstname"), "Имя должно быть Ivan");
        assertEquals("Ivanov", booking.getString("lastname"), "Фамилия должна быть Ivanov");
        assertEquals(123, booking.getInt("totalprice"), "Цена должна быть 123");
        assertTrue(booking.getBoolean("depositpaid"), "Депозит должен быть оплачен");
        assertEquals("2026-01-01", booking.getJSONObject("bookingdates").getString("checkin"), "Дата заезда не совпадает");
        assertEquals("2026-01-05", booking.getJSONObject("bookingdates").getString("checkout"), "Дата выезда не совпадает");
        assertEquals("Breakfast", booking.getString("additionalneeds"), "Дополнительные потребности не совпадают");
    }

    @Test
    @Order(2)
    @Story("Получение бронирований")
    @Description("Тест метода GetBookings")
    public void testGetBookings() throws IOException {
        // Проверяем, что bookingId был установлен
        assertTrue(bookingId > 0, "Booking ID должен быть установлен перед выполнением этого теста");

        // Тестирование получения всех бронирований
        String response = sendRequest("GET", "/booking", null, null);
        saveResponseBody(response);
        JSONArray bookings = new JSONArray(response);

        assertNotNull(bookings.getJSONObject(0).getInt("bookingid"), "Booking ID не должен быть null");

        // Тестирование получения конкретного бронирования (возможно, стоит выделить в отдельный тестовый метод)

        response = sendRequest("GET", "/booking/" + bookingId, null, null);
        saveResponseBody(response);
        JSONObject booking = new JSONObject(response);

        assertEquals("Ivan", booking.getString("firstname"), "Имя должно быть Ivan");
        assertEquals("Ivanov", booking.getString("lastname"), "Фамилия должна быть Ivanov");
    }

    @Test
    @Order(3)
    @Story("Обновление бронирования")
    @Description("Тест метода UpdateBooking")
    public void testUpdateBooking() throws IOException {
        // Проверяем, что bookingId был установлен
        assertTrue(bookingId > 0, "Booking ID должен быть установлен перед выполнением этого теста");

        String updateBody = "{"
                + "\"firstname\":\"Anton\","
                + "\"lastname\":\"Antonov\","
                + "\"totalprice\":321,"
                + "\"depositpaid\":false,"
                + "\"bookingdates\":{"
                + "\"checkin\":\"2025-02-01\","
                + "\"checkout\":\"2025-02-10\""
                + "},"
                + "\"additionalneeds\":\"Lunch\""
                + "}";

        String response = sendRequest("PUT", "/booking/" + bookingId, updateBody, token);
        saveResponseBody(response);
        JSONObject booking = new JSONObject(response);

        //проверяем ответ, возможно, стоит проверить через get

        assertEquals("Anton", booking.getString("firstname"), "Имя должно быть Anton");
        assertEquals("Antonov", booking.getString("lastname"), "Фамилия должна быть Antonov");
        assertEquals(321, booking.getInt("totalprice"), "Цена должна быть 321");
        assertFalse(booking.getBoolean("depositpaid"), "Депозит не должен быть оплачен");
        assertEquals("2025-02-01", booking.getJSONObject("bookingdates").getString("checkin"), "Дата заезда не совпадает");
        assertEquals("2025-02-10", booking.getJSONObject("bookingdates").getString("checkout"), "Дата выезда не совпадает");
        assertEquals("Lunch", booking.getString("additionalneeds"), "Дополнительные потребности не совпадают");
    }

    @Test
    @Order(4)
    @Story("Удаление бронирования")
    @Description("Тест метода DeleteBooking")
    public void testDeleteBooking() throws IOException {
        // Проверяем, что bookingId был установлен
    //    assertTrue(bookingId > 0, "Booking ID должен быть установлен перед выполнением этого теста");

        String response = sendRequest("DELETE", "/booking/" + bookingId, null, token);
        saveResponseBody(response);
        assertTrue(response.contains("Created"), "Должен вернуть 201 Created");

        // Проверяем, что бронирование действительно удалено (возможно, стоит проверять id + фио)
        IOException exception = assertThrows(IOException.class, () -> {
            sendRequest("GET", "/booking/" + bookingId, null, null);
        }, "Бронирование должно быть удалено, но оно найдено");

        assertTrue(exception.getMessage().contains("404"), "Должен вернуть 404 Not Found");
    }
}