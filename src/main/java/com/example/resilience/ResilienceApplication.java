package com.example.resilience;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@SpringBootApplication
@EnableScheduling
public class ResilienceApplication {

	@Autowired
	 private PaymentService paymentService;


	public static void main(String[] args) {
		SpringApplication.run(ResilienceApplication.class, args);
	}

	@Scheduled(fixedDelay = 1000 * 60 * 60)
	public void start(){
		try {
			paymentService.payForService("user123", 100.0, "TXN");
		} catch (Exception e) {
			System.out.println(": " + e.getMessage());
		}
	}

}
