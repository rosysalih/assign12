package com.motivationapp;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================================
 * DatabaseManager - SQLite Database Handler for Motivation Quote App
 * ============================================================================
 * 
 * PURPOSE:
 * This class manages all database operations for storing and retrieving 
 * motivational quotes. It uses JDBC (Java Database Connectivity) to interact
 * with a SQLite database file.
 * 
 * RESPONSIBILITIES:
 * - Establish and manage database connections
 * - Create database schema (tables and indexes)
 * - Insert new quotes into the database
 * - Retrieve quotes (all quotes, by ID, count)
 * - Handle all SQL exceptions with detailed error messages
 * - Clean up resources properly when done
 * 
 * DATABASE DETAILS:
 * - Database Type: SQLite (serverless, file-based)
 * - Database File: quotes.db (created in current directory)
 * - Table: quotes (id, content, author, created_at)
 * - See schema.sql for full database schema documentation
 * 
 * ERROR HANDLING:
 * All database operations wrap SQLException with detailed context about
 * what operation failed and why. This helps users troubleshoot issues.
 * 
 * ============================================================================
 */
public class DatabaseManager {
    
    // ========================================================================
    // CONSTANTS - Database Configuration
    // ========================================================================
    
    /**
     * The name of the SQLite database file.
     * This file will be created in the current working directory if it doesn't exist.
     */
    private static final String DB_FILE = "quotes.db";
    
    /**
     * JDBC connection URL for SQLite.
     * Format: jdbc:sqlite:<filename>
     * The "jdbc:sqlite:" prefix tells JDBC to use the SQLite driver.
     */
    private static final String DB_URL = "jdbc:sqlite:" + DB_FILE;
    
    // ========================================================================
    // INSTANCE VARIABLES
    // ========================================================================
    
    /**
     * The active database connection.
     * Maintained throughout the lifecycle of this DatabaseManager instance.
     * Should be closed when the application exits.
     */
    private Connection connection;
    
    // ========================================================================
    // CONSTRUCTOR
    // ========================================================================
    
    /**
     * Constructor - Initializes the database manager and sets up the database.
     * 
     * WHAT THIS DOES:
     * 1. Establishes a connection to the SQLite database
     * 2. Creates the quotes table if it doesn't exist
     * 3. Creates indexes for better query performance
     * 
     * The database file (quotes.db) is created automatically if it doesn't exist.
     * 
     * @throws SQLException If database connection or table creation fails
     *                      (Exception includes detailed error message with cause)
     */
    public DatabaseManager() throws SQLException {
        connect();
        createTable();
        createIndexes();
    }
    
    // ========================================================================
    // DATABASE CONNECTION METHODS
    // ========================================================================
    
    /**
     * Establishes a connection to the SQLite database.
     * 
     * HOW THIS WORKS:
     * 1. JDBC DriverManager uses the connection URL (jdbc:sqlite:quotes.db)
     * 2. The SQLite JDBC driver recognizes the "jdbc:sqlite:" prefix
     * 3. If quotes.db doesn't exist, SQLite creates it automatically
     * 4. A Connection object is returned representing the database session
     * 
     * The Connection object is stored in the instance variable for reuse
     * throughout the lifecycle of this DatabaseManager.
     * 
     * COMMON ERRORS AND CAUSES:
     * - "out of memory": Database file is corrupt or disk is full
     * - "database is locked": Another process has the database open exclusively
     * - "unable to open database file": Permission denied or invalid path
     * - "no suitable driver": SQLite JDBC driver not in classpath (Maven issue)
     * 
     * @throws SQLException If connection fails, with detailed error message
     */
    private void connect() throws SQLException {
        try {
            // Attempt to establish connection using JDBC DriverManager
            connection = DriverManager.getConnection(DB_URL);
            
            // Enable foreign key constraints (good practice, even if not used yet)
            connection.createStatement().execute("PRAGMA foreign_keys = ON;");
            
            System.out.println("✓ Connected to SQLite database: " + DB_FILE);
            
        } catch (SQLException e) {
            // Enhance error message with specific guidance based on error type
            String errorMsg = "Failed to connect to database '" + DB_FILE + "'\n" +
                            "Error: " + e.getMessage() + "\n" +
                            "Possible causes:\n" +
                            "  - Database file is locked by another application\n" +
                            "  - Insufficient permissions to create/access the file\n" +
                            "  - Disk is full or path is invalid\n" +
                            "  - SQLite JDBC driver not found (check Maven dependencies)";
            throw new SQLException(errorMsg, e);
        }
    }
    
    // ========================================================================
    // DATABASE SCHEMA CREATION METHODS
    // ========================================================================
    
    /**
     * Creates the quotes table if it doesn't already exist.
     * 
     * TABLE SCHEMA:
     * - id: INTEGER PRIMARY KEY AUTOINCREMENT
     *       Unique identifier for each quote, automatically assigned
     * - content: TEXT NOT NULL
     *       The actual quote text, cannot be empty or null
     * - author: TEXT NOT NULL
     *       The person who said/wrote the quote, cannot be empty or null
     * - created_at: DATETIME DEFAULT CURRENT_TIMESTAMP
     *       Timestamp when the quote was added, automatically set
     * 
     * HOW THIS WORKS:
     * 1. SQL statement defines the table structure with constraints
     * 2. "CREATE TABLE IF NOT EXISTS" means it only creates if missing
     * 3. "PRIMARY KEY AUTOINCREMENT" makes id auto-increment starting at 1
     * 4. "NOT NULL" constraints ensure required fields aren't empty
     * 5. "DEFAULT CURRENT_TIMESTAMP" automatically records insertion time
     * 
     * The schema matches the schema.sql file for reference.
     * 
     * COMMON ERRORS AND CAUSES:
     * - "table quotes already exists": Shouldn't happen with IF NOT EXISTS
     * - "syntax error": SQL statement is malformed (shouldn't happen)
     * - "database is locked": Another process is writing to database
     * 
     * @throws SQLException If table creation fails, with detailed context
     */
    private void createTable() throws SQLException {
        // SQL statement to create the quotes table with all fields and constraints
        String sql = "CREATE TABLE IF NOT EXISTS quotes (" +
                     "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                     "content TEXT NOT NULL, " +
                     "author TEXT NOT NULL, " +
                     "created_at DATETIME DEFAULT CURRENT_TIMESTAMP" +
                     ");";
        
        try (Statement stmt = connection.createStatement()) {
            // Execute the CREATE TABLE statement
            stmt.execute(sql);
            System.out.println("✓ Quotes table is ready");
            
        } catch (SQLException e) {
            // Provide detailed error message if table creation fails
            String errorMsg = "Failed to create quotes table\n" +
                            "Error: " + e.getMessage() + "\n" +
                            "Possible causes:\n" +
                            "  - Database is locked by another process\n" +
                            "  - Insufficient permissions to modify database\n" +
                            "  - Database file is corrupted";
            throw new SQLException(errorMsg, e);
        }
    }
    
    /**
     * Creates indexes on the quotes table for better query performance.
     * 
     * INDEXES CREATED:
     * 1. idx_quotes_author: Index on 'author' column
     *    - Speeds up queries that filter or search by author
     *    - Example: SELECT * FROM quotes WHERE author = 'Steve Jobs'
     * 
     * 2. idx_quotes_created_at: Index on 'created_at' column
     *    - Speeds up queries that sort by date
     *    - Example: SELECT * FROM quotes ORDER BY created_at DESC
     * 
     * WHY INDEXES MATTER:
     * Without indexes, SQLite must scan every row (slow for large tables).
     * With indexes, SQLite can quickly find matching rows (much faster).
     * 
     * Trade-off: Indexes make inserts slightly slower but reads much faster.
     * For this app, reads are more common than writes, so indexes help.
     * 
     * @throws SQLException If index creation fails
     */
    private void createIndexes() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            // Create index on author column for fast author-based searches
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_quotes_author ON quotes(author);");
            
            // Create index on created_at column for fast date-based sorting
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_quotes_created_at ON quotes(created_at);");
            
            System.out.println("✓ Database indexes created");
            
        } catch (SQLException e) {
            // Index creation failure is not critical, log warning but don't throw
            System.err.println("Warning: Failed to create indexes (non-critical): " + e.getMessage());
        }
    }
    
    // ========================================================================
    // INSERT OPERATIONS - Adding New Quotes
    // ========================================================================
    
    /**
     * Inserts a new quote into the database.
     * 
     * HOW THIS WORKS:
     * 1. Prepares an SQL INSERT statement with placeholders (?)
     * 2. Binds the quote content and author to the placeholders (prevents SQL injection)
     * 3. Executes the statement to insert the row
     * 4. Retrieves the auto-generated ID from the database
     * 5. Updates the Quote object with the new ID
     * 6. Returns the ID for reference
     * 
     * PREPARED STATEMENTS:
     * Using PreparedStatement with placeholders (?) is the safe way to insert data.
     * It prevents SQL injection attacks by properly escaping special characters.
     * 
     * Example: If content contains a single quote like "It's great", the 
     * PreparedStatement handles it safely. Raw string concatenation would break.
     * 
     * VALIDATION:
     * The method validates that:
     * - The quote content is not null or empty
     * - The author is not null or empty
     * - The insert actually affected a row
     * - An ID was generated for the new row
     * 
     * COMMON ERRORS AND CAUSES:
     * - "NOT NULL constraint failed": content or author is null/empty
     * - "database is locked": Another process is writing to the database
     * - "no rows affected": Insert statement didn't execute properly
     * - "disk full": No space left to write to database file
     * 
     * @param quote The Quote object to insert (must have content and author)
     * @return The auto-generated database ID assigned to the quote
     * @throws SQLException If insertion fails or validation fails
     */
    public int insertQuote(Quote quote) throws SQLException {
        // Validate input before attempting database operation
        if (quote == null) {
            throw new SQLException("Cannot insert null quote");
        }
        if (quote.getContent() == null || quote.getContent().trim().isEmpty()) {
            throw new SQLException("Cannot insert quote with empty content");
        }
        if (quote.getAuthor() == null || quote.getAuthor().trim().isEmpty()) {
            throw new SQLException("Cannot insert quote with empty author");
        }
        
        // SQL INSERT statement with placeholders for safety
        String sql = "INSERT INTO quotes (content, author) VALUES (?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // Bind parameters to placeholders (? symbols)
            // Index 1 = first ?, Index 2 = second ?
            pstmt.setString(1, quote.getContent());
            pstmt.setString(2, quote.getAuthor());
            
            // Execute the INSERT statement
            // Returns number of rows affected (should be 1 for successful insert)
            int rowsAffected = pstmt.executeUpdate();
            
            // Verify that the insert actually happened
            if (rowsAffected == 0) {
                throw new SQLException("Insert failed: No rows were affected. " +
                                     "This may indicate a database constraint violation.");
            }
            
            // Retrieve the auto-generated ID for the new row
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    // Get the ID from the first column of the result
                    int id = generatedKeys.getInt(1);
                    
                    // Update the Quote object with its new database ID
                    quote.setId(id);
                    
                    System.out.println("✓ Quote saved to database with ID: " + id);
                    return id;
                } else {
                    throw new SQLException("Insert failed: No ID was generated. " +
                                         "This is unexpected for an AUTOINCREMENT column.");
                }
            }
            
        } catch (SQLException e) {
            // Provide detailed error message with context
            String errorMsg = "Failed to insert quote into database\n" +
                            "Quote: \"" + quote.getContent().substring(0, Math.min(50, quote.getContent().length())) + "...\"\n" +
                            "Author: " + quote.getAuthor() + "\n" +
                            "Error: " + e.getMessage() + "\n" +
                            "Possible causes:\n" +
                            "  - Database is locked (another process is writing)\n" +
                            "  - Disk is full (cannot write to database file)\n" +
                            "  - Content or author contains invalid characters\n" +
                            "  - Database connection was lost";
            throw new SQLException(errorMsg, e);
        }
    }
    
    // ========================================================================
    // QUERY OPERATIONS - Retrieving Quotes
    // ========================================================================
    
    /**
     * Retrieves all quotes from the database, ordered by most recent first.
     * 
     * HOW THIS WORKS:
     * 1. Creates a SQL SELECT statement to get all quote fields
     * 2. Orders results by ID descending (most recent quotes first)
     * 3. Executes the query and gets a ResultSet (like a cursor over rows)
     * 4. Loops through each row in the ResultSet
     * 5. Extracts field values from each row
     * 6. Creates Quote objects from the data
     * 7. Adds each Quote to a List
     * 8. Returns the complete List
     * 
     * RESULTSET EXPLAINED:
     * A ResultSet is like an iterator over database rows. You call .next()
     * to move to the next row, and use getInt(), getString() etc. to extract
     * column values from the current row.
     * 
     * ORDERING:
     * "ORDER BY id DESC" sorts by ID in descending order.
     * Since IDs increment, this shows newest quotes first.
     * The idx_quotes_created_at index makes this fast.
     * 
     * RESOURCE MANAGEMENT:
     * The try-with-resources statement automatically closes Statement and
     * ResultSet even if an exception occurs. This prevents resource leaks.
     * 
     * COMMON ERRORS AND CAUSES:
     * - "no such table: quotes": Table wasn't created (shouldn't happen)
     * - "database disk image is malformed": Database file is corrupted
     * - "out of memory": Too many quotes to fit in memory (unlikely)
     * 
     * @return A List of all Quote objects from database (may be empty, never null)
     * @throws SQLException If query fails or database is inaccessible
     */
    public List<Quote> getAllQuotes() throws SQLException {
        // Create an ArrayList to hold all quotes we retrieve
        List<Quote> quotes = new ArrayList<>();
        
        // SQL query to get all fields, ordered by most recent first
        // We could also use "ORDER BY created_at DESC" for timestamp-based ordering
        String sql = "SELECT id, content, author, created_at FROM quotes ORDER BY id DESC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            // Loop through all rows in the result set
            // rs.next() moves to the next row and returns true if a row exists
            while (rs.next()) {
                // Extract values from the current row by column name
                int id = rs.getInt("id");
                String content = rs.getString("content");
                String author = rs.getString("author");
                // Note: We retrieve created_at but don't use it in the Quote object yet
                // (Quote class would need to be updated to include timestamp field)
                
                // Create a Quote object from the database row
                Quote quote = new Quote(id, content, author);
                
                // Add to our list
                quotes.add(quote);
            }
            
            System.out.println("✓ Retrieved " + quotes.size() + " quote(s) from database");
            return quotes;
            
        } catch (SQLException e) {
            // Provide detailed error message with context
            String errorMsg = "Failed to retrieve quotes from database\n" +
                            "Error: " + e.getMessage() + "\n" +
                            "Possible causes:\n" +
                            "  - Table 'quotes' does not exist\n" +
                            "  - Database file is corrupted\n" +
                            "  - Database connection was lost\n" +
                            "  - Insufficient memory to load results";
            throw new SQLException(errorMsg, e);
        }
    }
    
    /**
     * Retrieves a single quote by its database ID.
     * 
     * HOW THIS WORKS:
     * 1. Creates a SQL SELECT with WHERE clause to find specific ID
     * 2. Uses PreparedStatement to safely bind the ID parameter
     * 3. Executes query and gets ResultSet
     * 4. If a row exists, creates Quote object from it
     * 5. If no row found, returns null
     * 
     * PREPARED STATEMENT WITH PARAMETER:
     * The ? placeholder is replaced with the actual ID value.
     * PreparedStatement prevents SQL injection even for integer values.
     * 
     * NULL RETURN:
     * Returning null when ID not found is common pattern. Caller should
     * check for null before using the result.
     * 
     * @param id The database ID of the quote to retrieve
     * @return The Quote object if found, or null if no quote with that ID exists
     * @throws SQLException If query fails or database is inaccessible
     */
    public Quote getQuoteById(int id) throws SQLException {
        // Validate input
        if (id <= 0) {
            throw new SQLException("Invalid quote ID: " + id + " (must be positive)");
        }
        
        String sql = "SELECT id, content, author FROM quotes WHERE id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            // Bind the ID parameter to the placeholder
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    // Quote found - extract and return it
                    String content = rs.getString("content");
                    String author = rs.getString("author");
                    return new Quote(id, content, author);
                } else {
                    // Quote with this ID doesn't exist
                    return null;
                }
            }
            
        } catch (SQLException e) {
            String errorMsg = "Failed to retrieve quote by ID " + id + "\n" +
                            "Error: " + e.getMessage();
            throw new SQLException(errorMsg, e);
        }
    }
    
    /**
     * Counts the total number of quotes in the database.
     * 
     * HOW THIS WORKS:
     * 1. SQL COUNT(*) function counts all rows in the table
     * 2. Result is a single number
     * 3. We extract it from the ResultSet
     * 
     * COUNT(*) vs COUNT(column):
     * COUNT(*) counts all rows including those with NULL values.
     * Since our columns are NOT NULL, both would give same result.
     * 
     * PERFORMANCE:
     * SQLite optimizes COUNT(*) queries. For large tables, it uses
     * internal counters rather than scanning all rows.
     * 
     * @return The total number of quotes stored in database (0 if empty)
     * @throws SQLException If query fails
     */
    public int getQuoteCount() throws SQLException {
        String sql = "SELECT COUNT(*) AS count FROM quotes";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                // Extract the count value
                return rs.getInt("count");
            }
            // This shouldn't happen - COUNT(*) always returns a row
            return 0;
            
        } catch (SQLException e) {
            String errorMsg = "Failed to count quotes\n" +
                            "Error: " + e.getMessage();
            throw new SQLException(errorMsg, e);
        }
    }
    
    // ========================================================================
    // RESOURCE CLEANUP
    // ========================================================================
    
    /**
     * Closes the database connection and releases resources.
     * 
     * WHEN TO CALL THIS:
     * Call this method when you're completely done with the database,
     * typically when the application is shutting down.
     * 
     * WHY IT'S IMPORTANT:
     * - Releases file locks on the database file
     * - Flushes any pending writes to disk
     * - Frees memory used by the connection
     * - Allows other processes to access the database
     * 
     * BEST PRACTICE:
     * This should be called in a finally block or as part of application
     * shutdown. The main app calls this in the cleanup() method.
     * 
     * SAFETY:
     * This method is safe to call multiple times. It checks if connection
     * is null or already closed before attempting to close.
     */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✓ Database connection closed");
            }
        } catch (SQLException e) {
            // Log error but don't throw - we're shutting down anyway
            System.err.println("Warning: Error closing database connection: " + e.getMessage());
        }
    }
}
