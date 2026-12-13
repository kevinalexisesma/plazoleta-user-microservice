package com.pragma.plazoleta.user.consumer.restaurant;

import com.pragma.plazoleta.user.model.exception.ErrorMessage;
import com.pragma.plazoleta.user.model.exception.ExternalServiceException;
import com.pragma.plazoleta.user.model.restaurant.Restaurant;
import com.pragma.plazoleta.user.model.restaurant.gateways.RestaurantGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

@Component
public class RestaurantRestConsumer implements RestaurantGateway {

    private static final String ID_PATH = "/{id}";

    private final RestClient foodCourtRestClient;
    private final String restaurantsPath;

    public RestaurantRestConsumer(RestClient foodCourtRestClient,
                                  @Value("${adapter.foodcourt.restaurants-path}") String restaurantsPath) {
        this.foodCourtRestClient = foodCourtRestClient;
        this.restaurantsPath = restaurantsPath;
    }

    @Override
    public Optional<Restaurant> findById(Long id) {
        try {
            RestaurantResponse restaurantResponse = foodCourtRestClient.get()
                    .uri(restaurantsPath + ID_PATH, id)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(RestaurantResponse.class);
            return Optional.ofNullable(restaurantResponse)
                    .map(response -> new Restaurant(response.id(), response.ownerId()));
        } catch (HttpClientErrorException.NotFound exception) {
            return Optional.empty();
        } catch (RestClientException exception) {
            throw new ExternalServiceException(ErrorMessage.FOOD_COURT_SERVICE_UNAVAILABLE.format(), exception);
        }
    }
}
