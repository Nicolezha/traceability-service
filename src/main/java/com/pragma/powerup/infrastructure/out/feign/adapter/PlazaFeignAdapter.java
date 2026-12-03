package com.pragma.powerup.infrastructure.out.feign.adapter;

import com.pragma.powerup.domain.exception.PlazaServiceUnavailableException;
import com.pragma.powerup.domain.exception.RestaurantNotFoundException;
import com.pragma.powerup.domain.spi.IRestaurantClientPort;
import com.pragma.powerup.infrastructure.out.feign.IPlazaFeignClient;
import feign.FeignException;
import lombok.RequiredArgsConstructor;

import static com.pragma.powerup.domain.util.TraceabilityConstants.PLAZA_SERVICE_UNAVAILABLE_MESSAGE;
import static com.pragma.powerup.domain.util.TraceabilityConstants.RESTAURANT_NOT_FOUND_MESSAGE;

@RequiredArgsConstructor
public class PlazaFeignAdapter implements IRestaurantClientPort {

    private final IPlazaFeignClient plazaFeignClient;

    @Override
    public Long getRestaurantOwnerId(Long restaurantId) {
        try {
            return plazaFeignClient.getRestaurantOwner(restaurantId).getOwnerId();
        } catch (FeignException.NotFound e) {
            throw new RestaurantNotFoundException(RESTAURANT_NOT_FOUND_MESSAGE);
        } catch (FeignException e) {
            throw new PlazaServiceUnavailableException(PLAZA_SERVICE_UNAVAILABLE_MESSAGE);
        }
    }
}
