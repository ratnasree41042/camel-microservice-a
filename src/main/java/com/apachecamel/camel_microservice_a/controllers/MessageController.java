package com.apachecamel.camel_microservice_a.controllers;

import org.apache.camel.ProducerTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class MessageController {

    @Autowired
    private ProducerTemplate producerTemplate;

    @GetMapping("/send")
    public String sendMessage(@RequestParam String message) {
        producerTemplate.sendBody("activemq:myInputQueue", message);
        return "Message sent to myInputQueue";
    }
}
