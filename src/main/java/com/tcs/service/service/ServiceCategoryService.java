package com.tcs.service.service;

import com.tcs.service.entity.ServiceCategory;
import com.tcs.service.exception.ServiceCategoryNotFoundException;
import com.tcs.service.repository.ServiceCategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceCategoryService {

    private final ServiceCategoryRepository serviceCategoryRepository;

    public ServiceCategoryService(ServiceCategoryRepository serviceCategoryRepository) {
        this.serviceCategoryRepository = serviceCategoryRepository;
    }

    public List<ServiceCategory> getAllCategories() {
        return serviceCategoryRepository.findAll();
    }

    public ServiceCategory getById(Long id) {
        return serviceCategoryRepository.findById(id)
                .orElseThrow(() -> new ServiceCategoryNotFoundException("Service category not found with id: " + id));
    }

    public ServiceCategory create(ServiceCategory category) {
        return serviceCategoryRepository.save(category);
    }
}
