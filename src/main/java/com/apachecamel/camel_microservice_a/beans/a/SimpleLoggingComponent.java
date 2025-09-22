package com.apachecamel.camel_microservice_a.beans.a;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SimpleLoggingComponent {

    public void process(String message) {
        log.info("SimpleLoggingComponent: {}", message);
    }
}
