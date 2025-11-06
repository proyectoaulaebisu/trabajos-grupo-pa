CREATE TABLE [dbo].[Clientes] (
    [Id]            BIGINT         IDENTITY (1, 1) NOT NULL,
    [Nombre]        NVARCHAR (150) NOT NULL,
    [Fecha_Nac]     DATE           NULL,
    [Telefono]      NVARCHAR (50)  NULL,
    [Email]         NVARCHAR (200) NULL,
    [Direccion]     NVARCHAR (300) NULL,
    [FechaRegistro] DATE           DEFAULT (getdate()) NOT NULL,
    PRIMARY KEY CLUSTERED ([Id] ASC)
);


GO

