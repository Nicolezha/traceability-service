package com.pragma.powerup.infrastructure.out.feign;

import com.pragma.powerup.infrastructure.out.feign.dto.response.RestaurantOwnerResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "plaza-service", url = "${plaza-service.url}")
public interface IPlazaFeignClient {

    @GetMapping("/api/v1/restaurant/{restaurantId}/owner")
    RestaurantOwnerResponseDto getRestaurantOwner(@PathVariable("restaurantId") Long restaurantId);
}
