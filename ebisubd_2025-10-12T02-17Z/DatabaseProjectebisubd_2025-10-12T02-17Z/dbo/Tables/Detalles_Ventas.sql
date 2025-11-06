CREATE TABLE [dbo].[Detalles_Ventas] (
    [Id]              BIGINT          IDENTITY (1, 1) NOT NULL,
    [VentaId]         BIGINT          NULL,
    [Producto_Codigo] BIGINT          NULL,
    [Cantidad]        INT             NOT NULL,
    [PrecioUnitario]  DECIMAL (18, 2) NOT NULL,
    [Subtotal]        AS              ([Cantidad]*[PrecioUnitario]) PERSISTED,
    PRIMARY KEY CLUSTERED ([Id] ASC),
    FOREIGN KEY ([Producto_Codigo]) REFERENCES [dbo].[Productos] ([Codigo]),
    FOREIGN KEY ([VentaId]) REFERENCES [dbo].[Ventas] ([VentaId])
);


GO

