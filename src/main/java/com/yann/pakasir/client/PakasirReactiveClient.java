package com.yann.pakasir.client;

import com.yann.pakasir.autoconfigure.PakasirProperties;
import com.yann.pakasir.exception.PakasirException;
import com.yann.pakasir.model.PaymentMethod;
import com.yann.pakasir.model.TransactionDetailResponse;
import com.yann.pakasir.model.TransactionRequest;
import com.yann.pakasir.model.TransactionResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

/**
 * Reactive Pakasir client using Project Reactor and Spring {@link WebClient}.
 *
 * <pre>{@code
 * @Service
 * public class OrderService {
 *
 *     private final PakasirReactiveClient pakasir;
 *
 *     public Mono<String> pay(String orderId, long amount) {
 *         return pakasir.createTransaction(PaymentMethod.QRIS, orderId, amount)
 *                 .map(TransactionResponse::getPaymentCode);
 *     }
 * }
 * }</pre>
 */
public class PakasirReactiveClient {

    private final WebClient webClient;
    private final PakasirProperties properties;

    public PakasirReactiveClient(WebClient webClient, PakasirProperties properties) {
        this.webClient = webClient;
        this.properties = properties;
    }

    /**
     * Creates a new payment transaction reactively.
     *
     * @param method  the payment method to use
     * @param orderId your unique order identifier
     * @param amount  the transaction amount
     * @return {@link Mono} emitting the transaction response
     */
    public Mono<TransactionResponse> createTransaction(PaymentMethod method, String orderId, long amount) {
        return webClient.post()
                .uri("/transactioncreate/{method}", method.getValue())
                .bodyValue(buildRequest(orderId, amount))
                .retrieve()
                .bodyToMono(TransactionResponse.class)
                .onErrorMap(WebClientResponseException.class, e ->
                        new PakasirException("Failed to create transaction: " + e.getMessage(),
                                e.getStatusCode().value(), e.getResponseBodyAsString()));
    }

    /**
     * Retrieves the current status of a transaction reactively.
     *
     * @param orderId your unique order identifier
     * @param amount  the transaction amount
     * @return {@link Mono} emitting the transaction detail
     */
    public Mono<TransactionDetailResponse> getTransactionDetail(String orderId, long amount) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/transactiondetail")
                        .queryParam("project", properties.getProject())
                        .queryParam("amount", amount)
                        .queryParam("order_id", orderId)
                        .queryParam("api_key", properties.getApiKey())
                        .build())
                .retrieve()
                .bodyToMono(TransactionDetailResponse.class)
                .onErrorMap(WebClientResponseException.class, e ->
                        new PakasirException("Failed to get transaction detail: " + e.getMessage(),
                                e.getStatusCode().value(), e.getResponseBodyAsString()));
    }

    /**
     * Cancels an existing transaction reactively.
     *
     * @param orderId your unique order identifier
     * @param amount  the transaction amount
     * @return {@link Mono} emitting the cancellation response
     */
    public Mono<TransactionResponse> cancelTransaction(String orderId, long amount) {
        return webClient.post()
                .uri("/transactioncancel")
                .bodyValue(buildRequest(orderId, amount))
                .retrieve()
                .bodyToMono(TransactionResponse.class)
                .onErrorMap(WebClientResponseException.class, e ->
                        new PakasirException("Failed to cancel transaction: " + e.getMessage(),
                                e.getStatusCode().value(), e.getResponseBodyAsString()));
    }

    /**
     * Simulates a payment (sandbox mode only).
     *
     * @param orderId your unique order identifier
     * @param amount  the transaction amount
     * @return {@link Mono} emitting the simulation response
     */
    public Mono<TransactionResponse> simulatePayment(String orderId, long amount) {
        if (!properties.isSandbox()) {
            return Mono.error(new PakasirException("Payment simulation is only available in sandbox mode. Set pakasir.sandbox=true"));
        }
        return webClient.post()
                .uri("/paymentsimulation")
                .bodyValue(buildRequest(orderId, amount))
                .retrieve()
                .bodyToMono(TransactionResponse.class)
                .onErrorMap(WebClientResponseException.class, e ->
                        new PakasirException("Failed to simulate payment: " + e.getMessage(),
                                e.getStatusCode().value(), e.getResponseBodyAsString()));
    }

    /**
     * Generates a direct payment URL to redirect customers to.
     *
     * @param orderId your unique order identifier
     * @param amount  the transaction amount
     * @return URL string customers can open to pay
     */
    public String getPaymentUrl(String orderId, long amount) {
        return UriComponentsBuilder
                .fromHttpUrl("https://app.pakasir.com/pay/{slug}/{amount}")
                .queryParam("order_id", orderId)
                .buildAndExpand(properties.getProject(), amount)
                .toUriString();
    }

    private TransactionRequest buildRequest(String orderId, long amount) {
        return TransactionRequest.builder()
                .project(properties.getProject())
                .orderId(orderId)
                .amount(amount)
                .apiKey(properties.getApiKey())
                .build();
    }
}
