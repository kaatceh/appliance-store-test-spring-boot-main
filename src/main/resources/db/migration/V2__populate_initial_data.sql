INSERT INTO manufacturer (id, name) VALUES (1, 'Samsung');
INSERT INTO manufacturer (id, name) VALUES (2, 'Dell');
INSERT INTO manufacturer (id, name) VALUES (3, 'HP');
INSERT INTO manufacturer (id, name) VALUES (4, 'Apple');
INSERT INTO manufacturer (id, name) VALUES (5, 'Lenovo');
INSERT INTO manufacturer (id, name) VALUES (6, 'Acer');
INSERT INTO manufacturer (id, name) VALUES (7, 'AMD');
INSERT INTO manufacturer (id, name) VALUES (8, 'Sony');
INSERT INTO manufacturer (id, name) VALUES (9, 'LG');
INSERT INTO manufacturer (id, name) VALUES (10, 'Bosch');
INSERT INTO manufacturer (id, name) VALUES (11, 'Philips');
INSERT INTO manufacturer (id, name) VALUES (12, 'Dyson');

INSERT INTO client (id, name, email, password, card) VALUES (1, 'Mercury', 'mercury@gmail.com', '111', '5326-1111');
INSERT INTO client (id, name, email, password, card) VALUES (2, 'Venus', 'venus@gmail.com', '222', '5326-2222');
INSERT INTO client (id, name, email, password, card) VALUES (3, 'Earth', 'earth@gmail.com', '333', '5326-3333');
INSERT INTO client (id, name, email, password, card) VALUES (4, 'Mars', 'IamGod@gmail.com', '444', '5326-4444');
INSERT INTO client (id, name, email, password, card) VALUES (5, 'Jupiter', 'jupiter@gmail.com', '55555', '5326-5555');
INSERT INTO client (id, name, email, password, card) VALUES (6, 'Saturn', 'saturn@gmail.com', '666', '5326-6666');
INSERT INTO client (id, name, email, password, card) VALUES (7, 'Uranus', 'uranus@gmail.com', '777', '5326-7777');
INSERT INTO client (id, name, email, password, card) VALUES (8, 'Neptune', 'neptune@gmail.com', '888', '5326-8888');
INSERT INTO client (id, name, email, password, card) VALUES (9, 'Pluto', 'pluto@gmail.com', '999', '5326-9999');
INSERT INTO client (id, name, email, password, card) VALUES (10, 'Ceres', 'ceres@gmail.com', '1010', '5326-1010');
INSERT INTO client (id, name, email, password, card) VALUES (11, 'EuropaMoon', 'europamoon@gmail.com', '1212', '5326-1212');
INSERT INTO client (id, name, email, password, card) VALUES (12, 'TitanClient', 'titanclient@gmail.com', '1313', '5326-1313');

INSERT INTO employee (id, name, email, password, department) VALUES (1, 'Phobos', 'phobos@gmail.com', '111', 'salle');
INSERT INTO employee (id, name, email, password, department) VALUES (2, 'Moon', 'moon@gmail.com', '222', 'salle');
INSERT INTO employee (id, name, email, password, department) VALUES (3, 'Deimos', 'deimos@gmail.com', '333', 'security');
INSERT INTO employee (id, name, email, password, department) VALUES (4, 'Europa', 'europa@gmail.com', '444', 'security');
INSERT INTO employee (id, name, email, password, department) VALUES (5, 'Orion', 'orion@gmail.com', '555', 'salle');
INSERT INTO employee (id, name, email, password, department) VALUES (6, 'Sirius', 'sirius@gmail.com', '666', 'support');
INSERT INTO employee (id, name, email, password, department) VALUES (7, 'Vega', 'vega@gmail.com', '777', 'logistics');

INSERT INTO appliance (id, name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    VALUES (1, 'Claw', 'BIG', 'CL-100', 1, 'ACCUMULATOR', 'High-torque motor, auto mode', 'Smart robotic floor cleaner', 600, 1.01);
INSERT INTO appliance (id, name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    VALUES (2, 'Bane', 'SMALL', 'BN-220', 3, 'AC110', 'Dual voltage, compact body', 'Compact kitchen multi-cooker', 2200, 2.01);
INSERT INTO appliance (id, name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    VALUES (3, 'Ecu', 'SMALL', 'EC-80', 2, 'ACCUMULATOR', 'Low-noise drive, fast charge', 'Cordless handheld cleaner', 800, 3.01);
INSERT INTO appliance (id, name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    VALUES (4, 'Kang Dae', 'BIG', 'KD-360', 4, 'AC220', 'Inverter motor, eco cycle', 'High-capacity washing unit', 3600, 4.01);
INSERT INTO appliance (id, name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    VALUES (5, 'Gust', 'BIG', 'GS-65', 5, 'ACCUMULATOR', 'HEPA filter, boost airflow', 'Cordless upright air cleaner', 650, 5.01);
INSERT INTO appliance (id, name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    VALUES (6, 'Ancile', 'SMALL', 'AN-23', 6, 'AC220', 'Rapid heating, thermal cut-off', 'Electric kettle for home', 230, 6.01);
INSERT INTO appliance (id, name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    VALUES (7, 'Halo', 'BIG', 'HL-30', 7, 'ACCUMULATOR', 'Quiet night mode, smart sensors', 'Standing climate unit', 300, 7.01);

INSERT INTO appliance (id, name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    VALUES (8, 'Vortex Pro', 'BIG', 'VX-900', 1, 'AC220', 'Direct drive inverter, 1400 rpm, steam care', 'Front-load smart washing machine for daily family use', 2100, 549.99);
INSERT INTO appliance (id, name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    VALUES (9, 'Spark Go', 'SMALL', 'SP-120', 12, 'ACCUMULATOR', 'Li-ion battery, 50 min runtime, cyclone filter', 'Lightweight cordless stick vacuum for fast cleanup', 180, 299.00);
INSERT INTO appliance (id, name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    VALUES (10, 'Pulse Kettle', 'SMALL', 'PL-45', 11, 'AC220', '1.7L capacity, concealed heating element, auto shut-off', 'Stainless steel electric kettle with temperature control', 1850, 59.50);
INSERT INTO appliance (id, name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    VALUES (11, 'FrostLine', 'BIG', 'FL-700', 9, 'AC220', 'NoFrost cooling, inverter compressor, 420L volume', 'Spacious bottom-freezer refrigerator with low noise', 1900, 799.00);
INSERT INTO appliance (id, name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    VALUES (12, 'BakeMaster', 'BIG', 'BM-550', 10, 'AC220', '3D hot air convection, touch display, child lock', 'Built-in electric oven with multi-stage baking modes', 2800, 469.00);
INSERT INTO appliance (id, name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    VALUES (13, 'BrewCraft', 'SMALL', 'BC-310', 11, 'AC220', '15 bar pump, milk frother, removable tank', 'Compact espresso maker for home and office', 1450, 149.90);
INSERT INTO appliance (id, name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    VALUES (14, 'AirPure Max', 'SMALL', 'AP-240', 12, 'ACCUMULATOR', 'HEPA H13 + activated carbon, sleep mode', 'Portable air purifier for bedrooms and studios', 240, 219.00);
INSERT INTO appliance (id, name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    VALUES (15, 'HeatWave', 'BIG', 'HW-820', 8, 'AC220', 'Ceramic heating element, thermostat, tip-over protection', 'High-output room heater for quick warmth', 2400, 179.00);
INSERT INTO appliance (id, name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    VALUES (16, 'CrispAir', 'SMALL', 'CA-190', 10, 'AC110', 'Rapid hot-air circulation, 4.5L basket, non-stick', 'Oil-free air fryer for healthy everyday meals', 1500, 119.00);
INSERT INTO appliance (id, name, category, model, manufacturer_id, power_type, characteristic, description, power, price)
    VALUES (17, 'MistQuiet', 'SMALL', 'MQ-95', 9, 'ACCUMULATOR', 'Ultrasonic mist, 3L tank, 28dB silent operation', 'Compact humidifier with ambient night light', 95, 74.50);

INSERT INTO orders (id, approved, client_id, employee_id) VALUES (1, TRUE, 1, 1);
INSERT INTO orders (id, approved, client_id, employee_id) VALUES (2, FALSE, 2, 1);
INSERT INTO orders (id, approved, client_id, employee_id) VALUES (3, TRUE, 3, 2);
INSERT INTO orders (id, approved, client_id, employee_id) VALUES (4, FALSE, 9, 5);

INSERT INTO order_row (id, number, amount, appliance_id, order_id) VALUES (1, 1, 549.99, 8, 1);
INSERT INTO order_row (id, number, amount, appliance_id, order_id) VALUES (2, 2, 119.00, 10, 1);
INSERT INTO order_row (id, number, amount, appliance_id, order_id) VALUES (3, 1, 299.00, 9, 2);
INSERT INTO order_row (id, number, amount, appliance_id, order_id) VALUES (4, 1, 799.00, 11, 3);
INSERT INTO order_row (id, number, amount, appliance_id, order_id) VALUES (5, 2, 299.80, 13, 3);
INSERT INTO order_row (id, number, amount, appliance_id, order_id) VALUES (6, 1, 219.00, 14, 4);