package com.academy.eventhub.repository;

import com.academy.eventhub.model.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagRepository extends JpaRepository<Tag, Long> {
}
