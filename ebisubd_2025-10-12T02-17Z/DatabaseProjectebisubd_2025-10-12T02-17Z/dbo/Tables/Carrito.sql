CREATE TABLE [dbo].[Carrito] (
    [Id]            BIGINT        IDENTITY (1, 1) NOT NULL,
    [Cliente_Id]    BIGINT        NULL,
    [FechaCreacion] DATE          DEFAULT (getdate()) NOT NULL,
    [Estado]        NVARCHAR (50) NOT NULL,
    PRIMARY KEY CLUSTERED ([Id] ASC),
    FOREIGN KEY ([Cliente_Id]) REFERENCES [dbo].[Clientes] ([Id])
);


GO

