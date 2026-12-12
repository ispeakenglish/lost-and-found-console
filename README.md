# Lost and Found Console

A Java 17 terminal application for recording lost and found reports. It connects to MySQL through JDBC; XAMPP's MariaDB server works.

## Features

- Add a lost or found item report
- View open reports
- Search reports by item name
- Mark a report as resolved

## Requirements

- Java 17 or newer
- MySQL running locally (XAMPP is supported)
- Internet access on the first run so Maven Wrapper can download Maven and the JDBC driver

## Run on Windows

1. Start MySQL in XAMPP.
2. In phpMyAdmin's SQL tab, run:

       CREATE DATABASE lost_and_found;

3. Open a terminal in this folder and run:

       .\run.bat

The app creates the items table when it first connects. The default XAMPP login is root with a blank password. Set MYSQL_USER, MYSQL_PASSWORD, or MYSQL_URL in the terminal first if your setup uses different connection details.
