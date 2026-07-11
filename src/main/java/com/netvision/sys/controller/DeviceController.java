package com.netvision.sys.controller;

import com.netvision.sys.constants.DeviceStatus;
import com.netvision.sys.dto.DeviceRequestDto;
import com.netvision.sys.dto.DeviceResponseDto;
import com.netvision.sys.response.ApiResponse;
import com.netvision.sys.response.PagedResponse;
import com.netvision.sys.service.DeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST Controller exposing NetVision endpoints for device control, firmware configurations, status monitoring, and statistics.
 */
@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Device Controller", description = "REST APIs for Network Device Management, Firmware Updates, Health Status Monitoring, and Dashboard Analytics")
public class DeviceController {

    private final DeviceService deviceService;

    @PostMapping
    @Operation(summary = "Register Device", description = "Registers a new network device in the system and stores it in the database. Validates MAC address uniqueness and IP formatting.")
    public ResponseEntity<ApiResponse<DeviceResponseDto>> registerDevice(
            @Valid @RequestBody DeviceRequestDto requestDto) {
        log.info("Received request to register device: {}", requestDto.getDeviceName());
        DeviceResponseDto response = deviceService.registerDevice(requestDto);
        return new ResponseEntity<>(
                ApiResponse.success("Device registered successfully", response), 
                HttpStatus.CREATED
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Device by ID", description = "Fetches complete device records mapped to the provided UUID.")
    public ResponseEntity<ApiResponse<DeviceResponseDto>> getDeviceById(
            @PathVariable @Parameter(description = "UUID of the device") String id) {
        log.info("Received request to fetch device ID: {}", id);
        DeviceResponseDto response = deviceService.getDeviceById(id);
        return ResponseEntity.ok(ApiResponse.success("Device retrieved successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get All Devices", description = "Retrieves a paginated list of all registered network devices. Supports sorting by columns.")
    public ResponseEntity<ApiResponse<PagedResponse<DeviceResponseDto>>> getAllDevices(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sortBy", defaultValue = "deviceName") String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "asc") String sortDir) {
        log.info("Received request to fetch all devices with pagination");
        PagedResponse<DeviceResponseDto> response = deviceService.getAllDevices(page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success("Devices list retrieved successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update Device", description = "Updates all fields of an existing network device, keeping MAC address checks operational.")
    public ResponseEntity<ApiResponse<DeviceResponseDto>> updateDevice(
            @PathVariable String id,
            @Valid @RequestBody DeviceRequestDto requestDto) {
        log.info("Received request to update device ID: {}", id);
        DeviceResponseDto response = deviceService.updateDevice(id, requestDto);
        return ResponseEntity.ok(ApiResponse.success("Device updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete Device", description = "Permanently removes a network device configuration from the database.")
    public ResponseEntity<ApiResponse<Void>> deleteDevice(@PathVariable String id) {
        log.info("Received request to delete device ID: {}", id);
        deviceService.deleteDevice(id);
        return ResponseEntity.ok(ApiResponse.success("Device deleted successfully"));
    }

    @PatchMapping("/{id}/firmware")
    @Operation(summary = "Update Firmware Version", description = "Updates only the firmware version and lastUpdated timestamp of a target device.")
    public ResponseEntity<ApiResponse<DeviceResponseDto>> updateFirmware(
            @PathVariable String id,
            @RequestParam @Parameter(description = "New firmware version string") String version) {
        log.info("Received request to update firmware of device ID: {} to {}", id, version);
        DeviceResponseDto response = deviceService.updateFirmware(id, version);
        return ResponseEntity.ok(ApiResponse.success("Firmware version updated successfully", response));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update Health Status", description = "Updates only the status field (ONLINE, OFFLINE, WARNING, MAINTENANCE) of a device.")
    public ResponseEntity<ApiResponse<DeviceResponseDto>> updateStatus(
            @PathVariable String id,
            @RequestParam @Parameter(description = "Target status enum value") DeviceStatus status) {
        log.info("Received request to change status of device ID: {} to {}", id, status);
        DeviceResponseDto response = deviceService.updateStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Device status updated successfully", response));
    }

    @GetMapping("/search")
    @Operation(summary = "Search Devices", description = "Finds devices based on query parameters. Supported filter types: 'name' (fuzzy), 'ip' (exact), 'type' (exact), 'status' (exact), and 'firmware' (exact). Supports pagination.")
    public ResponseEntity<ApiResponse<PagedResponse<DeviceResponseDto>>> searchDevices(
            @RequestParam @Parameter(description = "Search filter type (name, ip, type, status, firmware)") String type,
            @RequestParam @Parameter(description = "Filter search value") String value,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sortBy", defaultValue = "deviceName") String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "asc") String sortDir) {
        log.info("Received request to search devices by {} = {}", type, value);
        PagedResponse<DeviceResponseDto> response = deviceService.searchDevices(type, value, page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success("Search results retrieved successfully", response));
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Dashboard Statistics", description = "Aggregates global analytics of the system: total count, active/offline count, device count grouped by types, and health summaries.")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardStats() {
        log.info("Received request for dashboard statistics");
        Map<String, Object> response = deviceService.getDashboardStats();
        return ResponseEntity.ok(ApiResponse.success("Dashboard statistics retrieved successfully", response));
    }
}
