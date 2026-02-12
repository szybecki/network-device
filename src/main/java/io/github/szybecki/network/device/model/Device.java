package io.github.szybecki.network.device.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "device")
public class Device {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "device_type", nullable = false)
    private DeviceType deviceType;

    @Column(name = "mac_address", unique = true, nullable = false, length = 17)
    private String macAddress;

    @Column(name = "uplink_mac_address", length = 17)
    private String uplinkMacAddress;

    @Transient
    private List<Device> children = new ArrayList<>();

    public Device(DeviceType deviceType, String macAddress, String uplinkMacAddress) {
        this.deviceType = deviceType;
        this.macAddress = macAddress;
        this.uplinkMacAddress = uplinkMacAddress;
        this.children = new ArrayList<>();
    }

    /**
     * Copy constructor for topology building
     */
    public Device(Device other) {
        this.deviceType = other.deviceType;
        this.macAddress = other.macAddress;
        this.uplinkMacAddress = other.uplinkMacAddress;
        this.children = new ArrayList<>();
    }
}
