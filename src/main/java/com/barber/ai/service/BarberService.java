package com.barber.ai.service;

import com.barber.ai.dto.BarberDTO;
import com.barber.ai.repository.BarberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BarberService {
    private final BarberRepository barberRepository;

    @Transactional(readOnly = true)
    public List<BarberDTO> getAllActiveBarbers() {
        return barberRepository.findByStatus(1).stream()
                .map(BarberDTO::fromEntity)
                .toList();
    }
}
