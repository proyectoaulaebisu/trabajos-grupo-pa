CREATE TABLE [dbo].[Opiniones] (
    [OpinionID]       BIGINT         IDENTITY (1, 1) NOT NULL,
    [Cliente_Id]      BIGINT         NULL,
    [Producto_Codigo] BIGINT         NULL,
    [Fecha]           DATE           DEFAULT (getdate()) NOT NULL,
    [Valoracion]      INT            NULL,
    [Comentario]      NVARCHAR (500) NULL,
    PRIMARY KEY CLUSTERED ([OpinionID] ASC),
    CHECK ([Valoracion]>=(1) AND [Valoracion]<=(5)),
    FOREIGN KEY ([Cliente_Id]) REFERENCES [dbo].[Clientes] ([Id]),
    FOREIGN KEY ([Producto_Codigo]) REFERENCES [dbo].[Productos] ([Codigo])
);


GO

