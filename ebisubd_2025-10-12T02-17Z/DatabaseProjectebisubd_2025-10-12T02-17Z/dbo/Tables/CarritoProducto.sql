CREATE TABLE [dbo].[CarritoProducto] (
    [Id]              BIGINT IDENTITY (1, 1) NOT NULL,
    [Carrito_Id]      BIGINT NULL,
    [Producto_Codigo] BIGINT NULL,
    [Cantidad]        INT    NOT NULL,
    PRIMARY KEY CLUSTERED ([Id] ASC),
    FOREIGN KEY ([Carrito_Id]) REFERENCES [dbo].[Carrito] ([Id]),
    FOREIGN KEY ([Producto_Codigo]) REFERENCES [dbo].[Productos] ([Codigo])
);


GO

