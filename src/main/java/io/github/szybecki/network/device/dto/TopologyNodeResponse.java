package io.github.szybecki.network.device.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import io.github.szybecki.network.device.model.Device;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TopologyNodeResponse {
    private String macAddress;
    private List<TopologyNodeResponse> children;

    public static TopologyNodeResponse from(Device device) {
        List<TopologyNodeResponse> children = device.getChildren()
                .stream()
                .map(TopologyNodeResponse::from)
                .toList();

        return new TopologyNodeResponse(device.getMacAddress(), children);
    }
}
