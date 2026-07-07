package com.example.ss6.controller;

import com.example.ss6.dto.ApiResponse;
import com.example.ss6.dto.PageResponse;
import com.example.ss6.dto.VehicleCreateRequest;
import com.example.ss6.dto.VehicleResponse;
import com.example.ss6.service.VehicleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<VehicleResponse>> createVehicle(@RequestBody VehicleCreateRequest request) {
        VehicleResponse response = vehicleService.createVehicle(request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Vehicle created successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<VehicleResponse>>> getVehicles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String direction,
            @RequestParam(required = false) String keyword) {

        PageResponse<VehicleResponse> result = vehicleService.getPagedVehicles(page, size, sortBy, direction, keyword);
        return ResponseEntity.ok(new ApiResponse<>(true, "Vehicles fetched successfully", result));
    }
}