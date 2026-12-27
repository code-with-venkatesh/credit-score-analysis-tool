package com.nordhamn.data.outbox;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OutboxRepository extends JpaRepository<OutboxEvent, Long> {

    // "skip locked": with 2 instances of this service, each one takes different rows
    @Query(value = """
            select * from outbox_events
            where sent_at is null
            order by id
            limit 50
            for update skip locked
            """, nativeQuery = true)
    List<OutboxEvent> findNextUnsent();
}
