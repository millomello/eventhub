package com.academy.eventhub.controller;

import com.academy.eventhub.dto.SpeakerRequest;
import com.academy.eventhub.dto.SpeakerResponse;
import com.academy.eventhub.service.SpeakerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/speakers")
@RequiredArgsConstructor
public class SpeakerController {

    private final SpeakerService speakerService;

    @GetMapping
    public List<SpeakerResponse> getAllSpeakers() {
        return speakerService.getAllSpeakers();
    }

    @GetMapping("/{id}")
    public SpeakerResponse getSpeakerById(@PathVariable Long id) {
        return speakerService.getSpeakerById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SpeakerResponse createSpeaker(@Valid @RequestBody SpeakerRequest request) {
        return speakerService.createSpeaker(request);
    }

    @PutMapping("/{id}")
    public SpeakerResponse updateSpeaker(@PathVariable Long id, @Valid @RequestBody SpeakerRequest request) {
        return speakerService.updateSpeaker(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSpeaker(@PathVariable Long id) {
        speakerService.deleteSpeaker(id);
    }
}
