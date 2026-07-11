package com.netvision.sys.service;

import com.netvision.sys.constants.DeviceStatus;
import com.netvision.sys.dto.DeviceResponseDto;
import com.netvision.sys.dto.DeviceRequestDto;
import com.netvision.sys.response.PagedResponse;

import java.util.Map;

/**
 * Service interface defining business logic operations for devices.
 */
public interface DeviceService {

    /**
     * Registers a new device.
     */
    DeviceResponseDto registerDevice(DeviceRequestDto request);

    /**
     * Retrieves a device by its unique ID.
     */
    DeviceResponseDto getDeviceById(String id);

    /**
     * Retrieves a paginated list of all devices.
     */
    PagedResponse<DeviceResponseDto> getAllDevices(int page, int size, String sortBy, String sortDir);

    /**
     * Updates an existing device.
     */
    DeviceResponseDto updateDevice(String id, DeviceRequestDto request);

    /**
     * Deletes a device by its ID.
     */
    void deleteDevice(String id);

    /**
     * Updates only the firmware version on a device (Firmware Management).
     */
    DeviceResponseDto updateFirmware(String id, String newVersion);

    /**
     * Updates only the health status of a device (Health Monitoring).
     */
    DeviceResponseDto updateStatus(String id, DeviceStatus newStatus);

    /**
     * Searches devices dynamically based on a search filter key and value.
     */
    PagedResponse<DeviceResponseDto> searchDevices(String filterType, String filterValue, int page, int size, String sortBy, String sortDir);

    /**
     * Returns consolidated dashboard statistics.
     */
    Map<String, Object> getDashboardStats();
}
