package com.hospital.registration.config;

import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class BrowserOpenConfig {

    @Value("${app.open-browser:false}")
    private boolean openBrowser;

    @Value("${server.port:8080}")
    private int serverPort;

    @EventListener(ApplicationReadyEvent.class)
    public void openBrowser() {
        if (!openBrowser) {
            return;
        }
        String url = "http://localhost:" + serverPort;
        try {
            new ProcessBuilder("cmd", "/c", "start", "", url).start();
        } catch (IOException ex) {
            log.warn("Could not open browser automatically: {}", ex.getMessage());
        }
    }
}
