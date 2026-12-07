package com.foodapp.reservation.repository;

import com.foodapp.reservation.entity.TableReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TableReservationRepository extends JpaRepository<TableReservation, Long> {
    List<TableReservation> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<TableReservation> findAllByOrderByCreatedAtDesc();
}
