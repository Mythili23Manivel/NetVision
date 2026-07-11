package com.netvision.sys.serviceImpl;

import com.netvision.sys.constants.DeviceStatus;
import com.netvision.sys.dto.DeviceRequestDto;
import com.netvision.sys.dto.DeviceResponseDto;
import com.netvision.sys.entity.Device;
import com.netvision.sys.exception.BadRequestException;
import com.netvision.sys.exception.DuplicateResourceException;
import com.netvision.sys.exception.ResourceNotFoundException;
import com.netvision.sys.repository.DeviceRepository;
import com.netvision.sys.response.PagedResponse;
import com.netvision.sys.service.DeviceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service implementation containing core enterprise business rules.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DeviceServiceImpl implements DeviceService {

    private final DeviceRepository deviceRepository;

    @Override
    @Transactional
    public DeviceResponseDto registerDevice(DeviceRequestDto request) {
        String normalizedMac = request.getMacAddress().trim().toUpperCase();
        log.info("Attempting to register device with MAC Address: {}", normalizedMac);

        // Enforce uniqueness of MAC Address
        if (deviceRepository.existsByMacAddress(normalizedMac)) {
            log.error("Registration failed. Duplicate MAC Address: {}", normalizedMac);
            throw new DuplicateResourceException("Device", "macAddress", normalizedMac);
        }

        Device device = request.toEntity();
        device.setMacAddress(normalizedMac); // Ensure normalized MAC is stored

        Device savedDevice = deviceRepository.save(device);
        log.info("Device registered successfully with ID: {}", savedDevice.getDeviceId());
        
        return DeviceResponseDto.fromEntity(savedDevice);
    }

    @Override
    @Transactional(readOnly = true)
    public DeviceResponseDto getDeviceById(String id) {
        log.info("Fetching device details for ID: {}", id);
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Device", "id", id));
        return DeviceResponseDto.fromEntity(device);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<DeviceResponseDto> getAllDevices(int page, int size, String sortBy, String sortDir) {
        log.info("Fetching all devices - Page: {}, Size: {}, SortBy: {}, SortDir: {}", page, size, sortBy, sortDir);
        
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.DESC.name()) 
                ? Sort.by(sortBy).descending() 
                : Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Device> devicePage = deviceRepository.findAll(pageable);
        
        List<DeviceResponseDto> content = devicePage.getContent().stream()
                .map(DeviceResponseDto::fromEntity)
                .toList();

        return PagedResponse.<DeviceResponseDto>builder()
                .content(content)
                .pageNumber(devicePage.getNumber())
                .pageSize(devicePage.getSize())
                .totalElements(devicePage.getTotalElements())
                .totalPages(devicePage.getTotalPages())
                .lastPage(devicePage.isLast())
                .build();
    }

    @Override
    @Transactional
    public DeviceResponseDto updateDevice(String id, DeviceRequestDto request) {
        log.info("Attempting to update device ID: {}", id);
        
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Device", "id", id));

        String normalizedMac = request.getMacAddress().trim().toUpperCase();
        
        // Enforce uniqueness of MAC address, ignoring this device itself
        if (deviceRepository.existsByMacAddressAndDeviceIdNot(normalizedMac, id)) {
            log.error("Update failed. MAC Address {} already occupied by another device", normalizedMac);
            throw new DuplicateResourceException("Device", "macAddress", normalizedMac);
        }

        // Apply changes
        device.setDeviceName(request.getDeviceName().trim());
        device.setDeviceType(request.getDeviceType().trim());
        device.setManufacturer(request.getManufacturer().trim());
        device.setModelNumber(request.getModelNumber().trim());
        device.setFirmwareVersion(request.getFirmwareVersion().trim());
        device.setMacAddress(normalizedMac);
        device.setIpAddress(request.getIpAddress().trim());
        device.setStatus(request.getStatus());
        device.setLocation(request.getLocation().trim());

        Device updatedDevice = deviceRepository.save(device);
        log.info("Device ID: {} updated successfully", id);
        
        return DeviceResponseDto.fromEntity(updatedDevice);
    }

    @Override
    @Transactional
    public void deleteDevice(String id) {
        log.info("Attempting to delete device ID: {}", id);
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Device", "id", id));
        deviceRepository.delete(device);
        log.info("Device ID: {} deleted successfully", id);
    }

    @Override
    @Transactional
    public DeviceResponseDto updateFirmware(String id, String newVersion) {
        if (newVersion == null || newVersion.trim().isEmpty()) {
            throw new BadRequestException("Firmware version cannot be empty");
        }
        log.info("Upgrading firmware of device ID: {} to {}", id, newVersion);
        
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Device", "id", id));
        
        device.setFirmwareVersion(newVersion.trim());
        Device updatedDevice = deviceRepository.save(device);
        
        log.info("Firmware upgraded successfully for device ID: {}", id);
        return DeviceResponseDto.fromEntity(updatedDevice);
    }

    @Override
    @Transactional
    public DeviceResponseDto updateStatus(String id, DeviceStatus newStatus) {
        if (newStatus == null) {
            throw new BadRequestException("Device status cannot be null");
        }
        log.info("Toggling health status of device ID: {} to {}", id, newStatus);
        
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Device", "id", id));
        
        device.setStatus(newStatus);
        Device updatedDevice = deviceRepository.save(device);
        
        log.info("Health status toggled successfully for device ID: {}", id);
        return DeviceResponseDto.fromEntity(updatedDevice);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<DeviceResponseDto> searchDevices(String filterType, String filterValue, int page, int size, String sortBy, String sortDir) {
        log.info("Searching devices - FilterType: {}, FilterValue: {}, Page: {}, Size: {}", filterType, filterValue, page, size);
        
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.DESC.name()) 
                ? Sort.by(sortBy).descending() 
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Device> devicePage;
        
        switch (filterType.toLowerCase().trim()) {
            case "name":
                devicePage = deviceRepository.findByDeviceNameContainingIgnoreCase(filterValue, pageable);
                break;
            case "ip":
                devicePage = deviceRepository.findByIpAddress(filterValue, pageable);
                break;
            case "type":
                devicePage = deviceRepository.findByDeviceTypeIgnoreCase(filterValue, pageable);
                break;
            case "status":
                try {
                    DeviceStatus status = DeviceStatus.valueOf(filterValue.toUpperCase().trim());
                    devicePage = deviceRepository.findByStatus(status, pageable);
                } catch (IllegalArgumentException e) {
                    throw new BadRequestException("Invalid status filter value: " + filterValue + ". Allowed values: ONLINE, OFFLINE, WARNING, MAINTENANCE");
                }
                break;
            case "firmware":
                devicePage = deviceRepository.findByFirmwareVersion(filterValue, pageable);
                break;
            default:
                throw new BadRequestException("Invalid search filter type: " + filterType + ". Allowed: name, ip, type, status, firmware");
        }

        List<DeviceResponseDto> content = devicePage.getContent().stream()
                .map(DeviceResponseDto::fromEntity)
                .toList();

        return PagedResponse.<DeviceResponseDto>builder()
                .content(content)
                .pageNumber(devicePage.getNumber())
                .pageSize(devicePage.getSize())
                .totalElements(devicePage.getTotalElements())
                .totalPages(devicePage.getTotalPages())
                .lastPage(devicePage.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getDashboardStats() {
        log.info("Calculating network devices dashboard statistics");
        
        long totalDevices = deviceRepository.count();
        long activeDevices = deviceRepository.countByStatus(DeviceStatus.ONLINE);
        long offlineDevices = deviceRepository.countByStatus(DeviceStatus.OFFLINE);

        // Fetch type counts and convert Object[] to clean key-value pairs
        List<Object[]> rawTypeCounts = deviceRepository.countDevicesGroupedByType();
        Map<String, Long> deviceTypeCount = new HashMap<>();
        for (Object[] row : rawTypeCounts) {
            deviceTypeCount.put((String) row[0], (Long) row[1]);
        }

        // Fetch status/health counts and convert to key-value pairs
        List<Object[]> rawStatusCounts = deviceRepository.countDevicesGroupedByStatus();
        Map<String, Long> healthSummary = new HashMap<>();
        for (Object[] row : rawStatusCounts) {
            healthSummary.put(row[0].toString(), (Long) row[1]);
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalDevices", totalDevices);
        stats.put("activeDevices", activeDevices);
        stats.put("offlineDevices", offlineDevices);
        stats.put("deviceTypeCount", deviceTypeCount);
        stats.put("healthSummary", healthSummary);

        return stats;
    }
}
