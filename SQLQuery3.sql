USE DB_Gestion;
GO
CREATE USER [Ángel] FOR LOGIN [Ángel];
GO
ALTER ROLE db_owner ADD MEMBER [Ángel];
GO