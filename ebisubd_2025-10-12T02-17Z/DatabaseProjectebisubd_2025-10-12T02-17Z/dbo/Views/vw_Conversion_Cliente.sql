
-- Vista: Conversión por cliente (para KPI de tasa de conversión)
CREATE VIEW vw_Conversion_Cliente AS
SELECT 
    cl.Id AS Cliente_Id,
    cl.Nombre,
    CASE WHEN car.Cliente_Id IS NOT NULL THEN 1 ELSE 0 END AS Tiene_Carrito,
    CASE WHEN v.Cliente_Id IS NOT NULL THEN 1 ELSE 0 END AS Tiene_Venta,
    CASE 
        WHEN car.Cliente_Id IS NOT NULL AND v.Cliente_Id IS NOT NULL THEN 1 
        ELSE 0 
    END AS Convirtio
FROM dbo.Clientes cl
LEFT JOIN (SELECT DISTINCT Cliente_Id FROM dbo.Carrito WHERE Cliente_Id IS NOT NULL) car 
    ON cl.Id = car.Cliente_Id
LEFT JOIN (SELECT DISTINCT Cliente_Id FROM dbo.Ventas WHERE Cliente_Id IS NOT NULL) v 
    ON cl.Id = v.Cliente_Id;

GO

