package com.divami.familyleague.service.interfaces;

import com.divami.familyleague.dto.request.VenueRequest;
import com.divami.familyleague.dto.response.VenueResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface VenueService {
    VenueResponse create(VenueRequest request);
    VenueResponse getById(Long id);
    Page<VenueResponse> getAll(String name, Pageable pageable);
    VenueResponse update(Long id, VenueRequest request);
    void delete(Long id);
}
