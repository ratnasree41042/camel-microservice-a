package com.apachecamel.camel_microservice_a.routes.a;

import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class MyDeadLetterRoute extends RouteBuilder  {
    @Override
    public void configure() {
        // Global error handler for the entire route
        errorHandler(deadLetterChannel("activemq:deadLetterQueue")
                .maximumRedeliveries(3) // Retry 3 times
                .redeliveryDelay(2000) // 2-second delay between retries
                .retryAttemptedLogLevel(org.apache.camel.LoggingLevel.WARN));

        // Main route that will consume messages
        from("activemq:myInputQueue")
                .routeId("myProcessingRoute")
                .log("Received message from myInputQueue: ${body}")
                // Simulate a processing failure
                .process(exchange -> {
                    String body = exchange.getIn().getBody(String.class);
                    if (body.contains("FAIL")) {
                        throw new Exception("Simulated processing error for message: " + body);
                    }
                })
                .wireTap("direct:auditTransaction")
                // If processing succeeds, send it to another queue
                .to("activemq:myOutputQueue")
                .log("Successfully processed message: ${body}");
        // Handle failed payments
        from("activemq:deadLetterQueue")
                .routeId("send-failure-handler")
                .log("send failed after several retries: ${body}")
                // Add additional information for manual review
                .process(exchange -> {
                    exchange.getIn().setHeader("failureTime", new Date());
                    exchange.getIn().setHeader("retryCount", 3);
                })
                .to("activemq:manual-review");
        // Audit logging route
        from("direct:auditTransaction")
                .routeId("audit-logger")
                .log("Audit logging transaction: ${body}")
                .process(exchange -> {
                    // Add audit metadata
                    exchange.getIn().setHeader("auditTimestamp", System.currentTimeMillis());
                    exchange.getIn().setHeader("auditUser", "system");
                })
                .to("jms:queue:audit-log");
    }
}
