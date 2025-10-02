--dtbse
USE moviresssss;


IF OBJECT_ID('SeatAllocations', 'U') IS NOT NULL DROP TABLE SeatAllocations;
IF OBJECT_ID('Seats', 'U') IS NOT NULL DROP TABLE Seats;
IF OBJECT_ID('Halls', 'U') IS NOT NULL DROP TABLE Halls;

CREATE TABLE Halls (
                       hall_id INT IDENTITY(1,1) PRIMARY KEY,
                       name VARCHAR(255) NOT NULL UNIQUE,
                       capacity INT NOT NULL CHECK (capacity > 0),
                       type VARCHAR(50) NOT NULL CHECK (type IN ('balcony', 'normal')),
                       created_date DATETIME DEFAULT GETDATE()
);

CREATE TABLE Seats (
                       seat_id INT IDENTITY(1,1) PRIMARY KEY,
                       hall_id INT NOT NULL,
                       seat_number VARCHAR(20) NOT NULL,
                       type VARCHAR(50) NOT NULL CHECK (type IN ('Normal', 'Couple')),
                       category VARCHAR(50) NOT NULL CHECK (category IN ('box', 'standard')),
                       layout VARCHAR(50) NOT NULL CHECK (layout IN ('front', 'middle', 'back', 'balcony')),
                       status VARCHAR(20) NOT NULL DEFAULT 'available' CHECK (status IN ('available', 'booked', 'blocked')),
                       row_number INT NOT NULL CHECK (row_number >= 0),
                       column_number INT NOT NULL CHECK (column_number >= 0),
                       price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
                       created_date DATETIME DEFAULT GETDATE(),
                       CONSTRAINT FK_Seats_Hall FOREIGN KEY (hall_id) REFERENCES Halls(hall_id) ON DELETE CASCADE
);

CREATE TABLE SeatAllocations (
                                 id INT IDENTITY(1,1) PRIMARY KEY,
                                 seat_id INT NOT NULL,
                                 showtime_id INT NOT NULL,
                                 status VARCHAR(20) NOT NULL DEFAULT 'available' CHECK (status IN ('available', 'booked', 'blocked')),
                                 created_date DATETIME DEFAULT GETDATE(),
                                 CONSTRAINT FK_Allocations_Seat FOREIGN KEY (seat_id) REFERENCES Seats(seat_id) ON DELETE CASCADE
);


INSERT INTO Halls (name, capacity, type) VALUES
                                             ('Main Hall', 200, 'balcony');

--bx
INSERT INTO Seats (hall_id, seat_number, type, category, layout, row_number, column_number, price)
VALUES
    (1, 'BX1', 'Normal', 'box', 'box', 0, 1, 25.00),
    (1, 'BX2', 'Couple', 'box', 'box', 0, 2, 25.00),
    (1, 'BX3', 'Normal', 'box', 'box', 0, 3, 25.00),
    (1, 'BX4', 'Couple', 'box', 'box', 0, 4, 25.00),
    (1, 'BX5', 'Normal', 'box', 'box', 0, 5, 25.00),
    (1, 'BX6', 'Couple', 'box', 'box', 0, 6, 25.00),
    (1, 'BX7', 'Normal', 'box', 'box', 0, 7, 25.00),
    (1, 'BX8', 'Couple', 'box', 'box', 0, 8, 25.00),
    (1, 'BX9', 'Normal', 'box', 'box', 0, 9, 25.00),
    (1, 'BX10', 'Couple', 'box', 'box', 0, 10, 25.00),
    (1, 'BX11', 'Normal', 'box', 'box', 0, 11, 25.00),
    (1, 'BX12', 'Couple', 'box', 'box', 0, 12, 25.00),
    (1, 'BX13', 'Normal', 'box', 'box', 0, 13, 25.00),
    (1, 'BX14', 'Couple', 'box', 'box', 0, 14, 25.00),
    (1, 'BX15', 'Normal', 'box', 'box', 0, 15, 25.00),
    (1, 'BX16', 'Couple', 'box', 'box', 0, 16, 25.00),
    (1, 'BX17', 'Normal', 'box', 'box', 0, 17, 25.00),
    (1, 'BX18', 'Couple', 'box', 'box', 0, 18, 25.00),
    (1, 'BX19', 'Normal', 'box', 'box', 0, 19, 25.00),
    (1, 'BX20', 'Couple', 'box', 'box', 0, 20, 25.00),
    (1, 'BX21', 'Normal', 'box', 'box', 0, 21, 25.00),
    (1, 'BX22', 'Couple', 'box', 'box', 0, 22, 25.00),
    (1, 'BX23', 'Normal', 'box', 'box', 0, 23, 25.00),
    (1, 'BX24', 'Couple', 'box', 'box', 0, 24, 25.00),
    (1, 'BX25', 'Normal', 'box', 'box', 0, 25, 25.00);


--frnt
INSERT INTO Seats (hall_id, seat_number, type, category, layout, row_number, column_number, price)
VALUES
    (1, 'F1', 'Normal', 'standard', 'front', 1, 1, 18.00),
    (1, 'F2', 'Normal', 'standard', 'front', 1, 2, 18.00),
    (1, 'F3', 'Normal', 'standard', 'front', 1, 3, 18.00),
    (1, 'F4', 'Normal', 'standard', 'front', 1, 4, 18.00),
    (1, 'F5', 'Normal', 'standard', 'front', 1, 5, 18.00),
    (1, 'F6', 'Couple', 'standard', 'front', 1, 6, 18.00),
    (1, 'F7', 'Normal', 'standard', 'front', 1, 7, 18.00),
    (1, 'F8', 'Normal', 'standard', 'front', 1, 8, 18.00),
    (1, 'F9', 'Normal', 'standard', 'front', 1, 9, 18.00),
    (1, 'F10', 'Normal', 'standard', 'front', 1, 10, 18.00),
    (1, 'F11', 'Normal', 'standard', 'front', 2, 1, 18.00),
    (1, 'F12', 'Normal', 'standard', 'front', 2, 2, 18.00),
    (1, 'F13', 'Normal', 'standard', 'front', 2, 3, 18.00),
    (1, 'F14', 'Normal', 'standard', 'front', 2, 4, 18.00),
    (1, 'F15', 'Couple', 'standard', 'front', 2, 5, 18.00),
    (1, 'F16', 'Normal', 'standard', 'front', 2, 6, 18.00),
    (1, 'F17', 'Normal', 'standard', 'front', 2, 7, 18.00),
    (1, 'F18', 'Normal', 'standard', 'front', 2, 8, 18.00),
    (1, 'F19', 'Normal', 'standard', 'front', 2, 9, 18.00),
    (1, 'F20', 'Normal', 'standard', 'front', 2, 10, 18.00),
    (1, 'F21', 'Normal', 'standard', 'front', 3, 1, 18.00),
    (1, 'F22', 'Normal', 'standard', 'front', 3, 2, 18.00),
    (1, 'F23', 'Couple', 'standard', 'front', 3, 3, 18.00),
    (1, 'F24', 'Normal', 'standard', 'front', 3, 4, 18.00),
    (1, 'F25', 'Normal', 'standard', 'front', 3, 5, 18.00);


--mid
INSERT INTO Seats (hall_id, seat_number, type, category, layout, row_number, column_number, price)
VALUES
    (1, 'M1', 'Normal', 'standard', 'middle', 4, 1, 15.00),
    (1, 'M2', 'Normal', 'standard', 'middle', 4, 2, 15.00),
    (1, 'M3', 'Normal', 'standard', 'middle', 4, 3, 15.00),
    (1, 'M4', 'Normal', 'standard', 'middle', 4, 4, 15.00),
    (1, 'M5', 'Couple', 'standard', 'middle', 4, 5, 15.00),
    (1, 'M6', 'Normal', 'standard', 'middle', 4, 6, 15.00),
    (1, 'M7', 'Normal', 'standard', 'middle', 4, 7, 15.00),
    (1, 'M8', 'Normal', 'standard', 'middle', 4, 8, 15.00),
    (1, 'M9', 'Normal', 'standard', 'middle', 4, 9, 15.00),
    (1, 'M10', 'Normal', 'standard', 'middle', 4, 10, 15.00),
    (1, 'M11', 'Normal', 'standard', 'middle', 5, 1, 15.00),
    (1, 'M12', 'Normal', 'standard', 'middle', 5, 2, 15.00),
    (1, 'M13', 'Normal', 'standard', 'middle', 5, 3, 15.00),
    (1, 'M14', 'Couple', 'standard', 'middle', 5, 4, 15.00),
    (1, 'M15', 'Normal', 'standard', 'middle', 5, 5, 15.00),
    (1, 'M16', 'Normal', 'standard', 'middle', 5, 6, 15.00),
    (1, 'M17', 'Normal', 'standard', 'middle', 5, 7, 15.00),
    (1, 'M18', 'Normal', 'standard', 'middle', 5, 8, 15.00),
    (1, 'M19', 'Normal', 'standard', 'middle', 5, 9, 15.00),
    (1, 'M20', 'Normal', 'standard', 'middle', 5, 10, 15.00),
    (1, 'M21', 'Normal', 'standard', 'middle', 6, 1, 15.00),
    (1, 'M22', 'Couple', 'standard', 'middle', 6, 2, 15.00),
    (1, 'M23', 'Normal', 'standard', 'middle', 6, 3, 15.00),
    (1, 'M24', 'Normal', 'standard', 'middle', 6, 4, 15.00),
    (1, 'M25', 'Normal', 'standard', 'middle', 6, 5, 15.00);


--back
INSERT INTO Seats (hall_id, seat_number, type, category, layout, row_number, column_number, price)
VALUES
    (1, 'B1', 'Normal', 'standard', 'back', 7, 1, 12.00),
    (1, 'B2', 'Normal', 'standard', 'back', 7, 2, 12.00),
    (1, 'B3', 'Couple', 'standard', 'back', 7, 3, 12.00),
    (1, 'B4', 'Normal', 'standard', 'back', 7, 4, 12.00),
    (1, 'B5', 'Normal', 'standard', 'back', 7, 5, 12.00),
    (1, 'B6', 'Normal', 'standard', 'back', 7, 6, 12.00),
    (1, 'B7', 'Normal', 'standard', 'back', 7, 7, 12.00),
    (1, 'B8', 'Normal', 'standard', 'back', 7, 8, 12.00),
    (1, 'B9', 'Couple', 'standard', 'back', 7, 9, 12.00),
    (1, 'B10', 'Normal', 'standard', 'back', 7, 10, 12.00),
    (1, 'B11', 'Normal', 'standard', 'back', 8, 1, 12.00),
    (1, 'B12', 'Normal', 'standard', 'back', 8, 2, 12.00),
    (1, 'B13', 'Normal', 'standard', 'back', 8, 3, 12.00),
    (1, 'B14', 'Normal', 'standard', 'back', 8, 4, 12.00),
    (1, 'B15', 'Couple', 'standard', 'back', 8, 5, 12.00),
    (1, 'B16', 'Normal', 'standard', 'back', 8, 6, 12.00),
    (1, 'B17', 'Normal', 'standard', 'back', 8, 7, 12.00),
    (1, 'B18', 'Normal', 'standard', 'back', 8, 8, 12.00),
    (1, 'B19', 'Normal', 'standard', 'back', 8, 9, 12.00),
    (1, 'B20', 'Couple', 'standard', 'back', 8, 10, 12.00),
    (1, 'B21', 'Normal', 'standard', 'back', 9, 1, 12.00),
    (1, 'B22', 'Normal', 'standard', 'back', 9, 2, 12.00),
    (1, 'B23', 'Normal', 'standard', 'back', 9, 3, 12.00),
    (1, 'B24', 'Couple', 'standard', 'back', 9, 4, 12.00),
    (1, 'B25', 'Normal', 'standard', 'back', 9, 5, 12.00);


--bal
INSERT INTO Seats (hall_id, seat_number, type, category, layout, row_number, column_number, price)
VALUES
    (1, 'BL1', 'Normal', 'standard', 'balcony', 10, 1, 22.00),
    (1, 'BL2', 'Normal', 'standard', 'balcony', 10, 2, 22.00),
    (1, 'BL3', 'Couple', 'standard', 'balcony', 10, 3, 22.00),
    (1, 'BL4', 'Normal', 'standard', 'balcony', 10, 4, 22.00),
    (1, 'BL5', 'Normal', 'standard', 'balcony', 10, 5, 22.00),
    (1, 'BL6', 'Normal', 'standard', 'balcony', 10, 6, 22.00),
    (1, 'BL7', 'Normal', 'standard', 'balcony', 10, 7, 22.00),
    (1, 'BL8', 'Couple', 'standard', 'balcony', 10, 8, 22.00),
    (1, 'BL9', 'Normal', 'standard', 'balcony', 10, 9, 22.00),
    (1, 'BL10', 'Normal', 'standard', 'balcony', 10, 10, 22.00),
    (1, 'BL11', 'Normal', 'standard', 'balcony', 11, 1, 22.00),
    (1, 'BL12', 'Normal', 'standard', 'balcony', 11, 2, 22.00),
    (1, 'BL13', 'Couple', 'standard', 'balcony', 11, 3, 22.00),
    (1, 'BL14', 'Normal', 'standard', 'balcony', 11, 4, 22.00),
    (1, 'BL15', 'Normal', 'standard', 'balcony', 11, 5, 22.00),
    (1, 'BL16', 'Normal', 'standard', 'balcony', 11, 6, 22.00),
    (1, 'BL17', 'Normal', 'standard', 'balcony', 11, 7, 22.00),
    (1, 'BL18', 'Couple', 'standard', 'balcony', 11, 8, 22.00),
    (1, 'BL19', 'Normal', 'standard', 'balcony', 11, 9, 22.00),
    (1, 'BL20', 'Normal', 'standard', 'balcony', 11, 10, 22.00),
    (1, 'BL21', 'Normal', 'standard', 'balcony', 12, 1, 22.00),
    (1, 'BL22', 'Couple', 'standard', 'balcony', 12, 2, 22.00),
    (1, 'BL23', 'Normal', 'standard', 'balcony', 12, 3, 22.00),
    (1, 'BL24', 'Normal', 'standard', 'balcony', 12, 4, 22.00),
    (1, 'BL25', 'Normal', 'standard', 'balcony', 12, 5, 22.00);

-- Insert some sample seat allocations for testing
INSERT INTO SeatAllocations (seat_id, showtime_id, status) VALUES
                                                               (1, 1, 'available'),
                                                               (2, 1, 'available'),
                                                               (3, 1, 'available'),
                                                               (26, 1, 'available'),
                                                               (27, 1, 'available'),
                                                               (51, 1, 'available'),
                                                               (52, 1, 'available'),
                                                               (76, 1, 'available'),
                                                               (77, 1, 'available');

-- create indexes
CREATE INDEX IX_Seats_HallId ON Seats(hall_id);
CREATE INDEX IX_Seats_Status ON Seats(status);
CREATE INDEX IX_SeatAllocations_SeatId ON SeatAllocations(seat_id);
CREATE INDEX IX_SeatAllocations_ShowtimeId ON SeatAllocations(showtime_id);

-- Strengthen data integrity
ALTER TABLE Seats
  ADD CONSTRAINT UQ_Seats_Hall_SeatNumber UNIQUE (hall_id, seat_number);

ALTER TABLE Seats
  ADD CONSTRAINT UQ_Seats_Hall_RowCol UNIQUE (hall_id, row_number, column_number);

ALTER TABLE SeatAllocations
  ADD CONSTRAINT UQ_SeatAlloc_Seat_Showtime UNIQUE (seat_id, showtime_id);

-- Helpful composite indexes for common queries
CREATE INDEX IX_Seats_Hall_Category_Layout ON Seats(hall_id, category, layout);
CREATE INDEX IX_Seats_Hall_Layout_Status ON Seats(hall_id, layout, status);
CREATE INDEX IX_SeatAllocations_Showtime_Status ON SeatAllocations(showtime_id, status);

GO

-- reset
IF OBJECT_ID('dbo.sp_ResetShowtimeAllocations', 'P') IS NOT NULL
  DROP PROCEDURE dbo.sp_ResetShowtimeAllocations;
GO
CREATE PROCEDURE dbo.sp_ResetShowtimeAllocations
  @ShowtimeId INT
AS
BEGIN
  SET NOCOUNT ON;
  UPDATE SeatAllocations
    SET status = 'available'
  WHERE showtime_id = @ShowtimeId;
END
GO

-- count
SELECT 'Halls' as Table_Name, COUNT(*) as Count FROM Halls
UNION ALL
SELECT 'Seats', COUNT(*) FROM Seats
UNION ALL
SELECT 'SeatAllocations', COUNT(*) FROM SeatAllocations;