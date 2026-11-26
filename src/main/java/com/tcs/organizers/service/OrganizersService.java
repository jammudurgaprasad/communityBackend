package com.tcs.organizers.service;

import com.tcs.organizers.entity.OrganizersEntity;
import com.tcs.organizers.exception.OrganizersException;
import com.tcs.organizers.repository.OrganizersRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrganizersService {

    private final OrganizersRepository organizersRepository;

    public OrganizersService(OrganizersRepository organizersRepository) {
        this.organizersRepository = organizersRepository;
    }

    public OrganizersEntity getById(Long id) {
        return organizersRepository.findById(id)
                .orElseThrow(() -> new OrganizersException("Organizer record not found with id: " + id));
    }

    public List<OrganizersEntity> getAll() {
        return organizersRepository.findAll();
    }
}
