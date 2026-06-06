package com.barber.ai.service;

import com.barber.ai.dto.ServiceDTO;
import com.barber.ai.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HaircutService {
    private final ServiceRepository serviceRepository;

    @Transactional(readOnly = true)
    public List<ServiceDTO> getAllActiveServices() {
        return serviceRepository.findByStatus(1).stream()
                .map(ServiceDTO::fromEntity)
                .toList();
    }
}
