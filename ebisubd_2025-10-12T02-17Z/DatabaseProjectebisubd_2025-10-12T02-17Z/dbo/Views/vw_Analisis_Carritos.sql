
-- Vista: Análisis de carritos (para KPIs de comportamiento de carrito)
CREATE VIEW vw_Analisis_Carritos AS
SELECT 
    c.Cliente_Id,
    COUNT(DISTINCT c.Id) AS Total_Carritos,
    AVG(c.CostoCarrito) AS Valor_Medio_Carrito,
    AVG(CAST(lineas.Numero_Lineas AS FLOAT)) AS Promedio_Lineas_Carrito,
    AVG(CAST(lineas.Items_Total AS FLOAT)) AS Promedio_Items_Carrito,
    SUM(CASE WHEN lineas.Numero_Lineas = 0 THEN 1 ELSE 0 END) AS Carritos_Vacios,
    SUM(CASE WHEN lineas.Numero_Lineas > 0 THEN 1 ELSE 0 END) AS Carritos_Con_Items
FROM dbo.Carrito c
LEFT JOIN (
    SELECT 
        cp.Carrito_Id,
        COUNT(*) AS Numero_Lineas,
        SUM(cp.Cantidad) AS Items_Total
    FROM dbo.CarritoProducto cp
    GROUP BY cp.Carrito_Id
) lineas ON c.Id = lineas.Carrito_Id
WHERE c.Cliente_Id IS NOT NULL
GROUP BY c.Cliente_Id;

GO

