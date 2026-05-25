package com.academy.eventhub.service;

import com.academy.eventhub.dto.VenueRequest;
import com.academy.eventhub.dto.VenueResponse;
import com.academy.eventhub.exception.ResourceNotFoundException;
import com.academy.eventhub.mapper.VenueMapper;
import com.academy.eventhub.model.Venue;
import com.academy.eventhub.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VenueService {

    private final VenueRepository venueRepository;
    private final VenueMapper venueMapper;

    @Transactional(readOnly = true)
    public List<VenueResponse> getAllVenues() {
        return venueMapper.toResponseList(venueRepository.findAll());
    }

    @Transactional(readOnly = true)
    public VenueResponse getVenueById(Long id) {
        return venueMapper.toResponse(findVenueById(id));
    }

    @Transactional
    public VenueResponse createVenue(VenueRequest request) {
        Venue venue = venueMapper.fromRequest(request);
        return venueMapper.toResponse(venueRepository.save(venue));
    }

    @Transactional
    public VenueResponse updateVenue(Long id, VenueRequest request) {
        Venue venue = findVenueById(id);
        venueMapper.updateVenueFromRequest(request, venue);
        return venueMapper.toResponse(venue);
    }

    @Transactional
    public void deleteVenue(Long id) {
        Venue venue = findVenueById(id);
        venueRepository.delete(venue);
    }

    private Venue findVenueById(Long id) {
        return venueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venue not found"));
    }
}
