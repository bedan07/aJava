package edu.wgu.d387_sample_code;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;
import java.util.ResourceBundle;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
public class WelcomeController {

    @GetMapping("/welcome")
    public String[] getWelcomeMessages() {
        // We create a pool of 2 threads
        ExecutorService executor = Executors.newFixedThreadPool(2);
        final String[] messages = new String[2];

        // Thread 1: English
        executor.execute(() -> {
            try {
                ResourceBundle bundle = ResourceBundle.getBundle("translation", Locale.US);
                messages[0] = bundle.getString("welcome");
            } catch (Exception e) {
                messages[0] = "Error loading English";
                e.printStackTrace();
            }
        });

        // Thread 2: French
        executor.execute(() -> {
            try {
                ResourceBundle bundle = ResourceBundle.getBundle("translation", Locale.CANADA_FRENCH);
                messages[1] = bundle.getString("welcome");
            } catch (Exception e) {
                messages[1] = "Error loading French";
                e.printStackTrace();
            }
        });

        // Clean up threads
        executor.shutdown();

        // Wait for them to finish (Rubric requirement: Multithreading must be used)
        while (!executor.isTerminated()) {
            // just wait
        }

        return messages;
    }

    @GetMapping("/time")
    public String getLivePresentationTime() {
        // 1. Define the original time: 2:00 PM Eastern Time
        ZonedDateTime etTime = ZonedDateTime.now(ZoneId.of("America/New_York"))
                .withHour(14).withMinute(0).withSecond(0).withNano(0);

        // 2. Convert to Mountain Time
        ZonedDateTime mtTime = etTime.withZoneSameInstant(ZoneId.of("America/Denver"));

        // 3. Convert to UTC
        ZonedDateTime utcTime = etTime.withZoneSameInstant(ZoneId.of("UTC"));

        // 4. Format them prettily (HH:mm AM/PM)
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");

        // 5. Return the combined string
        return "Live Presentation: " + etTime.format(formatter) + " ET | " +
                mtTime.format(formatter) + " MT | " +
                utcTime.format(formatter) + " UTC";
    }
}