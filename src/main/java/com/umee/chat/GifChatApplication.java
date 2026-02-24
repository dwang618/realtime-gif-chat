package com.umee.chat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Default base package: com.umee.chat
/* Subpackages: config, controller, domain, infrastructure (http, storage), service 
    Spring scans subpackages to detect controllers, services, repositories, etc.
*/ 
@SpringBootApplication
public class GifChatApplication {

    public static void main(String[] args) {
        SpringApplication.run(GifChatApplication.class, args);
    }
}
