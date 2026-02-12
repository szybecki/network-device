-- Sample network topology with gateways, switches, and access points

-- Gateways (root devices)
INSERT INTO device (device_type, mac_address, uplink_mac_address) VALUES
('GATEWAY', 'AA:BB:CC:DD:EE:01', NULL),
('GATEWAY', 'AA:BB:CC:DD:EE:02', NULL);

-- Switches connected to gateways
INSERT INTO device (device_type, mac_address, uplink_mac_address) VALUES
('SWITCH', 'AA:BB:CC:DD:EE:11', 'AA:BB:CC:DD:EE:01'),
('SWITCH', 'AA:BB:CC:DD:EE:12', 'AA:BB:CC:DD:EE:01'),
('SWITCH', 'AA:BB:CC:DD:EE:13', 'AA:BB:CC:DD:EE:02');

-- Access points connected to switches
INSERT INTO device (device_type, mac_address, uplink_mac_address) VALUES
('ACCESS_POINT', 'AA:BB:CC:DD:EE:21', 'AA:BB:CC:DD:EE:11'),
('ACCESS_POINT', 'AA:BB:CC:DD:EE:22', 'AA:BB:CC:DD:EE:11'),
('ACCESS_POINT', 'AA:BB:CC:DD:EE:23', 'AA:BB:CC:DD:EE:12'),
('ACCESS_POINT', 'AA:BB:CC:DD:EE:24', 'AA:BB:CC:DD:EE:13');

-- Additional switches in cascade
INSERT INTO device (device_type, mac_address, uplink_mac_address) VALUES
('SWITCH', 'AA:BB:CC:DD:EE:14', 'AA:BB:CC:DD:EE:11');

-- Access points connected to cascaded switch
INSERT INTO device (device_type, mac_address, uplink_mac_address) VALUES
('ACCESS_POINT', 'AA:BB:CC:DD:EE:25', 'AA:BB:CC:DD:EE:14'),
('ACCESS_POINT', 'AA:BB:CC:DD:EE:26', 'AA:BB:CC:DD:EE:14');
