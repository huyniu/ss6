package com.example.ss6.service;

import com.example.ss6.dto.TicketRequest;
import com.example.ss6.dto.TicketResponse;
import com.example.ss6.dto.TicketSummaryResponse;
import com.example.ss6.entity.ParkingTicket;
import com.example.ss6.entity.Vehicle;
import com.example.ss6.entity.Zone;
import com.example.ss6.repository.ParkingTicketRepository;
import com.example.ss6.repository.VehicleRepository;
import com.example.ss6.repository.ZoneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.time.LocalTime;
import com.example.ss6.dto.TicketSummaryResponse;
import java.time.LocalDateTime;

@Service
public class ParkingService {

    private final ParkingTicketRepository ticketRepository;
    private final VehicleRepository vehicleRepository;
    private final ZoneRepository zoneRepository;

    public ParkingService(ParkingTicketRepository ticketRepository, VehicleRepository vehicleRepository, ZoneRepository zoneRepository) {
        this.ticketRepository = ticketRepository;
        this.vehicleRepository = vehicleRepository;
        this.zoneRepository = zoneRepository;
    }

    @Transactional
    public TicketResponse checkIn(TicketRequest req) {
        Vehicle vehicle = vehicleRepository.findById(req.getVehicleId())
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        Zone zone = zoneRepository.findById(req.getZoneId())
                .orElseThrow(() -> new RuntimeException("Zone not found"));

        if (zone.getOccupiedSpots() >= zone.getCapacity()) {
            throw new RuntimeException("Zone is full");
        }

        // Tạo vé mới
        ParkingTicket ticket = new ParkingTicket();
        ticket.setVehicle(vehicle);
        ticket.setZone(zone);
        ticket.setCheckInTime(LocalDateTime.now());

        // Cập nhật số chỗ trống
        zone.setOccupiedSpots(zone.getOccupiedSpots() + 1);
        zoneRepository.save(zone);

        ParkingTicket savedTicket = ticketRepository.save(ticket);
        return mapToResponse(savedTicket);
    }

    @Transactional
    public TicketResponse checkOut(Long vehicleId) {
        // Tìm vé chưa check-out
        ParkingTicket ticket = ticketRepository.findFirstByVehicleIdAndCheckOutTimeIsNullOrderByCheckInTimeDesc(vehicleId)
                .orElseThrow(() -> new RuntimeException("No active ticket found for this vehicle"));

        // Cập nhật giờ check-out
        ticket.setCheckOutTime(LocalDateTime.now());

        // Cập nhật số chỗ trống trong bãi
        Zone zone = ticket.getZone();
        if (zone.getOccupiedSpots() > 0) {
            zone.setOccupiedSpots(zone.getOccupiedSpots() - 1);
            zoneRepository.save(zone);
        }

        ParkingTicket savedTicket = ticketRepository.save(ticket);
        return mapToResponse(savedTicket);
    }
    public List<TicketSummaryResponse> getTodayTicketSummary() {
        // Lấy thời điểm bắt đầu của ngày hôm nay (00:00:00)
        LocalDateTime startOfDay = LocalDateTime.now().with(LocalTime.MIN);
        // Lấy thời điểm kết thúc của ngày hôm nay (23:59:59.999999999)
        LocalDateTime endOfDay = LocalDateTime.now().with(LocalTime.MAX);

        return ticketRepository.findTicketsForToday(startOfDay, endOfDay);
    }

    // Hàm phụ trợ map Entity sang DTO
    private TicketResponse mapToResponse(ParkingTicket ticket) {
        TicketResponse response = new TicketResponse();
        response.setId(ticket.getId());
        response.setLicensePlate(ticket.getVehicle().getLicensePlate());
        response.setVehicleType(ticket.getVehicle().getType());
        response.setZoneName(ticket.getZone().getName());
        response.setCheckInTime(ticket.getCheckInTime());
        response.setCheckOutTime(ticket.getCheckOutTime());
        return response;
    }

}