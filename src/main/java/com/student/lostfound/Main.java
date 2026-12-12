package com.student.lostfound;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Scanner;

public class Main {
    private static final String DB_URL = System.getenv().getOrDefault(
            "MYSQL_URL", "jdbc:mysql://localhost:3306/lost_and_found?serverTimezone=UTC");
    private static final String DB_USER = System.getenv().getOrDefault("MYSQL_USER", "root");
    private static final String DB_PASSWORD = System.getenv().getOrDefault("MYSQL_PASSWORD", "");
    private static final Scanner INPUT = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            createTable();
            System.out.println("Connected to the Lost and Found database.");
            runMenu();
        } catch (SQLException e) {
            System.err.println("Could not connect to the database: " + e.getMessage());
        } finally {
            AbandonedConnectionCleanupThread.checkedShutdown();
        }
    }

    private static Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    private static void createTable() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS items (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                    item_name VARCHAR(150) NOT NULL,
                    description TEXT NOT NULL,
                    location VARCHAR(200) NOT NULL,
                    contact VARCHAR(200) NOT NULL,
                    date_reported DATE NOT NULL,
                    status VARCHAR(20) NOT NULL DEFAULT 'OPEN'
                )
                """;
        try (Connection connection = connect(); Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private static void runMenu() {
        while (true) {
            System.out.println("\n=== LOST AND FOUND ===");
            System.out.println("1. Report a lost or found item");
            System.out.println("2. View all open reports");
            System.out.println("3. Search reports by item name");
            System.out.println("4. Mark a report as resolved");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");
            String choice = INPUT.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> addItem();
                    case "2" -> listItems(false);
                    case "3" -> searchItems();
                    case "4" -> resolveItem();
                    case "0" -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Please enter one of the listed options.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private static void addItem() throws SQLException {
        System.out.println("\nReport a lost or found item");
        String name = ask("Item name: ");
        String description = ask("Description: ");
        String location = ask("Location: ");
        String contact = ask("Your contact details: ");
        String sql = "INSERT INTO items (item_name, description, location, contact, date_reported) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = connect(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, description);
            statement.setString(3, location);
            statement.setString(4, contact);
            statement.setDate(5, java.sql.Date.valueOf(LocalDate.now()));
            statement.executeUpdate();
        }
        System.out.println("Report saved.");
    }

    private static void listItems(boolean showAll) throws SQLException {
        String sql = "SELECT * FROM items" + (showAll ? "" : " WHERE status = 'OPEN'") + " ORDER BY id DESC";
        try (Connection connection = connect(); Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(sql)) {
            printRows(results);
        }
    }

    private static void searchItems() throws SQLException {
        String query = ask("Search item name: ");
        String sql = "SELECT * FROM items WHERE item_name LIKE ? ORDER BY id DESC";
        try (Connection connection = connect(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + query + "%");
            try (ResultSet results = statement.executeQuery()) {
                printRows(results);
            }
        }
    }

    private static void resolveItem() throws SQLException {
        listItems(true);
        String input = ask("Enter the report ID to mark resolved: ");
        int id;
        try {
            id = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("That is not a valid ID.");
            return;
        }
        String sql = "UPDATE items SET status = 'RESOLVED' WHERE id = ? AND status = 'OPEN'";
        try (Connection connection = connect(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            if (statement.executeUpdate() == 1) {
                System.out.println("Report marked resolved.");
            } else {
                System.out.println("No open report found with that ID.");
            }
        }
    }

    private static void printRows(ResultSet results) throws SQLException {
        boolean found = false;
        while (results.next()) {
            found = true;
            System.out.printf("\nID: %d | %s | %s%n", results.getInt("id"),
                    results.getString("status"), results.getString("item_name"));
            System.out.printf("  Description: %s%n  Location: %s%n  Contact: %s%n  Reported: %s%n",
                    results.getString("description"), results.getString("location"),
                    results.getString("contact"), results.getString("date_reported"));
        }
        if (!found) {
            System.out.println("No reports found.");
        }
    }

    private static String ask(String prompt) {
        System.out.print(prompt);
        return INPUT.nextLine().trim();
    }
}
