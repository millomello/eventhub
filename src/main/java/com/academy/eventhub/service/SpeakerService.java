package com.academy.eventhub.service;

import com.academy.eventhub.dto.SpeakerRequest;
import com.academy.eventhub.dto.SpeakerResponse;
import com.academy.eventhub.exception.ResourceNotFoundException;
import com.academy.eventhub.exception.ValidationException;
import com.academy.eventhub.mapper.SpeakerMapper;
import com.academy.eventhub.model.Speaker;
import com.academy.eventhub.repository.SpeakerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SpeakerService {

    private final SpeakerRepository speakerRepository;
    private final SpeakerMapper speakerMapper;

    @Transactional(readOnly = true)
    public List<SpeakerResponse> getAllSpeakers() {
        return speakerMapper.toResponseList(speakerRepository.findAll());
    }

    @Transactional(readOnly = true)
    public SpeakerResponse getSpeakerById(Long id) {
        return speakerMapper.toResponse(findSpeakerById(id));
    }

    @Transactional
    public SpeakerResponse createSpeaker(SpeakerRequest request) {
        Speaker speaker = speakerMapper.fromRequest(request);
        return speakerMapper.toResponse(speakerRepository.save(speaker));
    }

    @Transactional
    public SpeakerResponse updateSpeaker(Long id, SpeakerRequest request) {
        Speaker speaker = findSpeakerById(id);
        speakerMapper.updateSpeakerFromRequest(request, speaker);
        return speakerMapper.toResponse(speaker);
    }

    @Transactional
    public void deleteSpeaker(Long id) {
        Speaker speaker = findSpeakerById(id);

        if (!speaker.getEvents().isEmpty()) {
            throw new ValidationException("Cannot delete a speaker used by events");
        }

        speakerRepository.delete(speaker);
    }

    private Speaker findSpeakerById(Long id) {
        return speakerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Speaker not found"));
    }
}
