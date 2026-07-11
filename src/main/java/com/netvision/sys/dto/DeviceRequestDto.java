package com.netvision.sys.dto;

import com.netvision.sys.constants.DeviceStatus;
import com.netvision.sys.entity.Device;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request Data Transfer Object (DTO) containing validations for registering or updating a device.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceRequestDto {

    @NotBlank(message = "Device name is required")
    @Size(max = 100, message = "Device name cannot exceed 100 characters")
    private String deviceName;

    @NotBlank(message = "Device type is required")
    @Size(max = 50, message = "Device type cannot exceed 50 characters")
    private String deviceType;

    @NotBlank(message = "Manufacturer is required")
    @Size(max = 100, message = "Manufacturer cannot exceed 100 characters")
    private String manufacturer;

    @NotBlank(message = "Model number is required")
    @Size(max = 100, message = "Model number cannot exceed 100 characters")
    private String modelNumber;

    @NotBlank(message = "Firmware version is required")
    @Size(max = 30, message = "Firmware version cannot exceed 30 characters")
    private String firmwareVersion;

    @NotBlank(message = "MAC address is required")
    @Pattern(
            regexp = "^([0-9A-Fa-f]{2}[:-]){5}([0-9A-Fa-f]{2})$",
            message = "Invalid MAC address format (expected XX:XX:XX:XX:XX:XX or XX-XX-XX-XX-XX-XX)"
    )
    private String macAddress;

    @NotBlank(message = "IP address is required")
    @Pattern(
            regexp = "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$",
            message = "Invalid IPv4 address format"
    )
    private String ipAddress;

    @NotNull(message = "Device status is required")
    private DeviceStatus status;

    @NotBlank(message = "Location description is required")
    @Size(max = 200, message = "Location cannot exceed 200 characters")
    private String location;

    /**
     * Map request DTO fields to a new Device entity.
     */
    public Device toEntity() {
        return Device.builder()
                .deviceName(this.deviceName.trim())
                .deviceType(this.deviceType.trim())
                .manufacturer(this.manufacturer.trim())
                .modelNumber(this.modelNumber.trim())
                .firmwareVersion(this.firmwareVersion.trim())
                .macAddress(this.macAddress.trim().toUpperCase()) // Normalize MAC
                .ipAddress(this.ipAddress.trim())
                .status(this.status)
                .location(this.location.trim())
                .build();
    }
}
