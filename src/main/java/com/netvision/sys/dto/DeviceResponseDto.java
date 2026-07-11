package com.netvision.sys.dto;

import com.netvision.sys.constants.DeviceStatus;
import com.netvision.sys.entity.Device;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response Data Transfer Object (DTO) containing device information sent back to the client.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceResponseDto {

    private String deviceId;
    private String deviceName;
    private String deviceType;
    private String manufacturer;
    private String modelNumber;
    private String firmwareVersion;
    private String macAddress;
    private String ipAddress;
    private DeviceStatus status;
    private String location;
    private LocalDateTime installationDate;
    private LocalDateTime lastUpdated;

    /**
     * Map a Device entity to a response DTO.
     */
    public static DeviceResponseDto fromEntity(Device device) {
        if (device == null) {
            return null;
        }
        return DeviceResponseDto.builder()
                .deviceId(device.getDeviceId())
                .deviceName(device.getDeviceName())
                .deviceType(device.getDeviceType())
                .manufacturer(device.getManufacturer())
                .modelNumber(device.getModelNumber())
                .firmwareVersion(device.getFirmwareVersion())
                .macAddress(device.getMacAddress())
                .ipAddress(device.getIpAddress())
                .status(device.getStatus())
                .location(device.getLocation())
                .installationDate(device.getInstallationDate())
                .lastUpdated(device.getLastUpdated())
                .build();
    }
}
