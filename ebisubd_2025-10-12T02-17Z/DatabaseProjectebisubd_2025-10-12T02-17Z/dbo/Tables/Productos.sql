CREATE TABLE [dbo].[Productos] (
    [Codigo]    BIGINT          IDENTITY (1, 1) NOT NULL,
    [Nombre]    NVARCHAR (200)  NOT NULL,
    [Categoria] NVARCHAR (100)  NULL,
    [Precio]    DECIMAL (18, 2) NOT NULL,
    [Costo]     DECIMAL (18, 2) NOT NULL,
    [Stock]     INT             NOT NULL,
    PRIMARY KEY CLUSTERED ([Codigo] ASC)
);


GO

