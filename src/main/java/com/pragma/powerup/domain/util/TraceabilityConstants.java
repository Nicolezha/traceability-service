package com.pragma.powerup.domain.util;

public class TraceabilityConstants {

    private TraceabilityConstants() {
        /* This utility class should not be instantiated */
    }

    public static final String TRACEABILITY_DATA_REQUIRED_MESSAGE =
            "Traceability data is required";

    public static final String ORDER_ID_REQUIRED_MESSAGE =
            "Order ID is required and must be greater than 0";

    public static final String CLIENT_ID_REQUIRED_MESSAGE =
            "Client ID is required and must be greater than 0";

    public static final String RESTAURANT_ID_REQUIRED_MESSAGE =
            "Restaurant ID is required and must be greater than 0";

    public static final String NEW_STATUS_REQUIRED_MESSAGE =
            "New status is required";

    public static final String TRACEABILITY_NOT_FOUND_MESSAGE =
            "No traceability records found for the order";

    public static final String ORDER_NOT_FROM_CLIENT_MESSAGE =
            "Only the client who placed the order can view its traceability";

    public static final String TRACEABILITY_PERSISTENCE_ERROR_MESSAGE =
            "Traceability could not be processed, please try again later";
}
