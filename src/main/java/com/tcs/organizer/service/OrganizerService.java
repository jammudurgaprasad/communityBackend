package com.tcs.organizer.service;

import com.tcs.organization.entity.Organization;
import com.tcs.organization.repository.OrganizationRepository;
import com.tcs.organizer.dto.OrganizerResponse;
import com.tcs.organizer.entity.Organizer;
import com.tcs.organizer.exception.OrganizerNotFoundException;
import com.tcs.organizer.repository.OrganizerRepository;
import com.tcs.user.entity.User;
import com.tcs.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrganizerService {

    private final OrganizerRepository organizerRepository;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;

    public OrganizerService(OrganizerRepository organizerRepository,
                            UserRepository userRepository,
                            OrganizationRepository organizationRepository) {
        this.organizerRepository = organizerRepository;
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
    }

    public OrganizerResponse getOrganizerById(Long id) {
        Organizer organizer = organizerRepository.findById(id)
                .orElseThrow(() -> new OrganizerNotFoundException("Organizer not found with id: " + id));
        return toResponse(organizer);
    }

    public List<OrganizerResponse> getAllOrganizers() {
        return organizerRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public OrganizerResponse toResponse(Organizer organizer) {
        OrganizerResponse resp = new OrganizerResponse();
        resp.setId(organizer.getId());
        resp.setOrganizerType(organizer.getOrganizerType());
        resp.setUserId(organizer.getUserId());
        resp.setOrgId(organizer.getOrgId());
        resp.setCreatedAt(organizer.getCreatedAt());

        if ("USER".equalsIgnoreCase(organizer.getOrganizerType()) && organizer.getUserId() != null) {
            userRepository.findById(organizer.getUserId()).ifPresent(u -> {
                resp.setName(u.getFirstName() + " " + u.getLastName());
                resp.setEmail(u.getEmailId());
            });
        } else if ("ORGANIZATION".equalsIgnoreCase(organizer.getOrganizerType()) && organizer.getOrgId() != null) {
            organizationRepository.findById(organizer.getOrgId()).ifPresent(o -> {
                resp.setName(o.getOrganizationName());
                resp.setEmail(o.getEmailId());
            });
        }
        return resp;
    }
}
