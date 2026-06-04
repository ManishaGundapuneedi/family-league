package com.divami.familyleague.service.impl;

import com.divami.familyleague.common.exception.ResourceNotFoundException;
import com.divami.familyleague.dto.request.VenueRequest;
import com.divami.familyleague.dto.response.VenueResponse;
import com.divami.familyleague.entity.Venue;
import com.divami.familyleague.repository.VenueRepository;
import com.divami.familyleague.service.interfaces.VenueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class VenueServiceImpl implements VenueService {

    private final VenueRepository venueRepository;

    @Override
    @Transactional
    public VenueResponse create(VenueRequest request) {
        Venue venue = new Venue();
        venue.setName(request.getName());
        venue.setCity(request.getCity());
        venue.setCountry(request.getCountry().toUpperCase());
        venue.setCapacity(request.getCapacity());

        Venue saved = venueRepository.save(venue);
        log.info("Venue created: id={}, name={}", saved.getId(), saved.getName());
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public VenueResponse getById(Long id) {
        return venueRepository.findByIdAndIsDeletedFalse(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Venue", id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VenueResponse> getAll(String name, Pageable pageable) {
        if (name != null && !name.isBlank()) {
            return venueRepository.findByNameContainingIgnoreCaseAndIsDeletedFalse(name, pageable).map(this::toResponse);
        }
        return venueRepository.findAllByIsDeletedFalse(pageable).map(this::toResponse);
    }

    @Override
    @Transactional
    public VenueResponse update(Long id, VenueRequest request) {
        Venue venue = venueRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venue", id));
        venue.setName(request.getName());
        venue.setCity(request.getCity());
        venue.setCountry(request.getCountry().toUpperCase());
        venue.setCapacity(request.getCapacity());
        log.info("Venue updated: id={}", id);
        return toResponse(venueRepository.save(venue));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Venue venue = venueRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venue", id));
        venue.setIsDeleted(true);
        venueRepository.save(venue);
        log.info("Venue soft-deleted: id={}", id);
    }

    public VenueResponse toResponse(Venue venue) {
        return VenueResponse.builder()
                .id(venue.getId())
                .name(venue.getName())
                .city(venue.getCity())
                .country(venue.getCountry())
                .capacity(venue.getCapacity())
                .createdAt(venue.getCreatedAt())
                .build();
    }
}
