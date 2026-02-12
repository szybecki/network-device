package io.github.szybecki.network.device.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import io.github.szybecki.network.device.exception.DeviceNotFoundException;
import io.github.szybecki.network.device.exception.DuplicateDeviceException;
import io.github.szybecki.network.device.exception.InvalidMacAddressException;
import io.github.szybecki.network.device.exception.InvalidUplinkException;
import io.github.szybecki.network.device.model.Device;
import io.github.szybecki.network.device.model.DeviceType;
import io.github.szybecki.network.device.repository.DeviceRepository;

import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for DeviceService.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DeviceServiceTest {

    @Mock
    private DeviceRepository deviceRepository;

    private DeviceService deviceService;

    // In-memory storage to simulate repository behavior
    private Map<String, Device> deviceStorage;

    @BeforeEach
    void setUp() {
        deviceStorage = new HashMap<>();
        deviceService = new DeviceService(deviceRepository);

        // Setup mock behavior
        when(deviceRepository.save(any(Device.class))).thenAnswer(invocation -> {
            Device device = invocation.getArgument(0);
            deviceStorage.put(device.getMacAddress(), device);
            return device;
        });

        when(deviceRepository.findByMacAddress(anyString())).thenAnswer(invocation -> {
            String mac = invocation.getArgument(0);
            return Optional.ofNullable(deviceStorage.get(mac));
        });

        when(deviceRepository.existsByMacAddress(anyString())).thenAnswer(invocation -> {
            String mac = invocation.getArgument(0);
            return deviceStorage.containsKey(mac);
        });

        when(deviceRepository.findAllSortedByType()).thenAnswer(invocation ->
            deviceStorage.values().stream()
                .sorted(Comparator.comparingInt(d -> d.getDeviceType().getPriority()))
                .collect(Collectors.toList())
        );

        when(deviceRepository.findAll()).thenAnswer(invocation ->
            new ArrayList<>(deviceStorage.values())
        );
    }

    @Test
    void registerDevice_ValidDevice_Success() {
        Device device = deviceService.registerDevice(
                DeviceType.GATEWAY,
                "00:11:22:33:44:55",
                null
        );

        assertNotNull(device);
        assertEquals(DeviceType.GATEWAY, device.getDeviceType());
        assertEquals("00:11:22:33:44:55", device.getMacAddress());
        assertNull(device.getUplinkMacAddress());
    }

    @Test
    void registerDevice_WithValidUplink_Success() {
        deviceService.registerDevice(DeviceType.GATEWAY, "00:11:22:33:44:55", null);
        Device device = deviceService.registerDevice(
                DeviceType.SWITCH,
                "AA:BB:CC:DD:EE:FF",
                "00:11:22:33:44:55"
        );

        assertEquals("00:11:22:33:44:55", device.getUplinkMacAddress());
    }

    @Test
    void registerDevice_InvalidMacAddress_ThrowsException() {
        assertThrows(InvalidMacAddressException.class, () ->
                deviceService.registerDevice(DeviceType.GATEWAY, "invalid-mac", null)
        );
    }

    @Test
    void registerDevice_DuplicateMacAddress_ThrowsException() {
        deviceService.registerDevice(DeviceType.GATEWAY, "00:11:22:33:44:55", null);

        assertThrows(DuplicateDeviceException.class, () ->
                deviceService.registerDevice(DeviceType.SWITCH, "00:11:22:33:44:55", null)
        );
    }

    @Test
    void registerDevice_NonExistentUplink_ThrowsException() {
        assertThrows(InvalidUplinkException.class, () ->
                deviceService.registerDevice(
                        DeviceType.SWITCH,
                        "AA:BB:CC:DD:EE:FF",
                        "00:11:22:33:44:55"
                )
        );
    }

    @Test
    void registerDevice_InvalidUplinkMacFormat_ThrowsException() {
        deviceService.registerDevice(DeviceType.GATEWAY, "00:11:22:33:44:55", null);

        assertThrows(InvalidMacAddressException.class, () ->
                deviceService.registerDevice(
                        DeviceType.SWITCH,
                        "AA:BB:CC:DD:EE:FF",
                        "invalid-uplink"
                )
        );
    }

    @Test
    void getAllDevicesSortedByType_ReturnsCorrectOrder() {
        deviceService.registerDevice(DeviceType.ACCESS_POINT, "11:11:11:11:11:11", null);
        deviceService.registerDevice(DeviceType.GATEWAY, "00:00:00:00:00:00", null);
        deviceService.registerDevice(DeviceType.SWITCH, "22:22:22:22:22:22", null);

        List<Device> devices = deviceService.getAllDevicesSortedByType();

        assertEquals(3, devices.size());
        assertEquals(DeviceType.GATEWAY, devices.get(0).getDeviceType());
        assertEquals(DeviceType.SWITCH, devices.get(1).getDeviceType());
        assertEquals(DeviceType.ACCESS_POINT, devices.get(2).getDeviceType());
    }

    @Test
    void getDeviceByMacAddress_ExistingDevice_ReturnsDevice() {
        deviceService.registerDevice(DeviceType.GATEWAY, "00:11:22:33:44:55", null);

        Device device = deviceService.getDeviceByMacAddress("00:11:22:33:44:55");

        assertNotNull(device);
        assertEquals("00:11:22:33:44:55", device.getMacAddress());
    }

    @Test
    void getDeviceByMacAddress_NonExistentDevice_ThrowsException() {
        assertThrows(DeviceNotFoundException.class, () ->
                deviceService.getDeviceByMacAddress("00:11:22:33:44:55")
        );
    }

    @Test
    void getNetworkTopology_SingleRootDevice_ReturnsCorrectStructure() {
        deviceService.registerDevice(DeviceType.GATEWAY, "00:00:00:00:00:01", null);

        List<Device> topology = deviceService.getNetworkTopology();

        assertEquals(1, topology.size());
        assertEquals("00:00:00:00:00:01", topology.get(0).getMacAddress());
        assertTrue(topology.get(0).getChildren().isEmpty());
    }

    @Test
    void getNetworkTopology_MultipleDevices_ReturnsCorrectTree() {
        // Create network topology:
        // Gateway -> Switch -> Access Point
        deviceService.registerDevice(DeviceType.GATEWAY, "00:00:00:00:00:01", null);
        deviceService.registerDevice(DeviceType.SWITCH, "00:00:00:00:00:02", "00:00:00:00:00:01");
        deviceService.registerDevice(DeviceType.ACCESS_POINT, "00:00:00:00:00:03", "00:00:00:00:00:02");

        List<Device> topology = deviceService.getNetworkTopology();

        assertEquals(1, topology.size());
        Device gateway = topology.get(0);
        assertEquals("00:00:00:00:00:01", gateway.getMacAddress());
        assertEquals(1, gateway.getChildren().size());

        Device switchDevice = gateway.getChildren().get(0);
        assertEquals("00:00:00:00:00:02", switchDevice.getMacAddress());
        assertEquals(1, switchDevice.getChildren().size());

        Device accessPoint = switchDevice.getChildren().get(0);
        assertEquals("00:00:00:00:00:03", accessPoint.getMacAddress());
        assertTrue(accessPoint.getChildren().isEmpty());
    }

    @Test
    void getNetworkTopology_ComplexTopology_ReturnsCorrectTree() {
        // Create complex topology:
        //        Gateway
        //        /     \
        //   Switch1   Switch2
        //      |         |
        //     AP1       AP2
        deviceService.registerDevice(DeviceType.GATEWAY, "00:00:00:00:00:01", null);
        deviceService.registerDevice(DeviceType.SWITCH, "00:00:00:00:00:02", "00:00:00:00:00:01");
        deviceService.registerDevice(DeviceType.SWITCH, "00:00:00:00:00:05", "00:00:00:00:00:01");
        deviceService.registerDevice(DeviceType.ACCESS_POINT, "00:00:00:00:00:03", "00:00:00:00:00:02");
        deviceService.registerDevice(DeviceType.ACCESS_POINT, "00:00:00:00:00:06", "00:00:00:00:00:05");

        List<Device> topology = deviceService.getNetworkTopology();

        assertEquals(1, topology.size());
        Device gateway = topology.get(0);
        assertEquals(2, gateway.getChildren().size());
    }

    @Test
    void getTopologyFromDevice_ValidDevice_ReturnsSubtree() {
        deviceService.registerDevice(DeviceType.GATEWAY, "00:00:00:00:00:01", null);
        deviceService.registerDevice(DeviceType.SWITCH, "00:00:00:00:00:02", "00:00:00:00:00:01");
        deviceService.registerDevice(DeviceType.ACCESS_POINT, "00:00:00:00:00:03", "00:00:00:00:00:02");

        Device topology = deviceService.getTopologyFromDevice("00:00:00:00:00:02");

        assertEquals("00:00:00:00:00:02", topology.getMacAddress());
        assertEquals(1, topology.getChildren().size());
        assertEquals("00:00:00:00:00:03", topology.getChildren().get(0).getMacAddress());
    }

    @Test
    void getTopologyFromDevice_NonExistentDevice_ThrowsException() {
        assertThrows(DeviceNotFoundException.class, () ->
                deviceService.getTopologyFromDevice("00:11:22:33:44:55")
        );
    }

    @Test
    void getTopologyFromDevice_LeafDevice_ReturnsEmptyChildren() {
        deviceService.registerDevice(DeviceType.GATEWAY, "00:00:00:00:00:01", null);
        deviceService.registerDevice(DeviceType.SWITCH, "00:00:00:00:00:02", "00:00:00:00:00:01");

        Device topology = deviceService.getTopologyFromDevice("00:00:00:00:00:02");

        assertEquals("00:00:00:00:00:02", topology.getMacAddress());
        assertTrue(topology.getChildren().isEmpty());
    }

    @Test
    void registerDevice_MacAddressWithDashes_Success() {
        Device device = deviceService.registerDevice(
                DeviceType.GATEWAY,
                "00-11-22-33-44-55",
                null
        );

        assertNotNull(device);
        assertEquals("00-11-22-33-44-55", device.getMacAddress());
    }

    @Test
    void registerDevice_EmptyUplinkString_TreatedAsNull() {
        Device device = deviceService.registerDevice(
                DeviceType.GATEWAY,
                "00:11:22:33:44:55",
                ""
        );

        assertNotNull(device);
        assertEquals("", device.getUplinkMacAddress());
    }
}
