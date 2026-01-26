package edu.wgu.d387_sample_code;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;
import java.util.ResourceBundle;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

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
}