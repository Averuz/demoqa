package dto_back;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

public class BookingDates {
    @JsonProperty("checkin")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String checkin;

    @JsonProperty("checkout")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String checkout;

    // Конструкторы, геттеры, сеттеры
    public BookingDates() {}

    public BookingDates(String checkin, String checkout) {
        this.checkin = checkin;
        this.checkout = checkout;
    }

    public String getCheckin() { return checkin; }
    public void setCheckin(String checkin) { this.checkin = checkin; }

    public String getCheckout() { return checkout; }
    public void setCheckout(String checkout) { this.checkout = checkout; }
}