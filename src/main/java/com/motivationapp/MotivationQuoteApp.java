package com.motivationapp;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * ============================================================================
 * MotivationQuoteApp - Main Application Class
 * ============================================================================
 * 
 * PURPOSE:
 * This is the main entry point and coordinator for the Motivation Quote App.
 * It provides an interactive console interface for users to fetch and view
 * motivational quotes.
 * 
 * FEATURES:
 * 1. Fetch random quotes from quotable.io API
 * 2. Display quotes in a nicely formatted way
 * 3. Automatically save quotes to SQLite database
 * 4. View all previously stored quotes
 * 5. Display database statistics
 * 6. Interactive menu system
 * 7. Comprehensive error handling with user-friendly messages
 * 
 * ARCHITECTURE:
 * This app follows a three-layer architecture:
 * 
 * 1. PRESENTATION LAYER (this class):
 *    - User interface (console menus)
 *    - Display formatting
 *    - User input handling
 * 
 * 2. SERVICE LAYER (ApiService):
 *    - API communication
 *    - JSON parsing
 *    - Data transformation
 * 
 * 3. DATA LAYER (DatabaseManager):
 *    - Database operations
 *    - Data persistence
 *    - SQL queries
 * 
 * This separation makes the code:
 * - Easy to understand (each layer has clear responsibility)
 * - Easy to test (layers can be tested independently)
 * - Easy to modify (changes in one layer don't affect others)
 * - Easy to debug (problems are isolated to specific layers)
 * 
 * ERROR HANDLING STRATEGY:
 * Each layer handles its own errors and throws descriptive exceptions.
 * This class catches those exceptions and displays user-friendly messages.
 * The app continues running even if individual operations fail.
 * 
 * ============================================================================
 */
public class MotivationQuoteApp {
    
    // ========================================================================
    // INSTANCE VARIABLES - Core Components
    // ========================================================================
    
    /**
     * Service for making API requests to quotable.io.
     * Handles all network communication and JSON parsing.
     */
    private ApiService apiService;
    
    /**
     * Manager for database operations.
     * Handles all SQLite database interactions.
     * May be null if database initialization fails (app continues without DB).
     */
    private DatabaseManager dbManager;
    
    /**
     * Scanner for reading user input from console.
     * Used for menu selections and user interactions.
     */
    private Scanner scanner;
    
    /**
     * Service for exporting quotes to various file formats (Level 3).
     * Handles CSV, JSON, and TXT exports with error handling.
     * May be null if export service initialization fails.
     */
    private FileExportService exportService;
    
    // ========================================================================
    // CONSTRUCTOR
    // ========================================================================
    
    /**
     * Constructor - Initializes all components of the application.
     * 
     * INITIALIZATION PROCESS:
     * 
     * STEP 1: Create ApiService
     * This always succeeds - no network connection needed yet.
     * 
     * STEP 2: Create Scanner
     * For reading user input from System.in (keyboard).
     * 
     * STEP 3: Create DatabaseManager (with error handling)
     * This might fail if database file can't be created or opened.
     * If it fails:
     * - Display error message to user
     * - Set dbManager to null
     * - Continue running (app works without database, just can't save quotes)
     * 
     * GRACEFUL DEGRADATION:
     * If database fails, the app still works for fetching and displaying quotes.
     * This is better than crashing - user can still get value from the app.
     * 
     * WHY CATCH SQLException HERE:
     * Database errors should be handled during initialization so user knows
     * immediately if there's a problem. We don't want to fail silently and
     * then surprise user later when trying to save quotes.
     */
    public MotivationQuoteApp() {
        // Always successful - ApiService doesn't need external resources yet
        this.apiService = new ApiService();
        
        // Always successful - Scanner wraps System.in
        this.scanner = new Scanner(System.in);
        
        // May fail - handle gracefully and continue
        try {
            this.dbManager = new DatabaseManager();
            // If we get here, database initialized successfully
            
        } catch (SQLException e) {
            // Database initialization failed - inform user but don't crash
            System.err.println("\n" + "=".repeat(70));
            System.err.println("WARNING: Failed to initialize database");
            System.err.println("=".repeat(70));
            System.err.println("Error details:");
            System.err.println(e.getMessage());
            System.err.println("\nThe application will continue, but quotes will NOT be saved.");
            System.err.println("You can still fetch and view quotes from the API.");
            System.err.println("=".repeat(70) + "\n");
            
            // Set to null so other methods know database is unavailable
            this.dbManager = null;
        }
        
        // Initialize export service (Level 3 feature)
        try {
            this.exportService = new FileExportService();
            // If we get here, export service initialized successfully
            
        } catch (IOException e) {
            // Export service initialization failed - inform user but don't crash
            System.err.println("\nWARNING: Failed to initialize export service");
            System.err.println("Export features will be disabled.");
            System.err.println("Error: " + e.getMessage() + "\n");
            
            // Set to null so other methods know export is unavailable
            this.exportService = null;
        }
    }
    
    /**
     * Main application loop - displays menu and handles user input
     */
    public void run() {
        System.out.println("========================================");
        System.out.println("   Welcome to Motivation Quote App!    ");
        System.out.println("========================================");
        System.out.println();
        
        boolean running = true;
        
        while (running) {
            displayMenu();
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    fetchAndDisplayQuote();
                    break;
                case "2":
                    viewAllStoredQuotes();
                    break;
                case "3":
                    showDatabaseStats();
                    break;
                case "4":
                    if (exportService != null) {
                        exportQuotesToCsv();
                    } else {
                        System.out.println("Invalid choice. Export features are not available.");
                    }
                    break;
                case "5":
                    if (exportService != null) {
                        exportQuotesToJson();
                    } else {
                        System.out.println("Invalid choice. Export features are not available.");
                    }
                    break;
                case "6":
                    if (exportService != null) {
                        exportQuotesToText();
                    } else {
                        System.out.println("Invalid choice. Export features are not available.");
                    }
                    break;
                case "7":
                    if (exportService != null) {
                        showExportDirectory();
                    } else {
                        System.out.println("Invalid choice. Export features are not available.");
                    }
                    break;
                case "0":
                    running = false;
                    System.out.println("\n" + "=".repeat(50));
                    System.out.println("Thank you for using Motivation Quote App!");
                    System.out.println("=".repeat(50));
                    break;
                default:
                    System.out.println("Invalid choice. Please select a valid option from the menu.");
            }
            
            System.out.println();
        }
        
        cleanup();
    }
    
    /**
     * Displays the main menu with all available options.
     * 
     * LEVEL 3 ENHANCEMENT:
     * Added export options (5, 6, 7) for CSV, JSON, and TXT formats.
     * Export options only shown if export service is available.
     */
    private void displayMenu() {
        System.out.println("╔════════════════════════════════════════════╗");
        System.out.println("║          MOTIVATION QUOTE APP              ║");
        System.out.println("╠════════════════════════════════════════════╣");
        System.out.println("║ 1. Get a new random quote                  ║");
        System.out.println("║ 2. View all stored quotes                  ║");
        System.out.println("║ 3. Show database statistics                ║");
        
        // Show export options if service is available (Level 3)
        if (exportService != null) {
            System.out.println("║ ------------------------------------------ ║");
            System.out.println("║ 4. Export quotes to CSV file               ║");
            System.out.println("║ 5. Export quotes to JSON file              ║");
            System.out.println("║ 6. Export quotes to TXT file               ║");
            System.out.println("║ ------------------------------------------ ║");
            System.out.println("║ 7. View export directory                   ║");
            System.out.println("║ 0. Exit                                    ║");
        } else {
            System.out.println("║ ------------------------------------------ ║");
            System.out.println("║ 0. Exit                                    ║");
        }
        
        System.out.println("╚════════════════════════════════════════════╝");
        System.out.print("Enter your choice: ");
    }
    
    /**
     * Fetches a random quote from the API, displays it, and saves to database
     */
    private void fetchAndDisplayQuote() {
        System.out.println("\nFetching a random quote...");
        
        try {
            // Call the API service to fetch a quote
            Quote quote = apiService.fetchRandomQuote();
            
            // Display the quote
            System.out.println("\n========================================");
            System.out.println(quote.getContent());
            System.out.println("\n  - " + quote.getAuthor());
            System.out.println("========================================");
            
            // Save to database if available
            if (dbManager != null) {
                try {
                    dbManager.insertQuote(quote);
                    System.out.println("Quote saved to database!");
                } catch (SQLException e) {
                    System.err.println("WARNING: Failed to save quote to database");
                    System.err.println("SQL Error: " + e.getMessage());
                }
            }
            
        } catch (IOException e) {
            // Handle network errors or JSON parsing errors
            System.err.println("\nERROR: Failed to fetch quote from API");
            System.err.println("Details: " + e.getMessage());
            System.err.println("\nPossible causes:");
            System.err.println("- No internet connection");
            System.err.println("- API server is down");
            System.err.println("- Network timeout");
            System.err.println("\nPlease check your connection and try again.");
        } catch (Exception e) {
            // Catch any unexpected errors
            System.err.println("\nUNEXPECTED ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Displays all quotes stored in the database
     */
    private void viewAllStoredQuotes() {
        if (dbManager == null) {
            System.out.println("Database is not available.");
            return;
        }
        
        System.out.println("\nRetrieving all stored quotes...");
        
        try {
            List<Quote> quotes = dbManager.getAllQuotes();
            
            if (quotes.isEmpty()) {
                System.out.println("No quotes stored yet. Fetch some quotes first!");
            } else {
                System.out.println("\n========================================");
                System.out.println("       STORED QUOTES (" + quotes.size() + " total)");
                System.out.println("========================================");
                
                for (Quote quote : quotes) {
                    System.out.println("\n[ID: " + quote.getId() + "]");
                    System.out.println("\"" + quote.getContent() + "\"");
                    System.out.println("  - " + quote.getAuthor());
                    System.out.println("----------------------------------------");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("\nERROR: Failed to retrieve quotes from database");
            System.err.println("SQL Error: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("\nUNEXPECTED ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Displays statistics about the database
     */
    private void showDatabaseStats() {
        if (dbManager == null) {
            System.out.println("Database is not available.");
            return;
        }
        
        try {
            int count = dbManager.getQuoteCount();
            System.out.println("\n========================================");
            System.out.println("       DATABASE STATISTICS");
            System.out.println("========================================");
            System.out.println("Total quotes stored: " + count);
            System.out.println("Database file: quotes.db");
            System.out.println("========================================");
            
        } catch (SQLException e) {
            System.err.println("\nERROR: Failed to get database statistics");
            System.err.println("SQL Error: " + e.getMessage());
        }
    }
    
    // ========================================================================
    // EXPORT FEATURES (LEVEL 3)
    // ========================================================================
    
    /**
     * Exports all quotes to a CSV file.
     * 
     * LEVEL 3 FEATURE:
     * CSV (Comma-Separated Values) format is universal and can be opened
     * in Excel, Google Sheets, or any spreadsheet application.
     * 
     * ERROR HANDLING:
     * - Checks if database is available
     * - Checks if export service is available
     * - Validates quotes exist before export
     * - Handles all I/O exceptions gracefully
     */
    private void exportQuotesToCsv() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("EXPORT TO CSV");
        System.out.println("=".repeat(50));
        
        if (dbManager == null) {
            System.out.println("Cannot export: Database is not available.");
            return;
        }
        
        if (exportService == null) {
            System.out.println("Cannot export: Export service is not available.");
            return;
        }
        
        try {
            // Retrieve all quotes from database
            List<Quote> quotes = dbManager.getAllQuotes();
            
            if (quotes.isEmpty()) {
                System.out.println("No quotes to export. Fetch some quotes first!");
                return;
            }
            
            // Export to CSV
            String filename = exportService.exportToCsv(quotes);
            
            System.out.println("\nSUCCESS!");
            System.out.println("File: " + filename);
            System.out.println("Location: " + exportService.getExportDirectory());
            System.out.println("\nYou can open this file in Excel or Google Sheets.");
            
        } catch (SQLException e) {
            System.err.println("\nERROR: Failed to retrieve quotes from database");
            System.err.println(e.getMessage());
        } catch (IOException e) {
            System.err.println("\nERROR: Failed to export quotes to CSV");
            System.err.println(e.getMessage());
        }
    }
    
    /**
     * Exports all quotes to a JSON file.
     * 
     * LEVEL 3 FEATURE:
     * JSON (JavaScript Object Notation) is a structured format perfect for
     * APIs, web applications, and data interchange.
     * 
     * OUTPUT EXAMPLE:
     * [
     *   {
     *     "id": 1,
     *     "content": "Quote text here",
     *     "author": "Author Name"
     *   }
     * ]
     */
    private void exportQuotesToJson() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("EXPORT TO JSON");
        System.out.println("=".repeat(50));
        
        if (dbManager == null) {
            System.out.println("Cannot export: Database is not available.");
            return;
        }
        
        if (exportService == null) {
            System.out.println("Cannot export: Export service is not available.");
            return;
        }
        
        try {
            // Retrieve all quotes from database
            List<Quote> quotes = dbManager.getAllQuotes();
            
            if (quotes.isEmpty()) {
                System.out.println("No quotes to export. Fetch some quotes first!");
                return;
            }
            
            // Export to JSON
            String filename = exportService.exportToJson(quotes);
            
            System.out.println("\nSUCCESS!");
            System.out.println("File: " + filename);
            System.out.println("Location: " + exportService.getExportDirectory());
            System.out.println("\nThis file can be imported into other applications or APIs.");
            
        } catch (SQLException e) {
            System.err.println("\nERROR: Failed to retrieve quotes from database");
            System.err.println(e.getMessage());
        } catch (IOException e) {
            System.err.println("\nERROR: Failed to export quotes to JSON");
            System.err.println(e.getMessage());
        }
    }
    
    /**
     * Exports all quotes to a plain text file.
     * 
     * LEVEL 3 FEATURE:
     * Plain text format is simple and human-readable. Perfect for
     * printing, reading offline, or sharing via email.
     * 
     * OUTPUT EXAMPLE:
     * ===================================
     * Quote #1
     * ===================================
     * "Quote text here"
     *   - Author Name
     */
    private void exportQuotesToText() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("EXPORT TO TEXT FILE");
        System.out.println("=".repeat(50));
        
        if (dbManager == null) {
            System.out.println("Cannot export: Database is not available.");
            return;
        }
        
        if (exportService == null) {
            System.out.println("Cannot export: Export service is not available.");
            return;
        }
        
        try {
            // Retrieve all quotes from database
            List<Quote> quotes = dbManager.getAllQuotes();
            
            if (quotes.isEmpty()) {
                System.out.println("No quotes to export. Fetch some quotes first!");
                return;
            }
            
            // Export to text file
            String filename = exportService.exportToText(quotes);
            
            System.out.println("\nSUCCESS!");
            System.out.println("File: " + filename);
            System.out.println("Location: " + exportService.getExportDirectory());
            System.out.println("\nThis file is easy to read and print.");
            
        } catch (SQLException e) {
            System.err.println("\nERROR: Failed to retrieve quotes from database");
            System.err.println(e.getMessage());
        } catch (IOException e) {
            System.err.println("\nERROR: Failed to export quotes to text file");
            System.err.println(e.getMessage());
        }
    }
    
    /**
     * Shows the export directory location and lists exported files.
     * 
     * LEVEL 3 FEATURE:
     * Helps users find their exported files by showing the full path
     * and listing all files in the export directory.
     */
    private void showExportDirectory() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("EXPORT DIRECTORY");
        System.out.println("=".repeat(50));
        
        if (exportService == null) {
            System.out.println("Export service is not available.");
            return;
        }
        
        try {
            String exportDir = exportService.getExportDirectory();
            System.out.println("Location: " + exportDir);
            
            String[] files = exportService.listExportedFiles();
            
            if (files.length == 0) {
                System.out.println("\nNo exported files yet. Use options 4-6 to export quotes.");
            } else {
                System.out.println("\nExported files (" + files.length + "):");
                for (String file : files) {
                    System.out.println("  - " + file);
                }
            }
            
        } catch (IOException e) {
            System.err.println("\nERROR: Failed to read export directory");
            System.err.println(e.getMessage());
        }
    }
    
    // ========================================================================
    // RESOURCE CLEANUP
    // ========================================================================
    
    /**
     * Cleanup resources before exiting.
     * 
     * RESOURCES TO CLEAN:
     * - Scanner: Close to free System.in
     * - DatabaseManager: Close connection, release locks
     * - (ExportService has no resources to clean)
     */
    private void cleanup() {
        if (scanner != null) {
            scanner.close();
        }
        
        if (dbManager != null) {
            dbManager.close();
        }
        
        // ExportService doesn't need explicit cleanup
    }
    
    /**
     * Main entry point of the application
     */
    public static void main(String[] args) {
        MotivationQuoteApp app = new MotivationQuoteApp();
        app.run();
    }
}
