package com.apachecamel.camel_microservice_a.routes.a;

import com.apachecamel.camel_microservice_a.beans.a.GetCurrentTimeBean;
import com.apachecamel.camel_microservice_a.beans.a.SimpleLoggingComponent;
import lombok.RequiredArgsConstructor;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;
import com.apachecamel.camel_microservice_a.processor.SimpleLoggingProcessor;
import java.time.LocalDateTime;

@RequiredArgsConstructor
//@Component
public class MyFirstTimerRouter extends RouteBuilder {

    private final GetCurrentTimeBean getCurrentTimeBean;
    private final SimpleLoggingComponent simpleLoggingComponent;

    @Override
    public void configure() throws Exception {
        // listen to queue (timer)
        // transform
        // save to db (logger)
        from("timer:first-timer") // queue
                .log("${body}") //processing
                .transform().constant(simple("Time now is: " + LocalDateTime.now()))
                .log("${body}") //processing
                .bean(getCurrentTimeBean, "getCurrentTime") //tranforming
                .log("${body}") //processing
                .bean(simpleLoggingComponent, "process")
                .log("${body}") //processing
                .process(new SimpleLoggingProcessor())
                .to("log:first-timer"); //database
    }
}
