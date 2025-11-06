
-- Vista: Inconsistencias de totales (para KPI de calidad de datos)
CREATE VIEW vw_Inconsistencias_Totales AS
SELECT 
    v.VentaId,
    v.Total AS Total_Venta,
    ISNULL(SUM(dv.Subtotal), 0) AS Suma_Lineas,
    ABS(v.Total - ISNULL(SUM(dv.Subtotal), 0)) AS Diferencia,
    CASE 
        WHEN ABS(v.Total - ISNULL(SUM(dv.Subtotal), 0)) > 0.01 THEN 1 
        ELSE 0 
    END AS Tiene_Inconsistencia
FROM dbo.Ventas v
LEFT JOIN dbo.Detalles_Ventas dv ON v.VentaId = dv.VentaId
GROUP BY v.VentaId, v.Total;

GO

