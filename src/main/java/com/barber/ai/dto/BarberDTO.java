package com.barber.ai.dto;

import com.barber.ai.entity.Barber;

public record BarberDTO(
        Long id,
        String name,
        String level
) {
    public static BarberDTO fromEntity(Barber entity) {
        if (entity == null) return null;
        return new BarberDTO(
                entity.getId(),
                entity.getName(),
                entity.getLevel()
        );
    }
}
