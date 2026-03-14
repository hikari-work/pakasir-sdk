package com.yann.pakasir.webhook;

import java.lang.annotation.*;

/**
 * Marks a method as a Pakasir webhook listener.
 * The annotated method must accept a single parameter of type {@link com.yann.pakasir.model.WebhookPayload}.
 *
 * <pre>{@code
 * @Component
 * public class PaymentHandler {
 *
 *     @PakasirWebhookListener
 *     public void onPayment(WebhookPayload payload) {
 *         // handle payment
 *     }
 * }
 * }</pre>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface PakasirWebhookListener {
}
