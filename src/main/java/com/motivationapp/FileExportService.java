package com.motivationapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * ============================================================================
 * FileExportService - Export Quotes to Various File Formats
 * ============================================================================
 * 
 * PURPOSE (LEVEL 3):
 * This class handles exporting quote data from the database to various file
 * formats for backup, sharing, or analysis purposes. Part of Level 3 
 * extensibility requirements.
 * 
 * SUPPORTED FORMATS:
 * - CSV (Comma-Separated Values): Universal format, opens in Excel/Sheets
 * - JSON (JavaScript Object Notation): Structured data, easy to parse
 * - TXT (Plain Text): Simple human-readable format
 * 
 * FEATURES:
 * - Automatic filename generation with timestamps
 * - Custom output directory support
 * - Comprehensive error handling
 * - File validation before writing
 * - Multiple export formats
 * 
 * EXTENSIBILITY:
 * Easy to add new formats (XML, PDF, HTML, etc.) by adding new methods
 * following the same pattern.
 * 
 * ERROR HANDLING:
 * All export operations validate inputs, handle I/O errors, and provide
 * detailed error messages for troubleshooting.
 * 
 * ============================================================================
 */
public class FileExportService {
    
    // ========================================================================
    // CONSTANTS - Export Configuration
    // ========================================================================
    
    /**
     * Default directory for exported files.
     * Files are saved in an "exports" folder in the current directory.
     */
    private static final String DEFAULT_EXPORT_DIR = "exports";
    
    /**
     * CSV field delimiter - comma is standard but can be changed if needed.
     */
    private static final String CSV_DELIMITER = ",";
    
    /**
     * Date format for timestamps in filenames.
     * Example: quotes_2025-11-16_14-30-45.csv
     */
    private static final DateTimeFormatter FILENAME_DATE_FORMAT = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    
    // ========================================================================
    // INSTANCE VARIABLES
    // ========================================================================
    
    /**
     * Jackson ObjectMapper for JSON serialization.
     * Configured with pretty printing for readable JSON output.
     */
    private final ObjectMapper jsonMapper;
    
    /**
     * Output directory path where exports are saved.
     */
    private final String exportDirectory;
    
    // ========================================================================
    // CONSTRUCTOR
    // ========================================================================
    
    /**
     * Constructor - Initializes the export service with default settings.
     * 
     * INITIALIZATION:
     * 1. Creates Jackson ObjectMapper for JSON export
     * 2. Enables pretty printing (indented, readable JSON)
     * 3. Sets default export directory
     * 4. Creates export directory if it doesn't exist
     * 
     * @throws IOException If export directory cannot be created
     */
    public FileExportService() throws IOException {
        // Configure JSON mapper with pretty printing
        this.jsonMapper = new ObjectMapper();
        this.jsonMapper.enable(SerializationFeature.INDENT_OUTPUT);
        
        // Use default export directory
        this.exportDirectory = DEFAULT_EXPORT_DIR;
        
        // Ensure export directory exists
        createExportDirectory();
    }
    
    /**
     * Constructor with custom export directory.
     * 
     * @param exportDirectory Custom path where exports should be saved
     * @throws IOException If export directory cannot be created
     */
    public FileExportService(String exportDirectory) throws IOException {
        this.jsonMapper = new ObjectMapper();
        this.jsonMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.exportDirectory = exportDirectory;
        createExportDirectory();
    }
    
    // ========================================================================
    // DIRECTORY MANAGEMENT
    // ========================================================================
    
    /**
     * Creates the export directory if it doesn't exist.
     * 
     * WHY THIS IS IMPORTANT:
     * File operations fail if the target directory doesn't exist.
     * We create it proactively to avoid errors during export.
     * 
     * @throws IOException If directory cannot be created
     */
    private void createExportDirectory() throws IOException {
        try {
            Path dirPath = Paths.get(exportDirectory);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
                System.out.println("✓ Created export directory: " + exportDirectory);
            }
        } catch (IOException e) {
            throw new IOException("Failed to create export directory: " + exportDirectory + "\n" +
                                "Error: " + e.getMessage() + "\n" +
                                "Possible causes:\n" +
                                "  - Insufficient permissions to create directory\n" +
                                "  - Invalid path or illegal characters\n" +
                                "  - Disk is full", e);
        }
    }
    
    // ========================================================================
    // CSV EXPORT - Universal Format for Spreadsheets
    // ========================================================================
    
    /**
     * Exports quotes to a CSV (Comma-Separated Values) file.
     * 
     * CSV FORMAT:
     * CSV is a universal format that can be opened in Excel, Google Sheets,
     * or any text editor. Each row represents one quote.
     * 
     * OUTPUT FORMAT:
     * ```
     * id,content,author
     * 1,"The only way to do great work is to love what you do.","Steve Jobs"
     * 2,"Life is what happens when you're busy making other plans.","John Lennon"
     * ```
     * 
     * FEATURES:
     * - Automatic header row
     * - Proper escaping of quotes and commas in content
     * - UTF-8 encoding for international characters
     * - Timestamped filename
     * 
     * HOW CSV ESCAPING WORKS:
     * If a field contains commas or quotes, it's wrapped in quotes.
     * If a field contains quotes, they're doubled: "He said ""hello"""
     * 
     * @param quotes List of Quote objects to export
     * @return The filename of the created CSV file
     * @throws IOException If file writing fails
     */
    public String exportToCsv(List<Quote> quotes) throws IOException {
        // Validate input
        if (quotes == null) {
            throw new IOException("Cannot export null quote list");
        }
        
        if (quotes.isEmpty()) {
            throw new IOException("Cannot export empty quote list\n" +
                                "There are no quotes to export. Fetch some quotes first.");
        }
        
        // Generate filename with timestamp
        String timestamp = LocalDateTime.now().format(FILENAME_DATE_FORMAT);
        String filename = "quotes_" + timestamp + ".csv";
        String filepath = exportDirectory + File.separator + filename;
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(filepath))) {
            // Write CSV header row
            writer.println("id" + CSV_DELIMITER + "content" + CSV_DELIMITER + "author");
            
            // Write each quote as a CSV row
            for (Quote quote : quotes) {
                String csvRow = formatCsvRow(
                    String.valueOf(quote.getId()),
                    quote.getContent(),
                    quote.getAuthor()
                );
                writer.println(csvRow);
            }
            
            System.out.println("✓ Exported " + quotes.size() + " quote(s) to CSV: " + filename);
            return filename;
            
        } catch (IOException e) {
            throw new IOException("Failed to export quotes to CSV\n" +
                                "Target file: " + filepath + "\n" +
                                "Error: " + e.getMessage() + "\n" +
                                "Possible causes:\n" +
                                "  - Insufficient permissions to write file\n" +
                                "  - Disk is full\n" +
                                "  - File is locked by another application\n" +
                                "  - Invalid filename characters", e);
        }
    }
    
    /**
     * Formats a CSV row with proper escaping.
     * 
     * CSV ESCAPING RULES:
     * 1. If field contains comma, wrap in quotes
     * 2. If field contains quotes, double them and wrap in quotes
     * 3. If field contains newlines, wrap in quotes
     * 
     * Example: He said, "Hello" → "He said, ""Hello"""
     * 
     * @param fields Variable number of field values
     * @return Properly formatted CSV row
     */
    private String formatCsvRow(String... fields) {
        StringBuilder row = new StringBuilder();
        
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                row.append(CSV_DELIMITER);
            }
            
            String field = fields[i];
            
            // Check if field needs escaping
            if (field.contains(CSV_DELIMITER) || field.contains("\"") || field.contains("\n")) {
                // Escape quotes by doubling them
                field = field.replace("\"", "\"\"");
                // Wrap in quotes
                row.append("\"").append(field).append("\"");
            } else {
                row.append(field);
            }
        }
        
        return row.toString();
    }
    
    // ========================================================================
    // JSON EXPORT - Structured Data Format
    // ========================================================================
    
    /**
     * Exports quotes to a JSON (JavaScript Object Notation) file.
     * 
     * JSON FORMAT:
     * JSON is a structured data format widely used for APIs and data exchange.
     * It's easy for programs to parse and reasonably readable for humans.
     * 
     * OUTPUT FORMAT:
     * ```json
     * [
     *   {
     *     "id": 1,
     *     "content": "The only way to do great work is to love what you do.",
     *     "author": "Steve Jobs"
     *   },
     *   {
     *     "id": 2,
     *     "content": "Life is what happens...",
     *     "author": "John Lennon"
     *   }
     * ]
     * ```
     * 
     * FEATURES:
     * - Pretty-printed (indented) for readability
     * - Proper JSON array structure
     * - UTF-8 encoding
     * - Automatic escaping of special characters
     * 
     * USE CASES:
     * - Import into other applications
     * - API integration
     * - Backup with structure preserved
     * - Web application data source
     * 
     * @param quotes List of Quote objects to export
     * @return The filename of the created JSON file
     * @throws IOException If file writing fails
     */
    public String exportToJson(List<Quote> quotes) throws IOException {
        // Validate input
        if (quotes == null) {
            throw new IOException("Cannot export null quote list");
        }
        
        if (quotes.isEmpty()) {
            throw new IOException("Cannot export empty quote list\n" +
                                "There are no quotes to export. Fetch some quotes first.");
        }
        
        // Generate filename with timestamp
        String timestamp = LocalDateTime.now().format(FILENAME_DATE_FORMAT);
        String filename = "quotes_" + timestamp + ".json";
        String filepath = exportDirectory + File.separator + filename;
        
        try {
            // Jackson automatically converts List<Quote> to JSON array
            // SerializationFeature.INDENT_OUTPUT makes it pretty-printed
            jsonMapper.writeValue(new File(filepath), quotes);
            
            System.out.println("✓ Exported " + quotes.size() + " quote(s) to JSON: " + filename);
            return filename;
            
        } catch (IOException e) {
            throw new IOException("Failed to export quotes to JSON\n" +
                                "Target file: " + filepath + "\n" +
                                "Error: " + e.getMessage() + "\n" +
                                "Possible causes:\n" +
                                "  - Insufficient permissions to write file\n" +
                                "  - Disk is full\n" +
                                "  - File is locked by another application\n" +
                                "  - Quote data contains unserializable objects", e);
        }
    }
    
    // ========================================================================
    // TEXT EXPORT - Simple Human-Readable Format
    // ========================================================================
    
    /**
     * Exports quotes to a plain text file (TXT).
     * 
     * TEXT FORMAT:
     * Simple, human-readable format. Each quote is formatted nicely
     * with separators for easy reading.
     * 
     * OUTPUT FORMAT:
     * ```
     * ================================================================================
     * Quote #1
     * ================================================================================
     * "The only way to do great work is to love what you do."
     *   - Steve Jobs
     * 
     * ================================================================================
     * Quote #2
     * ================================================================================
     * "Life is what happens when you're busy making other plans."
     *   - John Lennon
     * ```
     * 
     * USE CASES:
     * - Reading quotes offline
     * - Printing
     * - Sharing via email or chat
     * - Simple backup
     * 
     * @param quotes List of Quote objects to export
     * @return The filename of the created text file
     * @throws IOException If file writing fails
     */
    public String exportToText(List<Quote> quotes) throws IOException {
        // Validate input
        if (quotes == null) {
            throw new IOException("Cannot export null quote list");
        }
        
        if (quotes.isEmpty()) {
            throw new IOException("Cannot export empty quote list\n" +
                                "There are no quotes to export. Fetch some quotes first.");
        }
        
        // Generate filename with timestamp
        String timestamp = LocalDateTime.now().format(FILENAME_DATE_FORMAT);
        String filename = "quotes_" + timestamp + ".txt";
        String filepath = exportDirectory + File.separator + filename;
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(filepath))) {
            // Write header
            writer.println("MOTIVATION QUOTES");
            writer.println("Exported: " + LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            writer.println("Total: " + quotes.size() + " quote(s)");
            writer.println();
            
            // Write each quote in a nice format
            for (int i = 0; i < quotes.size(); i++) {
                Quote quote = quotes.get(i);
                
                writer.println("=".repeat(80));
                writer.println("Quote #" + (i + 1) + " (ID: " + quote.getId() + ")");
                writer.println("=".repeat(80));
                writer.println("\"" + quote.getContent() + "\"");
                writer.println("  - " + quote.getAuthor());
                writer.println();
            }
            
            writer.println("=".repeat(80));
            writer.println("End of export");
            
            System.out.println("✓ Exported " + quotes.size() + " quote(s) to TXT: " + filename);
            return filename;
            
        } catch (IOException e) {
            throw new IOException("Failed to export quotes to text file\n" +
                                "Target file: " + filepath + "\n" +
                                "Error: " + e.getMessage() + "\n" +
                                "Possible causes:\n" +
                                "  - Insufficient permissions to write file\n" +
                                "  - Disk is full\n" +
                                "  - File is locked by another application", e);
        }
    }
    
    // ========================================================================
    // UTILITY METHODS
    // ========================================================================
    
    /**
     * Gets the export directory path.
     * Useful for showing users where files are saved.
     * 
     * @return The absolute path to the export directory
     */
    public String getExportDirectory() {
        return new File(exportDirectory).getAbsolutePath();
    }
    
    /**
     * Lists all exported files in the export directory.
     * 
     * @return Array of filenames in the export directory
     * @throws IOException If directory cannot be read
     */
    public String[] listExportedFiles() throws IOException {
        File dir = new File(exportDirectory);
        String[] files = dir.list();
        
        if (files == null) {
            throw new IOException("Cannot read export directory: " + exportDirectory);
        }
        
        return files;
    }
}
