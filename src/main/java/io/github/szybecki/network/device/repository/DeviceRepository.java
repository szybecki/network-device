package io.github.szybecki.network.device.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import io.github.szybecki.network.device.model.Device;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeviceRepository extends JpaRepository<Device, Long> {

    Optional<Device> findByMacAddress(String macAddress);

    @Query("SELECT d FROM Device d ORDER BY " +
           "CASE d.deviceType " +
           "WHEN io.github.szybecki.network.device.model.DeviceType.GATEWAY THEN 1 " +
           "WHEN io.github.szybecki.network.device.model.DeviceType.SWITCH THEN 2 " +
           "WHEN io.github.szybecki.network.device.model.DeviceType.ACCESS_POINT THEN 3 " +
           "END")
    List<Device> findAllSortedByType();

    boolean existsByMacAddress(String macAddress);
}
