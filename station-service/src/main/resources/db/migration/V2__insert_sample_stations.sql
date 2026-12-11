-- V2: Sample stations for development and demos.
--
-- NOTE: This data is FICTIONAL. Station names, addresses, prices and statuses do not describe
-- any real charging operator or location. Coordinates are only approximate city-district
-- positions so that the stations can be shown on a map. See station-service/README.md.

INSERT INTO station (name, city, address, latitude, longitude) VALUES
    ('Sample Station Kadikoy',     'Istanbul', 'Sample Street 1, Kadikoy',        40.990200, 29.029100),
    ('Sample Station Besiktas',    'Istanbul', 'Sample Avenue 12, Besiktas',      41.042900, 29.007600),
    ('Sample Station Atasehir',    'Istanbul', 'Sample Boulevard 5, Atasehir',    40.992300, 29.124400),
    ('Sample Station Cankaya',     'Ankara',   'Sample Street 7, Cankaya',        39.917900, 32.862700),
    ('Sample Station Eskisehir Rd','Ankara',   'Sample Highway Km 9, Cankaya',    39.889100, 32.778000),
    ('Sample Station Alsancak',    'Izmir',    'Sample Quay 3, Konak',            38.437500, 27.142800),
    ('Sample Station Bornova',     'Izmir',    'Sample Campus Road 21, Bornova',  38.466900, 27.218200),
    ('Sample Station Nilufer',     'Bursa',    'Sample Square 2, Nilufer',        40.214300, 28.983300);

INSERT INTO charging_point (station_id, label, connector_type, power_kw, status, price_per_kwh)
SELECT s.id, p.label, p.connector_type, p.power_kw, p.status, p.price_per_kwh
FROM (VALUES
    ('Sample Station Kadikoy',      'A1', 'TYPE2',   22.00,  'AVAILABLE',      8.50),
    ('Sample Station Kadikoy',      'A2', 'TYPE2',   22.00,  'OCCUPIED',       8.50),
    ('Sample Station Kadikoy',      'B1', 'CCS',     120.00, 'AVAILABLE',      12.90),
    ('Sample Station Besiktas',     'A1', 'CCS',     180.00, 'OCCUPIED',       13.50),
    ('Sample Station Besiktas',     'A2', 'CHADEMO', 50.00,  'OUT_OF_SERVICE', 11.00),
    ('Sample Station Atasehir',     'A1', 'TYPE2',   11.00,  'AVAILABLE',      7.90),
    ('Sample Station Atasehir',     'A2', 'TYPE2',   11.00,  'AVAILABLE',      7.90),
    ('Sample Station Atasehir',     'B1', 'CCS',     60.00,  'RESERVED',       11.50),
    ('Sample Station Cankaya',      'A1', 'TYPE2',   22.00,  'AVAILABLE',      8.20),
    ('Sample Station Cankaya',      'B1', 'CHADEMO', 50.00,  'AVAILABLE',      10.80),
    ('Sample Station Eskisehir Rd', 'A1', 'CCS',     150.00, 'OCCUPIED',       12.70),
    ('Sample Station Eskisehir Rd', 'A2', 'CCS',     150.00, 'OCCUPIED',       12.70),
    ('Sample Station Alsancak',     'A1', 'TYPE2',   22.00,  'AVAILABLE',      8.40),
    ('Sample Station Alsancak',     'B1', 'CCS',     90.00,  'AVAILABLE',      12.20),
    ('Sample Station Bornova',      'A1', 'TYPE2',   7.40,   'OUT_OF_SERVICE', 7.50),
    ('Sample Station Nilufer',      'A1', 'CCS',     120.00, 'AVAILABLE',      12.40),
    ('Sample Station Nilufer',      'A2', 'CHADEMO', 50.00,  'RESERVED',       10.90)
) AS p (station_name, label, connector_type, power_kw, status, price_per_kwh)
JOIN station s ON s.name = p.station_name;
