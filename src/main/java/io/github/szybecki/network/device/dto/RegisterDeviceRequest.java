package io.github.szybecki.network.device.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import io.github.szybecki.network.device.model.DeviceType;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterDeviceRequest {

    @NotNull(message = "Device type is required")
    private DeviceType deviceType;

    @NotNull(message = "MAC address is required")
    private String macAddress;

    private String uplinkMacAddress;
}
