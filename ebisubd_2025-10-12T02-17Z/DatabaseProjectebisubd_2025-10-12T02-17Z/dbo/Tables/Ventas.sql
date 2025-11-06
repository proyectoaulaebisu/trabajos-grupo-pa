CREATE TABLE [dbo].[Ventas] (
    [VentaId]    BIGINT          IDENTITY (1, 1) NOT NULL,
    [Cliente_Id] BIGINT          NULL,
    [FechaVenta] DATE            NOT NULL,
    [Total]      DECIMAL (18, 2) NOT NULL,
    [Descuento]  DECIMAL (18, 2) DEFAULT ((0)) NULL,
    [Costo]      DECIMAL (18, 2) DEFAULT ((0)) NULL,
    [Envio]      DECIMAL (18, 2) DEFAULT ((0)) NULL,
    PRIMARY KEY CLUSTERED ([VentaId] ASC),
    FOREIGN KEY ([Cliente_Id]) REFERENCES [dbo].[Clientes] ([Id])
);


GO

