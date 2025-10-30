-- Enable FK enforcement on every connection
PRAGMA foreign_keys = ON;

-- ===== TABLES =====

CREATE TABLE IF NOT EXISTS CUSTOMER (
  custID      INTEGER PRIMARY KEY AUTOINCREMENT,             -- auto-increment
  phoneNumber TEXT,
  firstName   TEXT NOT NULL,
  lastName    TEXT NOT NULL,
  email       TEXT,
  address     TEXT
);

CREATE TABLE IF NOT EXISTS VEHICLE (
  vin     TEXT PRIMARY KEY,                    -- natural PK you provide
  custID  INTEGER NOT NULL REFERENCES CUSTOMER(custID) ON DELETE CASCADE,
  make    TEXT,
  model   TEXT,
  color   TEXT,
  year    INTEGER,
  mileage INTEGER
);

CREATE TABLE IF NOT EXISTS PRODUCT (
  prodID     INTEGER PRIMARY KEY AUTOINCREMENT, -- auto-increment
  name       TEXT NOT NULL,
  quantity   INTEGER NOT NULL DEFAULT 0,
  supplier   TEXT,
  category   TEXT,
  minCount   INTEGER NOT NULL DEFAULT 0,
  description TEXT
);

CREATE TABLE IF NOT EXISTS WORKORDER (
  orderID      INTEGER PRIMARY KEY AUTOINCREMENT,
  custID       INTEGER NOT NULL REFERENCES CUSTOMER(custID),
  vin          TEXT    NOT NULL REFERENCES VEHICLE(vin),
  description  TEXT,
  creationDate TEXT    NOT NULL,               -- store ISO yyyy-MM-dd
  completed    INTEGER NOT NULL DEFAULT 0 CHECK (completed IN (0,1))
);

CREATE TABLE IF NOT EXISTS WORKORDERITEM (
  orderID  INTEGER NOT NULL REFERENCES WORKORDER(orderID) ON DELETE CASCADE,
  lineNo   INTEGER NOT NULL,
  prodID   INTEGER NOT NULL REFERENCES PRODUCT(prodID),
  quantity INTEGER NOT NULL CHECK (quantity > 0),
  PRIMARY KEY(orderID, lineNo)
);

-- ===== INDEXES =====
CREATE INDEX IF NOT EXISTS idx_vehicle_cust ON VEHICLE(custID);
CREATE INDEX IF NOT EXISTS idx_wo_cust      ON WORKORDER(custID);
CREATE INDEX IF NOT EXISTS idx_wo_vin       ON WORKORDER(vin);
CREATE INDEX IF NOT EXISTS idx_item_order   ON WORKORDERITEM(orderID);
CREATE INDEX IF NOT EXISTS idx_item_prod    ON WORKORDERITEM(prodID);
