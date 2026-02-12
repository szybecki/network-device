package io.github.szybecki.network.device.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import io.github.szybecki.network.device.model.Device;
import io.github.szybecki.network.device.model.DeviceType;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeviceResponse {
    private DeviceType deviceType;
    private String macAddress;

    public static DeviceResponse from(Device device) {
        return new DeviceResponse(device.getDeviceType(), device.getMacAddress());
    }
}
