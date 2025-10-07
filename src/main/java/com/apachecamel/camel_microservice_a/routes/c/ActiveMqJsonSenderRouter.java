package com.apachecamel.camel_microservice_a.routes.c;

import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

//@Component
public class ActiveMqJsonSenderRouter extends RouteBuilder {
    @Override
    public void configure() throws Exception {
//        from("timer:active-mq-timer?timer=10000")
//                .transform().constant(simple("My message for active MQ"))
//                .log("${body}")
//                .to("activemq:my-activemq-queue?jmsMessageType=Text");

        from("file:files/input")
                .log("${body}")
                .routeId("Files-Input-Route")
                .choice()
                    .when(simple("${file:ext} == 'xml'"))
                        .log("XML FILE")
                    .when(simple("${body} contains 'USD'"))
                        .log("USD")
                    .otherwise()
                        .log("OTHERWISE")
                .end()
                .log("${messageHistory}")
                .to("file:files/output");
    }
}
