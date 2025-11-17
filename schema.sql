-- ============================================================================
-- SQL Schema for Motivation Quote App Database
-- ============================================================================
-- Database: quotes.db (SQLite)
-- Purpose: Store motivational quotes fetched from quotable.io API
-- Created: November 16, 2025
-- ============================================================================

-- Drop table if it exists (useful for resetting during development)
-- Uncomment the line below if you want to reset the database
-- DROP TABLE IF EXISTS quotes;

-- ============================================================================
-- Table: quotes
-- ============================================================================
-- Description: Stores motivational quotes with their authors
-- 
-- Columns:
--   - id: Auto-incrementing primary key, uniquely identifies each quote
--   - content: The actual quote text (cannot be null or empty)
--   - author: The person who said/wrote the quote (cannot be null or empty)
--   - created_at: Timestamp when the quote was saved to database
--
-- Constraints:
--   - PRIMARY KEY on id: Ensures each quote has a unique identifier
--   - NOT NULL on content: Quote text is required
--   - NOT NULL on author: Author name is required
--   - DEFAULT CURRENT_TIMESTAMP: Automatically records when quote was added
-- ============================================================================

CREATE TABLE IF NOT EXISTS quotes (
    -- Primary key: Auto-increments for each new row
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    
    -- Quote content: The actual quote text
    -- TEXT type can store strings of any length in SQLite
    -- NOT NULL ensures we always have quote content
    content TEXT NOT NULL,
    
    -- Author name: Who said or wrote the quote
    -- TEXT type for storing author names
    -- NOT NULL ensures we always have an author
    author TEXT NOT NULL,
    
    -- Timestamp: When the quote was saved to the database
    -- Automatically set to current date/time when row is inserted
    -- Useful for tracking when quotes were added
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- Indexes for Performance (Optional but Recommended)
-- ============================================================================
-- These indexes speed up queries, especially useful as the database grows

-- Index on author for fast author-based searches
-- Example query: SELECT * FROM quotes WHERE author = 'Steve Jobs'
CREATE INDEX IF NOT EXISTS idx_quotes_author ON quotes(author);

-- Index on created_at for sorting by date
-- Example query: SELECT * FROM quotes ORDER BY created_at DESC
CREATE INDEX IF NOT EXISTS idx_quotes_created_at ON quotes(created_at);

-- ============================================================================
-- Sample Queries
-- ============================================================================

-- Insert a new quote
-- INSERT INTO quotes (content, author) VALUES 
-- ('The only way to do great work is to love what you do.', 'Steve Jobs');

-- Get all quotes ordered by most recent first
-- SELECT id, content, author, created_at FROM quotes ORDER BY created_at DESC;

-- Get all quotes by a specific author
-- SELECT id, content, author FROM quotes WHERE author = 'Steve Jobs';

-- Count total quotes in database
-- SELECT COUNT(*) as total FROM quotes;

-- Get the most recent quote
-- SELECT id, content, author FROM quotes ORDER BY id DESC LIMIT 1;

-- Delete a specific quote by id
-- DELETE FROM quotes WHERE id = 1;

-- Search quotes by keyword in content
-- SELECT id, content, author FROM quotes WHERE content LIKE '%work%';

-- ============================================================================
-- Database Maintenance
-- ============================================================================

-- To view the table structure:
-- PRAGMA table_info(quotes);

-- To see all indexes:
-- SELECT name FROM sqlite_master WHERE type = 'index' AND tbl_name = 'quotes';

-- To optimize database (rebuild and defragment):
-- VACUUM;

-- ============================================================================
-- Notes for Developers
-- ============================================================================
-- 1. SQLite INTEGER PRIMARY KEY is always 64-bit signed integer
-- 2. AUTOINCREMENT ensures IDs are never reused even after DELETE
-- 3. TEXT in SQLite can store strings up to 1 billion characters
-- 4. DATETIME is stored as TEXT in ISO8601 format: "YYYY-MM-DD HH:MM:SS"
-- 5. The created_at timestamp uses UTC time zone
-- 6. SQLite is serverless - the entire database is one file (quotes.db)
-- 7. Multiple reads can happen simultaneously, but writes are serialized
-- ============================================================================
