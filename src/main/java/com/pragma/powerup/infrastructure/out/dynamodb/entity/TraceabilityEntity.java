package com.pragma.powerup.infrastructure.out.dynamodb.entity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;

@DynamoDbBean
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TraceabilityEntity {

    private Long orderId;
    private String date;
    private Long clientId;
    private Long restaurantId;
    private Long employeeId;
    private String previousStatus;
    private String newStatus;

    @DynamoDbPartitionKey
    public Long getOrderId() {
        return orderId;
    }

    @DynamoDbSortKey
    @DynamoDbSecondarySortKey(indexNames = "restaurantId-index")
    public String getDate() {
        return date;
    }

    @DynamoDbSecondaryPartitionKey(indexNames = "restaurantId-index")
    public Long getRestaurantId() {
        return restaurantId;
    }

    public Long getClientId() {
        return clientId;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public String getPreviousStatus() {
        return previousStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }
}
