-- Azure SQL / SQL Server
CREATE TABLE pharmacies (
    id      INT IDENTITY PRIMARY KEY,
    name    NVARCHAR(200) NOT NULL,
    address NVARCHAR(300),
    lat     FLOAT NOT NULL,
    lon     FLOAT NOT NULL
);

CREATE TABLE medications (
    id   INT IDENTITY PRIMARY KEY,
    name NVARCHAR(200) NOT NULL UNIQUE
);

CREATE TABLE stock (
    pharmacy_id   INT NOT NULL REFERENCES pharmacies(id),
    medication_id INT NOT NULL REFERENCES medications(id),
    quantity      INT NOT NULL CHECK (quantity >= 0),
    PRIMARY KEY (pharmacy_id, medication_id)
);

CREATE TABLE requests (
    id            INT IDENTITY PRIMARY KEY,
    email         NVARCHAR(254) NOT NULL,
    medication_id INT NOT NULL REFERENCES medications(id),
    notified      BIT NOT NULL DEFAULT 0
);
