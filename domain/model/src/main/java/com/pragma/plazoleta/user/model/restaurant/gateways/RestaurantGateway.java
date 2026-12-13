package com.pragma.plazoleta.user.model.restaurant.gateways;

import com.pragma.plazoleta.user.model.restaurant.Restaurant;

import java.util.Optional;

public interface RestaurantGateway {

    Optional<Restaurant> findById(Long id);
}
