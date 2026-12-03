package com.pragma.powerup.infrastructure.out.feign.adapter;

import com.pragma.powerup.domain.exception.PlazaServiceUnavailableException;
import com.pragma.powerup.domain.exception.RestaurantNotFoundException;
import com.pragma.powerup.infrastructure.out.feign.IPlazaFeignClient;
import com.pragma.powerup.infrastructure.out.feign.dto.response.RestaurantOwnerResponseDto;
import feign.FeignException;
import feign.RetryableException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.pragma.powerup.domain.util.TraceabilityConstants.PLAZA_SERVICE_UNAVAILABLE_MESSAGE;
import static com.pragma.powerup.domain.util.TraceabilityConstants.RESTAURANT_NOT_FOUND_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlazaFeignAdapterTest {

    @Mock
    private IPlazaFeignClient plazaFeignClient;

    @InjectMocks
    private PlazaFeignAdapter plazaFeignAdapter;

    @Test
    void getRestaurantOwnerIdShouldReturnTheOwnerReturnedByPlaza() {
        when(plazaFeignClient.getRestaurantOwner(10L)).thenReturn(new RestaurantOwnerResponseDto(1L));

        assertEquals(1L, plazaFeignAdapter.getRestaurantOwnerId(10L));
    }

    @Test
    void getRestaurantOwnerIdShouldThrowRestaurantNotFoundWhenPlazaReturns404() {
        when(plazaFeignClient.getRestaurantOwner(10L)).thenThrow(mock(FeignException.NotFound.class));

        RestaurantNotFoundException ex = assertThrows(RestaurantNotFoundException.class,
                () -> plazaFeignAdapter.getRestaurantOwnerId(10L));

        assertEquals(RESTAURANT_NOT_FOUND_MESSAGE, ex.getMessage());
    }

    @Test
    void getRestaurantOwnerIdShouldThrowServiceUnavailableWhenPlazaFails() {
        when(plazaFeignClient.getRestaurantOwner(10L)).thenThrow(mock(FeignException.class));

        PlazaServiceUnavailableException ex = assertThrows(PlazaServiceUnavailableException.class,
                () -> plazaFeignAdapter.getRestaurantOwnerId(10L));

        assertEquals(PLAZA_SERVICE_UNAVAILABLE_MESSAGE, ex.getMessage());
    }

    @Test
    void getRestaurantOwnerIdShouldThrowServiceUnavailableWhenConnectionFails() {
        when(plazaFeignClient.getRestaurantOwner(10L)).thenThrow(mock(RetryableException.class));

        assertThrows(PlazaServiceUnavailableException.class,
                () -> plazaFeignAdapter.getRestaurantOwnerId(10L));
    }
}
