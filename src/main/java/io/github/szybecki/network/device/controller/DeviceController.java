package io.github.szybecki.network.device.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.github.szybecki.network.device.dto.DeviceResponse;
import io.github.szybecki.network.device.dto.RegisterDeviceRequest;
import io.github.szybecki.network.device.dto.TopologyNodeResponse;
import io.github.szybecki.network.device.model.Device;
import io.github.szybecki.network.device.service.DeviceService;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
@Tag(name = "Device Management", description = "APIs for managing network devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;

    @PostMapping
    @Operation(summary = "Register a device", description = "Registers a new device to the network deployment")
    public ResponseEntity<DeviceResponse> registerDevice(@Valid @RequestBody RegisterDeviceRequest request) {
        Device device = deviceService.registerDevice(
                request.getDeviceType(),
                request.getMacAddress(),
                request.getUplinkMacAddress()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(DeviceResponse.from(device));
    }

    @GetMapping
    @Operation(summary = "Get all devices", description = "Retrieves all registered devices sorted by type (Gateway > Switch > Access Point)")
    public ResponseEntity<List<DeviceResponse>> getAllDevices() {
        List<DeviceResponse> devices = deviceService.getAllDevicesSortedByType()
                .stream()
                .map(DeviceResponse::from)
                .toList();

        return ResponseEntity.ok(devices);
    }

    @GetMapping("/{macAddress}")
    @Operation(summary = "Get device by MAC address", description = "Retrieves a device by its MAC address")
    public ResponseEntity<DeviceResponse> getDeviceByMacAddress(@PathVariable String macAddress) {
        Device device = deviceService.getDeviceByMacAddress(macAddress);

        return ResponseEntity.ok(DeviceResponse.from(device));
    }

    @GetMapping("/topology")
    @Operation(summary = "Get network topology", description = "Retrieves the complete network topology as a tree structure")
    public ResponseEntity<List<TopologyNodeResponse>> getNetworkTopology() {
        List<TopologyNodeResponse> topology = deviceService.getNetworkTopology()
                .stream()
                .map(TopologyNodeResponse::from)
                .toList();

        return ResponseEntity.ok(topology);
    }

    @GetMapping("/topology/{macAddress}")
    @Operation(summary = "Get topology from device", description = "Retrieves network topology starting from a specific device")
    public ResponseEntity<TopologyNodeResponse> getTopologyFromDevice(@PathVariable String macAddress) {
        Device topology = deviceService.getTopologyFromDevice(macAddress);

        return ResponseEntity.ok(TopologyNodeResponse.from(topology));
    }
}
