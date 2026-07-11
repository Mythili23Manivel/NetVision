package com.netvision.sys.entity;

import com.netvision.sys.constants.DeviceStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * JPA Entity class representing the "devices" table in MySQL database.
 * Holds device characteristics, network identity, and state.
 */
@Entity
@Table(name = "devices", indexes = {
        @Index(name = "idx_device_status", columnList = "status"),
        @Index(name = "idx_device_type", columnList = "device_type"),
        @Index(name = "idx_ip_address", columnList = "ip_address")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "device_id", length = 36, nullable = false, updatable = false)
    private String deviceId;

    @Column(name = "device_name", length = 100, nullable = false)
    private String deviceName;

    @Column(name = "device_type", length = 50, nullable = false)
    private String deviceType;

    @Column(name = "manufacturer", length = 100, nullable = false)
    private String manufacturer;

    @Column(name = "model_number", length = 100, nullable = false)
    private String modelNumber;

    @Column(name = "firmware_version", length = 30, nullable = false)
    private String firmwareVersion;

    @Column(name = "mac_address", length = 17, nullable = false, unique = true)
    private String macAddress;

    @Column(name = "ip_address", length = 45, nullable = false)
    private String ipAddress;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private DeviceStatus status;

    @Column(name = "location", length = 200, nullable = false)
    private String location;

    @CreationTimestamp
    @Column(name = "installation_date", nullable = false, updatable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime installationDate;

    @UpdateTimestamp
    @Column(name = "last_updated", nullable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP")
    private LocalDateTime lastUpdated;
}
