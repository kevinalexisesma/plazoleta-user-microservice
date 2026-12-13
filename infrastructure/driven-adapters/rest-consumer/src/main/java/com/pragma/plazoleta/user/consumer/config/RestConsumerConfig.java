package com.pragma.plazoleta.user.consumer.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestConsumerConfig {

    private final String foodCourtUrl;

    public RestConsumerConfig(@Value("${adapter.foodcourt.url}") String foodCourtUrl) {
        this.foodCourtUrl = foodCourtUrl;
    }

    @Bean
    public RestClient foodCourtRestClient(RestClient.Builder builder) {
        return builder
                .baseUrl(foodCourtUrl)
                .requestInterceptor(new BearerTokenForwardingInterceptor())
                .build();
    }
}
