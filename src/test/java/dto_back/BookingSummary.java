package dto_back;

import com.fasterxml.jackson.annotation.JsonProperty;

public class BookingSummary {
    @JsonProperty("bookingid")
    private int bookingid;

    public BookingSummary() {}

    public int getBookingid() { return bookingid; }
    public void setBookingid(int bookingid) { this.bookingid = bookingid; }
}