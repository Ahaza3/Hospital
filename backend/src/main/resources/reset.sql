-- Reset and reseed database using MySQL client.
-- Usage (mysql CLI): source reset.sql

SET NAMES utf8mb4;
DROP DATABASE IF EXISTS homework;
CREATE DATABASE homework CHARACTER SET utf8mb4;
USE homework;
SOURCE schema.sql;
SOURCE data.sql;
