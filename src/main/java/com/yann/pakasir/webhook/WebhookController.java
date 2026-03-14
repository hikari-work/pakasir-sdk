package com.yann.pakasir.webhook;

import com.yann.pakasir.autoconfigure.PakasirProperties;
import com.yann.pakasir.model.WebhookPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WebhookController {

    private static final Logger log = LoggerFactory.getLogger(WebhookController.class);

    private final WebhookDispatcher dispatcher;
    private final PakasirProperties properties;

    public WebhookController(WebhookDispatcher dispatcher, PakasirProperties properties) {
        this.dispatcher = dispatcher;
        this.properties = properties;
    }

    @PostMapping("${pakasir.webhook-path:/pakasir/webhook}")
    public ResponseEntity<Void> handleWebhook(@RequestBody WebhookPayload payload) {
        log.debug("Received Pakasir webhook for order_id={}, amount={}", payload.getOrderId(), payload.getAmount());
        dispatcher.dispatch(payload);
        return ResponseEntity.ok().build();
    }
}
