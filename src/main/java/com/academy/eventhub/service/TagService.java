package com.academy.eventhub.service;

import com.academy.eventhub.dto.TagRequest;
import com.academy.eventhub.dto.TagResponse;
import com.academy.eventhub.exception.ResourceNotFoundException;
import com.academy.eventhub.exception.ValidationException;
import com.academy.eventhub.model.Tag;
import com.academy.eventhub.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagService {

    private final TagRepository tagRepository;

    @Transactional(readOnly = true)
    public List<TagResponse> getAllTags() {
        return tagRepository.findAllByOrderByNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TagResponse getTagById(Long id) {
        return toResponse(findTagById(id));
    }

    @Transactional
    public TagResponse createTag(TagRequest request) {
        String name = request.getName().trim();

        tagRepository.findByNameIgnoreCase(name).ifPresent(tag -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tag already exists");
        });

        Tag tag = new Tag();
        tag.setName(name);
        return toResponse(tagRepository.save(tag));
    }

    @Transactional
    public TagResponse updateTag(Long id, TagRequest request) {
        Tag tag = findTagById(id);
        String name = request.getName().trim();

        tagRepository.findByNameIgnoreCase(name)
                .filter(existingTag -> !existingTag.getId().equals(id))
                .ifPresent(existingTag -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Tag already exists");
                });

        tag.setName(name);
        return toResponse(tag);
    }

    @Transactional
    public void deleteTag(Long id) {
        Tag tag = findTagById(id);

        if (!tag.getEvents().isEmpty()) {
            throw new ValidationException("Cannot delete a tag used by events");
        }

        tagRepository.delete(tag);
    }

    private Tag findTagById(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag not found"));
    }

    private TagResponse toResponse(Tag tag) {
        return new TagResponse(tag.getId(), tag.getName());
    }
}
