IF DB_ID('quotesdb') IS NULL CREATE DATABASE quotesdb; GO
USE quotesdb; GO
IF OBJECT_ID('dbo.quotes','U')
              IS NULL BEGIN CREATE TABLE dbo.quotes(
                      id UNIQUEIDENTIFIER PRIMARY KEY,
                      brand NVARCHAR(40) NOT NULL,
                      model NVARCHAR(80) NOT NULL, [year] INT NOT NULL,
                      usage_val NVARCHAR(20) NOT NULL,
                      driver_age INT NOT NULL,
                      base_price DECIMAL(10,2) NOT NULL,
                      total DECIMAL(10,2) NOT NULL,
                      adj_year DECIMAL(10,2),
                      adj_usage DECIMAL(10,2),
                      adj_age DECIMAL(10,2),
                      adj_brand DECIMAL(10,2),
                      created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME() );
                      END GO
