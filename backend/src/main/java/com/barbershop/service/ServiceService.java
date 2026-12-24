package com.barbershop.service;

import com.barbershop.Service;
import com.barbershop.dto.ServiceRequest;
import com.barbershop.repository.ServiceRepository;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Transactional
public class ServiceService {

    private final ServiceRepository serviceRepository;

    public ServiceService(ServiceRepository serviceRepository) {
        this.serviceRepository = serviceRepository;
    }

    public List<Service> getAllServices() {
        return serviceRepository.findAll();
    }

    public List<Service> getActiveServices() {
        return serviceRepository.findByActiveTrue();
    }

    public Service getServiceById(Long id) {
        return serviceRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Service not found"));
    }

    public Service createService(ServiceRequest request) {

        if (serviceRepository.existsByNameIgnoreCase(request.getName().trim())) {
            throw new IllegalArgumentException(
                    "A service with this name already exists");
        }

        Service service = new Service();
        service.setName(request.getName().trim());
        service.setDescription(request.getDescription());
        service.setPrice(request.getPrice());
        service.setDurationMinutes(request.getDurationMinutes());
        service.setActive(true);

        return serviceRepository.save(service);
    }

    public Service updateService(Long id, ServiceRequest request) {

        Service service = getServiceById(id);

        if (serviceRepository.existsByNameIgnoreCase(request.getName().trim())
                && !service.getName().equalsIgnoreCase(request.getName().trim())) {
            throw new IllegalArgumentException(
                    "A service with this name already exists");
        }

        service.setName(request.getName().trim());
        service.setDescription(request.getDescription());
        service.setPrice(request.getPrice());
        service.setDurationMinutes(request.getDurationMinutes());

        return serviceRepository.save(service);
    }

    public void deactivateService(Long id) {
        Service service = getServiceById(id);
        service.setActive(false);
        serviceRepository.save(service);
    }
}