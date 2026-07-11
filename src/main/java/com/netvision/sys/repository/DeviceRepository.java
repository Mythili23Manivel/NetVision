package com.netvision.sys.repository;

import com.netvision.sys.constants.DeviceStatus;
import com.netvision.sys.entity.Device;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository interface for CRUD operations, checks, search filters, and aggregations on Device.
 */
@Repository
public interface DeviceRepository extends JpaRepository<Device, String> {

    /**
     * Checks if a device exists with the specified MAC Address (useful for Registration).
     */
    boolean existsByMacAddress(String macAddress);

    /**
     * Checks if a duplicate MAC Address exists on another device (useful for Update).
     */
    boolean existsByMacAddressAndDeviceIdNot(String macAddress, String deviceId);

    /**
     * Search by Device Name (fuzzy search, case-insensitive).
     */
    Page<Device> findByDeviceNameContainingIgnoreCase(String deviceName, Pageable pageable);

    /**
     * Search by Exact IP Address.
     */
    Page<Device> findByIpAddress(String ipAddress, Pageable pageable);

    /**
     * Search by Device Type (case-insensitive).
     */
    Page<Device> findByDeviceTypeIgnoreCase(String deviceType, Pageable pageable);

    /**
     * Search by Status.
     */
    Page<Device> findByStatus(DeviceStatus status, Pageable pageable);

    /**
     * Search by Firmware Version.
     */
    Page<Device> findByFirmwareVersion(String firmwareVersion, Pageable pageable);

    /**
     * Counts devices by status.
     */
    long countByStatus(DeviceStatus status);

    /**
     * Aggregation query to retrieve device count grouped by Device Type.
     * Useful for dashboard stats.
     */
    @Query("SELECT d.deviceType, COUNT(d) FROM Device d GROUP BY d.deviceType")
    List<Object[]> countDevicesGroupedByType();

    /**
     * Aggregation query to retrieve device count grouped by Status.
     * Useful for dashboard stats.
     */
    @Query("SELECT d.status, COUNT(d) FROM Device d GROUP BY d.status")
    List<Object[]> countDevicesGroupedByStatus();
}
