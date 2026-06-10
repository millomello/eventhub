package com.academy.eventhub.repository;

import com.academy.eventhub.model.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Set;

public interface EventRepository extends JpaRepository<Event, Long> {

    @Query("""
            select distinct e
            from Event e
            where (:startOfDay is null or e.startsAt >= :startOfDay)
              and (:startOfNextDay is null or e.startsAt < :startOfNextDay)
              and (:venueId is null or e.venue.id = :venueId)
              and (:organizerId is null or e.organizer.id = :organizerId)
            """)
    Page<Event> findAllWithFilters(
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("startOfNextDay") LocalDateTime startOfNextDay,
            @Param("venueId") Long venueId,
            @Param("organizerId") Long organizerId,
            Pageable pageable
    );

    @Query("""
            select distinct e
            from Event e
            where (:venueId is null or e.venue.id = :venueId)
              and (:organizerId is null or e.organizer.id = :organizerId)
            """)
    Page<Event> findAllWithFiltersWithoutDate(
            @Param("venueId") Long venueId,
            @Param("organizerId") Long organizerId,
            Pageable pageable
    );

    @Query("""
            select distinct e
            from Event e
            where (:startOfDay is null or e.startsAt >= :startOfDay)
              and (:startOfNextDay is null or e.startsAt < :startOfNextDay)
              and (:venueId is null or e.venue.id = :venueId)
              and (:organizerId is null or e.organizer.id = :organizerId)
              and (
                    select count(distinct t.id)
                    from Event taggedEvent
                    join taggedEvent.tags t
                    where taggedEvent = e
                      and t.id in :tagIds
                  ) = :tagCount
            """)
    Page<Event> findAllWithFiltersAndAllTags(
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("startOfNextDay") LocalDateTime startOfNextDay,
            @Param("tagIds") Set<Long> tagIds,
            @Param("tagCount") long tagCount,
            @Param("venueId") Long venueId,
            @Param("organizerId") Long organizerId,
            Pageable pageable
    );

    @Query("""
            select distinct e
            from Event e
            where (:venueId is null or e.venue.id = :venueId)
              and (:organizerId is null or e.organizer.id = :organizerId)
              and (
                    select count(distinct t.id)
                    from Event taggedEvent
                    join taggedEvent.tags t
                    where taggedEvent = e
                      and t.id in :tagIds
                  ) = :tagCount
            """)
    Page<Event> findAllWithFiltersAndAllTagsWithoutDate(
            @Param("tagIds") Set<Long> tagIds,
            @Param("tagCount") long tagCount,
            @Param("venueId") Long venueId,
            @Param("organizerId") Long organizerId,
            Pageable pageable
    );
}
