-- Sample data for a university cleaning store. Only loaded into an empty database.

INSERT INTO suppliers (name, contact_person, phone, email, address) VALUES
 ('Bidvest Hygiene Supplies', 'Lerato Mokoena', '011 555 0142', 'orders@bidvesthygiene.example', '12 Industria Rd, Johannesburg'),
 ('CleanPro Distributors', 'Pieter van Wyk', '012 555 0177', 'sales@cleanpro.example', '45 Silverton Ave, Pretoria'),
 ('Ubuhle Chemicals', 'Sipho Dlamini', '031 555 0190', 'info@ubuhle.example', '8 Umgeni Park, Durban'),
 ('Paper & Pack SA', 'Anita Naidoo', '021 555 0123', 'accounts@paperpack.example', '3 Epping Way, Cape Town');

INSERT INTO materials (name, description, unit, quantity_available, reorder_level, supplier_id) VALUES
 ('Floor detergent 5 L',        'Neutral pH floor cleaner',           'bottle', 42, 15, 1),
 ('Toilet paper 2-ply (48)',    'Case of 48 rolls',                   'case',   18, 10, 4),
 ('Hand soap refill 1 L',       'Antibacterial, for wall dispensers', 'bottle', 9,  12, 1),
 ('Bleach 5 L',                 'Sodium hypochlorite 3.5%',           'bottle', 25, 8,  3),
 ('Paper towels (24 rolls)',    'Centre-feed hand towel rolls',       'case',   7,  8,  4),
 ('Black refuse bags (250)',    '750 x 950 mm, heavy duty',           'box',    30, 10, 2),
 ('Microfibre cloths (10)',     'Colour-coded pack',                  'pack',   16, 6,  2),
 ('Mop heads',                  'Cotton kentucky mop head',           'each',   11, 5,  2),
 ('Glass cleaner 750 ml',       'Trigger spray',                      'bottle', 20, 6,  3),
 ('Disinfectant 5 L',           'Quaternary ammonium, hospital grade','bottle', 4,  6,  3),
 ('Nitrile gloves (100)',       'Medium, powder free',                'box',    14, 5,  1),
 ('Air freshener 300 ml',       'Aerosol, citrus',                    'can',    26, 8,  1);

INSERT INTO cleaners (employee_no, first_name, last_name, phone, department) VALUES
 ('CL-1001', 'Thandi',   'Nkosi',     '072 555 0101', 'Library'),
 ('CL-1002', 'Johannes', 'Botha',     '073 555 0102', 'Engineering Building'),
 ('CL-1003', 'Nomsa',    'Khumalo',   '074 555 0103', 'Student Residences'),
 ('CL-1004', 'Ahmed',    'Patel',     '076 555 0104', 'Main Hall'),
 ('CL-1005', 'Grace',    'Molefe',    '078 555 0105', 'Sports Centre'),
 ('CL-1006', 'Bongani',  'Zulu',      '079 555 0106', 'Student Residences'),
 ('CL-1007', 'Maria',    'Fernandes', '081 555 0107', 'Administration'),
 ('CL-1008', 'Kagiso',   'Mabena',    '082 555 0108', 'Library');

-- About three months of history. Seeded so every run produces the same data.
SELECT setseed(0.42);
INSERT INTO issuances (material_id, cleaner_id, quantity, issued_by, issued_at)
SELECT 1 + floor(random() * 12)::int,
       1 + floor(random() * 8)::int,
       1 + floor(random() * 4)::int,
       2,
       now() - (g || ' hours')::interval
FROM generate_series(6, 2160, 18) AS g;

INSERT INTO stock_receipts (material_id, supplier_id, quantity, received_by, received_at, reference)
SELECT m.id, m.supplier_id, 10 + (m.id % 4) * 5, 2, now() - ((m.id * 5) || ' days')::interval, 'GRN-' || (2400 + m.id)
FROM materials m;
