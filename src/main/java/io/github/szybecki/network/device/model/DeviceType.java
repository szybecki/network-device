package io.github.szybecki.network.device.model;

import lombok.Getter;

/**
 * Order matters for sorting: GATEWAY > SWITCH > ACCESS_POINT
 */
@Getter
public enum DeviceType {
    GATEWAY(1),
    SWITCH(2),
    ACCESS_POINT(3);

    private final int priority;

    DeviceType(int priority) {
        this.priority = priority;
    }
}
