package com.sahansha.SpringEcom.model.dto;

public record OrderItemRequest(
        int productId,
        int quantity
) {}
