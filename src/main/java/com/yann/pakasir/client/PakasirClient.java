package com.yann.pakasir.client;

import com.yann.pakasir.autoconfigure.PakasirProperties;
import com.yann.pakasir.exception.PakasirException;
import com.yann.pakasir.model.PaymentMethod;
import com.yann.pakasir.model.TransactionDetailResponse;
import com.yann.pakasir.model.TransactionRequest;
import com.yann.pakasir.model.TransactionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Blocking Pakasir client using Spring {@link RestClient}.
 * Compatible with Java virtual threads (enable with {@code spring.threads.virtual.enabled=true}).
 *
 * <pre>{@code
 * @Service
 * public class OrderService {
 *
 *     private final PakasirClient pakasir;
 *
 *     public void pay(String orderId, long amount) {
 *         TransactionResponse tx = pakasir.createTransaction(PaymentMethod.QRIS, orderId, amount);
 *         System.out.println("Pay with: " + tx.getPaymentCode());
 *     }
 * }
 * }</pre>
 */
public class PakasirClient {

    private static final Logger log = LoggerFactory.getLogger(PakasirClient.class);

    private final RestClient restClient;
    private final PakasirProperties properties;

    public PakasirClient(RestClient restClient, PakasirProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    /**
     * Creates a new payment transaction.
     *
     * @param method  the payment method to use
     * @param orderId your unique order identifier
     * @param amount  the transaction amount in IDR (or applicable currency)
     * @return transaction response with payment code/number
     */
    public TransactionResponse createTransaction(PaymentMethod method, String orderId, long amount) {
        TransactionRequest request = buildRequest(orderId, amount);
        try {
            return restClient.post()
                    .uri("/transactioncreate/{method}", method.getValue())
                    .body(request)
                    .retrieve()
                    .body(TransactionResponse.class);
        } catch (HttpClientErrorException e) {
            throw new PakasirException("Failed to create transaction: " + e.getMessage(),
                    e.getStatusCode().value(), e.getResponseBodyAsString());
        }
    }

    /**
     * Retrieves the current status of a transaction.
     *
     * @param orderId your unique order identifier
     * @param amount  the transaction amount
     * @return transaction detail response with payment status
     */
    public TransactionDetailResponse getTransactionDetail(String orderId, long amount) {
        String uri = UriComponentsBuilder.fromPath("/transactiondetail")
                .queryParam("project", properties.getProject())
                .queryParam("amount", amount)
                .queryParam("order_id", orderId)
                .queryParam("api_key", properties.getApiKey())
                .toUriString();
        try {
            return restClient.get()
                    .uri(uri)
                    .retrieve()
                    .body(TransactionDetailResponse.class);
        } catch (HttpClientErrorException e) {
            throw new PakasirException("Failed to get transaction detail: " + e.getMessage(),
                    e.getStatusCode().value(), e.getResponseBodyAsString());
        }
    }

    /**
     * Cancels an existing transaction.
     *
     * @param orderId your unique order identifier
     * @param amount  the transaction amount
     * @return transaction response confirming cancellation
     */
    public TransactionResponse cancelTransaction(String orderId, long amount) {
        TransactionRequest request = buildRequest(orderId, amount);
        try {
            return restClient.post()
                    .uri("/transactioncancel")
                    .body(request)
                    .retrieve()
                    .body(TransactionResponse.class);
        } catch (HttpClientErrorException e) {
            throw new PakasirException("Failed to cancel transaction: " + e.getMessage(),
                    e.getStatusCode().value(), e.getResponseBodyAsString());
        }
    }

    /**
     * Simulates a payment (sandbox mode only).
     *
     * @param orderId your unique order identifier
     * @param amount  the transaction amount
     * @return transaction response from simulation
     * @throws PakasirException if sandbox mode is not enabled
     */
    public TransactionResponse simulatePayment(String orderId, long amount) {
        if (!properties.isSandbox()) {
            throw new PakasirException("Payment simulation is only available in sandbox mode. Set pakasir.sandbox=true");
        }
        TransactionRequest request = buildRequest(orderId, amount);
        try {
            return restClient.post()
                    .uri("/paymentsimulation")
                    .body(request)
                    .retrieve()
                    .body(TransactionResponse.class);
        } catch (HttpClientErrorException e) {
            throw new PakasirException("Failed to simulate payment: " + e.getMessage(),
                    e.getStatusCode().value(), e.getResponseBodyAsString());
        }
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
