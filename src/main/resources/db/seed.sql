PRAGMA foreign_keys = ON;
BEGIN TRANSACTION;

-- Customers
INSERT OR REPLACE INTO CUSTOMER (custID, phoneNumber, firstName, lastName, email, address) VALUES
 (1, '(555) 123-4567', 'John',  'Smith',  'john.smith@email.com',  '123 Main St, Springfield, IL 62701'),
 (2, '(555) 234-5678', 'Sarah', 'Johnson','sarah.j@email.com',     '456 Oak Ave, Springfield, IL 62702'),
 (3, '(555) 345-6789', 'Mike',  'Wilson', 'mike.wilson@email.com', '789 Pine St, Springfield, IL 62703');

-- Vehicles
INSERT OR REPLACE INTO VEHICLE (vin, custID, make, model, color, year, mileage) VALUES
 ('1HGBH41JXMN109186', 1, 'Honda',  'Civic',     'Silver', 2018, 85000),
 ('4T1BF1FK5LU123456', 1, 'Toyota', 'Camry',     'White',  2020, 45000),
 ('1FTFW1ET5KFB12345', 2, 'Ford',   'F-150',     'Blue',   2019, 72000),
 ('1GCVKREC2HZ123456', 3, 'Chevy',  'Silverado', 'Black',  2017, 95000);

-- Products
INSERT INTO PRODUCT (name, quantity, supplier, category, minCount, description) VALUES
 ('Universal Muffler', 15, 'Walker Exhaust', 'Mufflers',            5, '2.5" in/out universal muffler'),
 ('Catalytic Converter', 3, 'Magnaflow',     'Catalytic Converters', 2, 'High-flow cat for Honda Civic'),
 ('Exhaust Pipe Section',25, 'Flowmaster',   'Pipes',               10, '2.25" mandrel bent section'),
 ('Resonator',            8, 'Borla',        'Resonators',           5, 'Performance resonator 18" body'),
 ('Exhaust Tip',         12, 'Generic',      'Tips',                 4, 'Stainless steel tip');

-- Work orders (examples)
INSERT INTO WORKORDER (custID, vin, description, creationDate, completed) VALUES
 (1, '1HGBH41JXMN109186', 'Muffler Replacement', '2024-09-14', 0),
 (1, '4T1BF1FK5LU123456', 'Exhaust Inspection',  '2024-08-19', 0),
 (2, '1FTFW1ET5KFB12345', 'Catalytic Converter', '2024-09-19', 0);

-- Items
INSERT INTO WORKORDERITEM (orderID, lineNo, prodID, quantity) VALUES
 (1, 1, 1, 1),  -- Universal Muffler x1
 (2, 1, 3, 1),  -- Pipe section x1
 (3, 1, 2, 1);  -- Catalytic Converter x1

COMMIT;
