package com.spms.config;

import com.spms.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// Feature 7: "Automatically release reserved slots after expiration."
@Component
public class BookingExpiryScheduler {

    @Autowired
    private BookingService bookingService;

    @Scheduled(fixedRate = 60_000) // every minute
    public void releaseExpiredBookings() {
        bookingService.autoCancelExpiredBookings();
    }
}
