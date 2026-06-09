package com.academy.eventhub.repository;

import com.academy.eventhub.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    boolean existsByUserIdAndEventId(Long userId, Long eventId);

    boolean existsByUserIdAndEventIdAndIdNot(Long userId, Long eventId, Long id);

    List<Feedback> findByEventIdOrderByIdDesc(Long eventId);

    @Query("""
            select avg(f.rating)
            from Feedback f
            where f.event.id = :eventId
            """)
    Double findAverageRatingByEventId(@Param("eventId") Long eventId);
}
