package io.github.szybecki.network.device.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import io.github.szybecki.network.device.exception.DeviceNotFoundException;
import io.github.szybecki.network.device.exception.DuplicateDeviceException;
import io.github.szybecki.network.device.exception.InvalidMacAddressException;
import io.github.szybecki.network.device.exception.InvalidUplinkException;
import io.github.szybecki.network.device.model.Device;
import io.github.szybecki.network.device.model.DeviceType;
import io.github.szybecki.network.device.repository.DeviceRepository;

import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class DeviceService {

    private static final Pattern MAC_ADDRESS_PATTERN = Pattern.compile("^([0-9A-Fa-f]{2}[:-]){5}([0-9A-Fa-f]{2})$");

    private final DeviceRepository deviceRepository;

    public Device registerDevice(DeviceType deviceType, String macAddress, String uplinkMacAddress) {
        if (!isValidMacAddress(macAddress)) {
            throw new InvalidMacAddressException("Invalid MAC address format: " + macAddress);
        }

        if (deviceRepository.existsByMacAddress(macAddress)) {
            throw new DuplicateDeviceException("Device with MAC address " + macAddress + " already exists");
        }

        if (uplinkMacAddress != null && !uplinkMacAddress.isEmpty()) {
            if (!isValidMacAddress(uplinkMacAddress)) {
                throw new InvalidMacAddressException("Invalid uplink MAC address format: " + uplinkMacAddress);
            }

            if (!deviceRepository.existsByMacAddress(uplinkMacAddress)) {
                throw new InvalidUplinkException("Uplink device with MAC address " + uplinkMacAddress + " does not exist");
            }
        }

        Device device = new Device(deviceType, macAddress, uplinkMacAddress);

        return deviceRepository.save(device);
    }

    public List<Device> getAllDevicesSortedByType() {
        return deviceRepository.findAllSortedByType();
    }

    public Device getDeviceByMacAddress(String macAddress) {
        return deviceRepository.findByMacAddress(macAddress)
                .orElseThrow(() -> new DeviceNotFoundException("Device with MAC address " + macAddress + " not found"));
    }

    public List<Device> getNetworkTopology() {
        List<Device> allDevices = deviceRepository.findAll();

        return buildTopologyTree(allDevices, null);
    }

    public Device getTopologyFromDevice(String macAddress) {
        Device rootDevice = getDeviceByMacAddress(macAddress);
        List<Device> allDevices = deviceRepository.findAll();

        Device topologyRoot = new Device(rootDevice);
        buildSubtree(topologyRoot, allDevices);

        return topologyRoot;
    }

    private List<Device> buildTopologyTree(List<Device> devices, String uplinkMacAddress) {
        return devices.stream()
                .filter(d -> Objects.equals(d.getUplinkMacAddress(), uplinkMacAddress)
                          || (uplinkMacAddress == null && (d.getUplinkMacAddress() == null || d.getUplinkMacAddress().isEmpty())))
                .map(d -> {
                    Device node = new Device(d);
                    node.setChildren(buildTopologyTree(devices, d.getMacAddress()));
                    return node;
                })
                .toList();
    }

    private void buildSubtree(Device root, List<Device> devices) {
        List<Device> children = devices.stream()
                .filter(d -> root.getMacAddress().equals(d.getUplinkMacAddress()))
                .map(d -> {
                    Device child = new Device(d);
                    buildSubtree(child, devices);
                    return child;
                })
                .toList();

        root.setChildren(children);
    }

    private boolean isValidMacAddress(String macAddress) {
        return macAddress != null && MAC_ADDRESS_PATTERN.matcher(macAddress).matches();
    }
}
