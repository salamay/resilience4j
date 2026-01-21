package com.example.resilience;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
public class PaymentService {

    @Autowired
    private Retry retry;
    @Autowired
    private CircuitBreaker circuitBreaker;

    @PostConstruct
    void registerLogs() {
        retry.getEventPublisher()
                .onRetry(e ->
                        System.out.println("Retry #" + e.getNumberOfRetryAttempts())
                );

        circuitBreaker.getEventPublisher()
                .onCallNotPermitted(e ->
                        System.out.println("Circuit breaker OPEN – request blocked")
                ).onFailureRateExceeded(e ->
                        System.out.println("Circuit breaker FAILURE RATE EXCEEDED – " +
                                "failure rate: " + e.getFailureRate() + "%"));
    }

    public void payForService(String userId, double amount,String txReference){
        Supplier<Void> supplier=()->{
            processPayment(userId, amount,txReference);
            return null;
        };
        var decoratedSupplier = Retry.decorateSupplier(retry, CircuitBreaker.decorateSupplier(circuitBreaker, supplier));
        decoratedSupplier.get();
    }
    private void processPayment(String userId, double amount,String txReference){
        // Simulate payment processing logic
        // This is where you'd integrate with an actual payment gateway
        System.out.println("Payment processing failed for user: " + userId + " Amount: " + amount + " TxRef: " + txReference);
        throw new RuntimeException("Simulated payment failure");

    }
}
