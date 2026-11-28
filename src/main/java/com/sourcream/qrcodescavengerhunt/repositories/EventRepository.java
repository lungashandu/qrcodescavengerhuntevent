package com.sourcream.qrcodescavengerhunt.repositories;

import com.sourcream.qrcodescavengerhunt.domain.entities.EventEntity;
import com.sourcream.qrcodescavengerhunt.domain.entities.EventVisibility;
import com.sourcream.qrcodescavengerhunt.domain.projection.AdminEventSearchProjection;
import com.sourcream.qrcodescavengerhunt.domain.projection.EventTimeProjection;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<EventEntity, Long> {
    Slice<EventEntity> findByVisibilityAndStartTimeLessThanEqualAndEndTimeGreaterThanEqual(EventVisibility visibility, String startTime, String endTime, Pageable pageable);

    List<EventEntity> findByUserEntityId(Long userId);

    Slice<EventEntity> findByVisibilityAndEndTimeLessThanEqual(EventVisibility visibility, String endTime, Pageable pageable);

    @Query("""
            SELECT
                e.id AS eventId,
                e.eventName AS eventName,
                u.fullname AS creator,
                
                (SELECT COUNT(l.id)
                FROM LocationEntity l
                WHERE l.eventEntity = e) AS numberOfLocations,
                
                (SELECT COUNT(DISTINCT p.userEntity.id)
                FROM ProgressEntity p
                WHERE p.eventEntity = e) AS participants,
                
                e.startTime AS startTime,
                e.endTime AS endTime
                
            FROM EventEntity e
            JOIN e.userEntity u
            
            WHERE (
                :search IS NULL
                OR :search = ''
                OR LOWER(e.eventName) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(u.fullname) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))
            )
            
            ORDER BY e.eventName ASC
            """)
    Slice<AdminEventSearchProjection> searchAdminEvents(@Param("search") String search, Pageable pageable);

    List<EventTimeProjection> findAllProjectedBy();
}
