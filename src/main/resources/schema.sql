-- Device table
CREATE TABLE IF NOT EXISTS device (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_type VARCHAR(20) NOT NULL,
    mac_address VARCHAR(17) NOT NULL UNIQUE,
    uplink_mac_address VARCHAR(17)
);

-- Indexes for better performance
CREATE INDEX IF NOT EXISTS idx_device_mac ON device(mac_address);
CREATE INDEX IF NOT EXISTS idx_device_uplink_mac ON device(uplink_mac_address);
CREATE INDEX IF NOT EXISTS idx_device_type ON device(device_type);
