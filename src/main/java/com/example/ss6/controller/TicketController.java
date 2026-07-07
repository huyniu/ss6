package com.example.ss6.controller;

import com.example.ss6.dto.ApiResponse;
import com.example.ss6.dto.TicketRequest;
import com.example.ss6.dto.TicketResponse;
import com.example.ss6.dto.TicketSummaryResponse;
import com.example.ss6.service.ParkingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tickets")
public class TicketController {

    private final ParkingService parkingService;

    public TicketController(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    @PostMapping("/check-in")
    public ResponseEntity<ApiResponse<TicketResponse>> checkIn(@RequestBody TicketRequest request) {
        TicketResponse response = parkingService.checkIn(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Checked in successfully", response));
    }

    @PutMapping("/check-out/{vehicleId}")
    public ResponseEntity<ApiResponse<TicketResponse>> checkOut(@PathVariable Long vehicleId) {
        TicketResponse response = parkingService.checkOut(vehicleId);
        return ResponseEntity.status(HttpStatus.CREATED) // Dùng CREATED để giống với ảnh bài tập yêu cầu
                .body(new ApiResponse<>(true, "Checked out successfully", response));
    }
    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<List<TicketSummaryResponse>>> getTodayTicketSummary() {
        List<TicketSummaryResponse> summaryList = parkingService.getTodayTicketSummary();
        return ResponseEntity.ok(new ApiResponse<>(true, "Vehicles fetched successfully", summaryList));
    }
}