package com.motivationapp;

/**
 * ============================================================================
 * Quote - Model Class (POJO - Plain Old Java Object)
 * ============================================================================
 * 
 * PURPOSE:
 * This class represents a motivational quote with its associated data.
 * It's a simple data container (POJO) that holds quote information.
 * 
 * FIELDS:
 * - id: Database primary key (auto-generated, 0 if not yet saved)
 * - content: The actual quote text
 * - author: The person who said/wrote the quote
 * 
 * USAGE:
 * 1. ApiService creates Quote objects from API responses
 * 2. DatabaseManager stores/retrieves Quote objects to/from database
 * 3. Main app displays Quote objects to users
 * 
 * POJO PATTERN:
 * This class follows the JavaBean convention:
 * - Private fields
 * - Public getters and setters
 * - No-arg constructor (required by Jackson for JSON parsing)
 * - Parameterized constructors for convenience
 * 
 * WHY POJOS ARE USEFUL:
 * - Easy to pass between layers (API ↔ Database ↔ UI)
 * - Works with Jackson (JSON parsing)
 * - Works with JDBC (database operations)
 * - Easy to test and debug
 * - Clear data structure
 * 
 * ============================================================================
 */
public class Quote {
    
    // ========================================================================
    // FIELDS (Instance Variables)
    // ========================================================================
    
    /**
     * Database ID - uniquely identifies this quote in the database.
     * Value of 0 means the quote hasn't been saved to database yet.
     * Once saved, DatabaseManager sets this to the auto-generated ID.
     */
    private int id;
    
    /**
     * The actual quote text - the motivational message.
     * Example: "The only way to do great work is to love what you do."
     */
    private String content;
    
    /**
     * The author of the quote - who said or wrote it.
     * Example: "Steve Jobs"
     */
    private String author;
    
    // ========================================================================
    // CONSTRUCTORS
    // ========================================================================
    
    /**
     * Default no-argument constructor.
     * 
     * REQUIRED BY JACKSON:
     * Jackson (our JSON parsing library) needs this to create Quote objects
     * when parsing JSON. It creates an empty Quote and then uses setters
     * to populate fields.
     * 
     * CREATES:
     * A Quote with id=0, content=null, author=null.
     * Fields should be set using setters before use.
     */
    public Quote() {
        // Empty constructor - fields will be set via setters
    }
    
    /**
     * Constructor for creating a quote without a database ID.
     * 
     * USED BY:
     * ApiService when creating quotes from API responses (before saving to DB).
     * 
     * CREATES:
     * A Quote with id=0 (not yet saved), with specified content and author.
     * 
     * @param content The quote text (the actual quote)
     * @param author The author name (who said/wrote it)
     */
    public Quote(String content, String author) {
        this.id = 0;  // Not yet in database
        this.content = content;
        this.author = author;
    }
    
    /**
     * Constructor for creating a quote with all fields including database ID.
     * 
     * USED BY:
     * DatabaseManager when retrieving quotes from database (they have IDs).
     * 
     * CREATES:
     * A Quote with all fields populated, representing an existing database record.
     * 
     * @param id The database ID (primary key from quotes table)
     * @param content The quote text (the actual quote)
     * @param author The author name (who said/wrote it)
     */
    public Quote(int id, String content, String author) {
        this.id = id;
        this.content = content;
        this.author = author;
    }
    
    // ========================================================================
    // GETTERS AND SETTERS
    // ========================================================================
    
    /**
     * Getters retrieve field values.
     * Setters update field values.
     * 
     * WHY PUBLIC GETTERS/SETTERS:
     * - Encapsulation: Fields are private, access is controlled
     * - JavaBean convention: Required for Jackson, JDBC, and many frameworks
     * - Flexibility: We can add validation or logic in setters if needed
     * - Debugging: We can add logging in getters/setters if needed
     */
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public String getAuthor() {
        return author;
    }
    
    public void setAuthor(String author) {
        this.author = author;
    }
    
    @Override
    public String toString() {
        return "\"" + content + "\" - " + author;
    }
}
