package com.example.warehouse.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ReadyAnnouncer {

    private static final Logger log = LoggerFactory.getLogger(ReadyAnnouncer.class);

    @EventListener
    public void onReady(ApplicationReadyEvent event) {
        if (event.getApplicationContext() instanceof WebServerApplicationContext web) {
            log.info("warehouse ready on port {}", web.getWebServer().getPort());
        }
    }
}
