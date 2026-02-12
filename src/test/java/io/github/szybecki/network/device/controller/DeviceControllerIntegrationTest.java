package io.github.szybecki.network.device.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import io.github.szybecki.network.device.dto.RegisterDeviceRequest;
import io.github.szybecki.network.device.model.DeviceType;
import io.github.szybecki.network.device.repository.DeviceRepository;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DeviceControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DeviceRepository deviceRepository;

    @BeforeEach
    void setUp() {
        deviceRepository.deleteAll();
    }

    @Test
    void registerDevice_ValidRequest_ReturnsCreated() throws Exception {
        RegisterDeviceRequest request = new RegisterDeviceRequest(
                DeviceType.GATEWAY,
                "00:11:22:33:44:55",
                null
        );

        mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.deviceType").value("GATEWAY"))
                .andExpect(jsonPath("$.macAddress").value("00:11:22:33:44:55"));
    }

    @Test
    void registerDevice_InvalidMacAddress_ReturnsBadRequest() throws Exception {
        RegisterDeviceRequest request = new RegisterDeviceRequest(
                DeviceType.GATEWAY,
                "invalid-mac",
                null
        );

        mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void registerDevice_DuplicateMacAddress_ReturnsConflict() throws Exception {
        RegisterDeviceRequest request = new RegisterDeviceRequest(
                DeviceType.GATEWAY,
                "00:11:22:33:44:55",
                null
        );

        mockMvc.perform(post("/api/devices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));

        mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Conflict"));
    }

    @Test
    void registerDevice_NonExistentUplink_ReturnsBadRequest() throws Exception {
        RegisterDeviceRequest request = new RegisterDeviceRequest(
                DeviceType.SWITCH,
                "AA:BB:CC:DD:EE:FF",
                "00:11:22:33:44:55"
        );

        mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void getAllDevices_EmptyRepository_ReturnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/devices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getAllDevices_MultipleDevices_ReturnsSortedList() throws Exception {
        // Register devices in random order
        registerDevice(DeviceType.ACCESS_POINT, "11:11:11:11:11:11", null);
        registerDevice(DeviceType.GATEWAY, "00:00:00:00:00:00", null);
        registerDevice(DeviceType.SWITCH, "22:22:22:22:22:22", null);

        mockMvc.perform(get("/api/devices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].deviceType").value("GATEWAY"))
                .andExpect(jsonPath("$[1].deviceType").value("SWITCH"))
                .andExpect(jsonPath("$[2].deviceType").value("ACCESS_POINT"));
    }

    @Test
    void getDeviceByMacAddress_ExistingDevice_ReturnsDevice() throws Exception {
        registerDevice(DeviceType.GATEWAY, "00:11:22:33:44:55", null);

        mockMvc.perform(get("/api/devices/00:11:22:33:44:55"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deviceType").value("GATEWAY"))
                .andExpect(jsonPath("$.macAddress").value("00:11:22:33:44:55"));
    }

    @Test
    void getDeviceByMacAddress_NonExistentDevice_ReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/devices/00:11:22:33:44:55"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void getNetworkTopology_EmptyRepository_ReturnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/devices/topology"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getNetworkTopology_SimpleHierarchy_ReturnsCorrectTree() throws Exception {
        registerDevice(DeviceType.GATEWAY, "00:00:00:00:00:01", null);
        registerDevice(DeviceType.SWITCH, "00:00:00:00:00:02", "00:00:00:00:00:01");
        registerDevice(DeviceType.ACCESS_POINT, "00:00:00:00:00:03", "00:00:00:00:00:02");

        mockMvc.perform(get("/api/devices/topology"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].macAddress").value("00:00:00:00:00:01"))
                .andExpect(jsonPath("$[0].children", hasSize(1)))
                .andExpect(jsonPath("$[0].children[0].macAddress").value("00:00:00:00:00:02"))
                .andExpect(jsonPath("$[0].children[0].children[0].macAddress").value("00:00:00:00:00:03"));
    }

    @Test
    void getNetworkTopology_MultipleRoots_ReturnsAllRoots() throws Exception {
        registerDevice(DeviceType.GATEWAY, "00:00:00:00:00:01", null);
        registerDevice(DeviceType.GATEWAY, "00:00:00:00:00:02", null);

        mockMvc.perform(get("/api/devices/topology"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void getTopologyFromDevice_ExistingDevice_ReturnsSubtree() throws Exception {
        registerDevice(DeviceType.GATEWAY, "00:00:00:00:00:01", null);
        registerDevice(DeviceType.SWITCH, "00:00:00:00:00:02", "00:00:00:00:00:01");
        registerDevice(DeviceType.ACCESS_POINT, "00:00:00:00:00:03", "00:00:00:00:00:02");

        mockMvc.perform(get("/api/devices/topology/00:00:00:00:00:02"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.macAddress").value("00:00:00:00:00:02"))
                .andExpect(jsonPath("$.children", hasSize(1)))
                .andExpect(jsonPath("$.children[0].macAddress").value("00:00:00:00:00:03"));
    }

    @Test
    void getTopologyFromDevice_NonExistentDevice_ReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/devices/topology/00:11:22:33:44:55"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void getTopologyFromDevice_LeafDevice_ReturnsEmptyChildren() throws Exception {
        registerDevice(DeviceType.GATEWAY, "00:00:00:00:00:01", null);
        registerDevice(DeviceType.SWITCH, "00:00:00:00:00:02", "00:00:00:00:00:01");

        mockMvc.perform(get("/api/devices/topology/00:00:00:00:00:02"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.macAddress").value("00:00:00:00:00:02"))
                .andExpect(jsonPath("$.children").isEmpty());
    }

    @Test
    void registerDevice_MissingDeviceType_ReturnsBadRequest() throws Exception {
        String request = "{\"macAddress\": \"00:11:22:33:44:55\"}";

        mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Error"));
    }

    @Test
    void registerDevice_MissingMacAddress_ReturnsBadRequest() throws Exception {
        String request = "{\"deviceType\": \"GATEWAY\"}";

        mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Error"));
    }

    @Test
    void registerDevice_InvalidDeviceType_ReturnsBadRequest() throws Exception {
        String request = "{\"deviceType\": \"ROUTER\", \"macAddress\": \"00:11:22:33:44:55\"}";

        mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid device type. Allowed values: GATEWAY, SWITCH, ACCESS_POINT"));
    }

    private void registerDevice(DeviceType deviceType, String macAddress, String uplinkMacAddress) throws Exception {
        RegisterDeviceRequest request = new RegisterDeviceRequest(deviceType, macAddress, uplinkMacAddress);
        mockMvc.perform(post("/api/devices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));
    }
}
