package com.barber.ai.dto;

import com.barber.ai.entity.Service;

public record ServiceDTO(
        Long id,
        String name,
        Double price,
        Integer duration
) {
    public static ServiceDTO fromEntity(Service entity) {
        if (entity == null) return null;
        return new ServiceDTO(
                entity.getId(),
                entity.getName(),
                entity.getPrice(),
                entity.getDuration()
        );
    }
}
