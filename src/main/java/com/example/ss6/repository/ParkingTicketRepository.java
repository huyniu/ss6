package com.example.ss6.repository;

import com.example.ss6.dto.TicketSummaryResponse;
import com.example.ss6.entity.ParkingTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingTicketRepository extends JpaRepository<ParkingTicket, Long> {

    // Hàm cũ của bài trước
    Optional<ParkingTicket> findFirstByVehicleIdAndCheckOutTimeIsNullOrderByCheckInTimeDesc(Long vehicleId);

    // Hàm mới áp dụng DTO Projection
    @Query("SELECT new com.example.ss6.dto.TicketSummaryResponse(t.id, t.vehicle.licensePlate, t.vehicle.type, t.zone.name, t.checkInTime, t.checkOutTime) " +
            "FROM ParkingTicket t " +
            "WHERE t.checkInTime >= :startOfDay AND t.checkInTime <= :endOfDay")
    List<TicketSummaryResponse> findTicketsForToday(@Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);
}