
-- =========================
-- VISTAS PARA KPIs COMPLEJOS
-- =========================

-- Vista: Primera interacción del cliente (para KPI de tiempo hasta primera compra)
CREATE VIEW vw_Cliente_Primera_Interaccion AS
SELECT 
    c.Cliente_Id,
    MIN(cp.FechaRegistro) AS Primera_Fecha_Carrito,
    MIN(v.FechaVenta) AS Primera_Fecha_Venta,
    CASE 
        WHEN MIN(v.FechaVenta) IS NOT NULL AND MIN(cp.FechaRegistro) IS NOT NULL
        THEN DATEDIFF(DAY, MIN(cp.FechaRegistro), MIN(v.FechaVenta))
        ELSE NULL
    END AS Dias_Hasta_Primera_Compra
FROM dbo.Carrito c
LEFT JOIN dbo.CarritoProducto cp ON c.Id = cp.Carrito_Id
LEFT JOIN dbo.Ventas v ON c.Cliente_Id = v.Cliente_Id
WHERE c.Cliente_Id IS NOT NULL
GROUP BY c.Cliente_Id;

GO

