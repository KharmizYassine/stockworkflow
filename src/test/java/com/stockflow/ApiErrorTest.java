package com.stockflow;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.stockflow.exception.GlobalExceptionHandler.ApiError;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ApiErrorTest {

    @Test
    void errorsAreCopiedOnConstructionAndAccess() {
        Map<String, String> errors = new LinkedHashMap<>();
        errors.put("name", "must not be blank");
        ApiError apiError = new ApiError(LocalDateTime.now(), 400, "Invalid data", errors);

        errors.put("name", "changed");
        apiError.errors().put("name", "changed again");

        assertEquals(Map.of("name", "must not be blank"), apiError.errors());
    }
}
