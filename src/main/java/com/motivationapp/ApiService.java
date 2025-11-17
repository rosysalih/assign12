package com.motivationapp;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;
import java.net.UnknownHostException;
import java.net.SocketTimeoutException;

/**
 * ============================================================================
 * ApiService - HTTP Client for Quotable.io API
 * ============================================================================
 * 
 * PURPOSE:
 * This class handles all communication with the external quotable.io API.
 * It fetches random motivational quotes and parses the JSON responses.
 * 
 * RESPONSIBILITIES:
 * - Make HTTP GET requests to the quotable.io API
 * - Parse JSON responses to extract quote data
 * - Handle network errors and API failures gracefully
 * - Validate JSON structure and required fields
 * - Convert JSON data into Quote objects
 * 
 * API DETAILS:
 * - Endpoint: https://api.quotable.io/random
 * - Method: GET
 * - Response Format: JSON
 * - Required Fields: "content" (quote text), "author" (author name)
 * - Optional Fields: _id, tags, length, dateAdded, etc.
 * 
 * LIBRARIES USED:
 * - OkHttp: Modern HTTP client for making requests
 * - Jackson: JSON parsing library (industry standard)
 * 
 * ERROR HANDLING:
 * All network and JSON errors are caught and wrapped in IOException with
 * detailed, user-friendly error messages explaining what went wrong.
 * 
 * ============================================================================
 */
public class ApiService {
    
    // ========================================================================
    // CONSTANTS - API Configuration
    // ========================================================================
    
    /**
     * The API endpoint URL for fetching random quotes.
     * This is a free public API that doesn't require authentication.
     */
    private static final String API_URL = "https://api.quotable.io/random";
    
    /**
     * HTTP request timeout in seconds.
     * If the API doesn't respond within this time, the request fails.
     */
    private static final int TIMEOUT_SECONDS = 10;
    
    // ========================================================================
    // INSTANCE VARIABLES
    // ========================================================================
    
    /**
     * HTTP client for making network requests.
     * OkHttp is efficient and handles connection pooling automatically.
     */
    private final OkHttpClient client;
    
    /**
     * JSON parser for converting JSON text to Java objects.
     * Jackson ObjectMapper is thread-safe and reusable.
     */
    private final ObjectMapper mapper;
    
    // ========================================================================
    // CONSTRUCTOR
    // ========================================================================
    
    /**
     * Constructor - Initializes the HTTP client and JSON parser.
     * 
     * WHAT THIS DOES:
     * 1. Creates an OkHttpClient for making HTTP requests
     * 2. Creates a Jackson ObjectMapper for parsing JSON
     * 
     * Both objects are reusable and thread-safe, so we create them once
     * and use them for all API calls.
     * 
     * OKHTTP CLIENT:
     * OkHttp handles connection pooling, retries, and other optimizations
     * automatically. We use the default configuration which is suitable
     * for most use cases.
     * 
     * JACKSON OBJECTMAPPER:
     * ObjectMapper can parse JSON strings into Java objects and vice versa.
     * It's configured with sensible defaults.
     */
    public ApiService() {
        this.client = new OkHttpClient();
        this.mapper = new ObjectMapper();
    }
    
    // ========================================================================
    // API REQUEST METHODS
    // ========================================================================
    
    /**
     * Fetches a random quote from the quotable.io API.
     * 
     * HOW THIS WORKS (Step-by-step):
     * 
     * STEP 1 - BUILD THE REQUEST:
     * Create an HTTP GET request object with the API URL. This doesn't
     * send the request yet, just prepares it.
     * 
     * STEP 2 - EXECUTE THE REQUEST:
     * Send the request over the network and wait for response. The 
     * try-with-resources automatically closes the response to prevent leaks.
     * 
     * STEP 3 - CHECK STATUS CODE:
     * HTTP status codes indicate success or failure:
     * - 200-299: Success
     * - 400-499: Client error (bad request, not found, etc.)
     * - 500-599: Server error (API is down or having issues)
     * 
     * STEP 4 - EXTRACT RESPONSE BODY:
     * The response body contains the JSON data. We read it as a string.
     * 
     * STEP 5 - PARSE JSON:
     * Use helper method to extract quote fields from JSON string.
     * 
     * NETWORK COMMUNICATION:
     * The actual HTTP request looks like this:
     * ```
     * GET /random HTTP/1.1
     * Host: api.quotable.io
     * ```
     * 
     * The API responds with JSON like:
     * ```json
     * {
     *   "_id": "abc123",
     *   "content": "The quote text here",
     *   "author": "Author Name",
     *   "tags": ["inspirational"],
     *   "length": 42
     * }
     * ```
     * 
     * ERROR HANDLING:
     * This method catches and wraps different types of errors:
     * - UnknownHostException: Can't find api.quotable.io (DNS failure or no internet)
     * - SocketTimeoutException: Request took too long (API is slow/down)
     * - IOException: Network error, connection failed, etc.
     * 
     * Each error gets a specific, user-friendly message explaining the issue.
     * 
     * @return A Quote object with content and author populated from API
     * @throws IOException If network request fails, API returns error, or JSON is invalid
     */
    public Quote fetchRandomQuote() throws IOException {
        try {
            // STEP 1: Build the HTTP GET request
            // Request.Builder uses the builder pattern to construct the request
            Request request = new Request.Builder()
                    .url(API_URL)  // Set the URL to call
                    .get()          // Specify GET method (default, but explicit is clear)
                    .build();       // Create the final Request object
            
            // STEP 2: Execute the request and get response
            // try-with-resources ensures response is closed even if exception occurs
            try (Response response = client.newCall(request).execute()) {
                
                // STEP 3: Check HTTP status code
                if (!response.isSuccessful()) {
                    // Not a 2xx success code - something went wrong
                    int code = response.code();
                    String errorMsg = "API request failed with HTTP status " + code + "\n";
                    
                    // Provide specific guidance based on status code
                    if (code == 404) {
                        errorMsg += "Error: API endpoint not found (404)\n" +
                                  "The API URL may have changed.";
                    } else if (code >= 500) {
                        errorMsg += "Error: API server error (" + code + ")\n" +
                                  "The quotable.io server is experiencing issues.\n" +
                                  "Please try again later.";
                    } else if (code == 429) {
                        errorMsg += "Error: Too many requests (429)\n" +
                                  "Rate limit exceeded. Please wait before trying again.";
                    } else {
                        errorMsg += "Error: Request failed\n" +
                                  "Check your internet connection and try again.";
                    }
                    
                    throw new IOException(errorMsg);
                }
                
                // STEP 4: Extract the response body
                if (response.body() == null) {
                    throw new IOException("API response body is null\n" +
                                        "The server responded but sent no data.\n" +
                                        "This is unexpected for the quotable.io API.");
                }
                
                // Read the response body as a string (this is the JSON)
                String jsonResponse = response.body().string();
                
                // Validate that we got some content
                if (jsonResponse == null || jsonResponse.trim().isEmpty()) {
                    throw new IOException("API response is empty\n" +
                                        "The server responded but the content is blank.");
                }
                
                // STEP 5: Parse the JSON and extract quote data
                return parseQuoteFromJson(jsonResponse);
            }
            
        } catch (UnknownHostException e) {
            // DNS lookup failed - can't find api.quotable.io
            throw new IOException("Cannot reach api.quotable.io\n" +
                                "Possible causes:\n" +
                                "  - No internet connection\n" +
                                "  - DNS server is down\n" +
                                "  - Firewall blocking the connection\n" +
                                "  - Invalid proxy settings\n\n" +
                                "Original error: " + e.getMessage(), e);
                                
        } catch (SocketTimeoutException e) {
            // Request timed out - API is too slow or unreachable
            throw new IOException("Request timed out\n" +
                                "The API server did not respond in time.\n" +
                                "Possible causes:\n" +
                                "  - Slow internet connection\n" +
                                "  - API server is overloaded\n" +
                                "  - Network congestion\n\n" +
                                "Original error: " + e.getMessage(), e);
                                
        } catch (IOException e) {
            // General network error
            throw new IOException("Network error while fetching quote\n" +
                                "Failed to connect to quotable.io API.\n" +
                                "Please check your internet connection and try again.\n\n" +
                                "Original error: " + e.getMessage(), e);
        }
    }
    
    // ========================================================================
    // JSON PARSING METHODS
    // ========================================================================
    
    /**
     * Parses a JSON string and extracts the "content" and "author" fields.
     * 
     * HOW JSON PARSING WORKS:
     * 
     * JSON (JavaScript Object Notation) is a text format for data exchange.
     * Example JSON from quotable.io:
     * ```json
     * {
     *   "_id": "abc123",
     *   "content": "The only way to do great work is to love what you do.",
     *   "author": "Steve Jobs",
     *   "tags": ["inspirational", "work"],
     *   "length": 52
     * }
     * ```
     * 
     * PARSING PROCESS:
     * 
     * STEP 1 - PARSE TO TREE:
     * Jackson's ObjectMapper converts the JSON string into a tree structure
     * (JsonNode). Think of it like a tree of nested objects.
     * 
     * STEP 2 - NAVIGATE THE TREE:
     * We use .get("fieldName") to access specific fields by name.
     * This returns a JsonNode for that field, or null if it doesn't exist.
     * 
     * STEP 3 - EXTRACT VALUES:
     * We call .asText() to convert the JsonNode to a String.
     * Other methods: .asInt(), .asBoolean(), .asDouble(), etc.
     * 
     * STEP 4 - VALIDATE:
     * We check if required fields exist and aren't null or empty.
     * Missing fields cause descriptive errors.
     * 
     * STEP 5 - CREATE OBJECT:
     * Build and return a Quote object with the extracted data.
     * 
     * WHY USE JsonNode vs POJO Mapping?
     * JsonNode gives us fine control and better error messages.
     * We can validate each field and provide specific feedback.
     * Direct POJO mapping (like fetchRandomQuoteAuto) is simpler but
     * less flexible for error handling.
     * 
     * EXPECTED JSON STRUCTURE:
     * ```json
     * {
     *   "_id": "...",           // Unique quote ID (we don't use this)
     *   "content": "...",       // REQUIRED: The quote text
     *   "author": "...",        // REQUIRED: The author name
     *   "tags": [...],          // Optional: Categories
     *   "authorSlug": "...",    // Optional: URL-friendly author name
     *   "length": 123,          // Optional: Character count
     *   "dateAdded": "...",     // Optional: When added to API
     *   "dateModified": "..."   // Optional: Last modified date
     * }
     * ```
     * 
     * ERROR CASES:
     * - JSON is malformed (syntax error): Jackson throws exception
     * - "content" field is missing: We throw descriptive IOException
     * - "author" field is missing: We throw descriptive IOException
     * - Field is null: We treat as missing and throw IOException
     * - Field is empty string: We accept it (API might return this)
     * 
     * @param json The JSON string received from the API
     * @return A Quote object with content and author populated
     * @throws IOException If JSON is invalid or required fields are missing
     */
    private Quote parseQuoteFromJson(String json) throws IOException {
        try {
            // STEP 1: Parse the JSON string into a tree structure
            // This validates JSON syntax and creates navigable tree
            JsonNode rootNode = mapper.readTree(json);
            
            // STEP 2 & 3: Extract and validate the "content" field
            JsonNode contentNode = rootNode.get("content");
            
            // Check if field exists
            if (contentNode == null || contentNode.isNull()) {
                throw new IOException("JSON parsing error: 'content' field is missing or null\n" +
                                    "The API response doesn't contain the required quote text.\n" +
                                    "JSON received: " + json.substring(0, Math.min(100, json.length())) + "...");
            }
            
            // Convert to string
            String content = contentNode.asText();
            
            // Validate it's not empty
            if (content.trim().isEmpty()) {
                throw new IOException("JSON parsing error: 'content' field is empty\n" +
                                    "The quote text is blank.");
            }
            
            // STEP 2 & 3: Extract and validate the "author" field
            JsonNode authorNode = rootNode.get("author");
            
            // Check if field exists
            if (authorNode == null || authorNode.isNull()) {
                throw new IOException("JSON parsing error: 'author' field is missing or null\n" +
                                    "The API response doesn't contain the author name.\n" +
                                    "JSON received: " + json.substring(0, Math.min(100, json.length())) + "...");
            }
            
            // Convert to string
            String author = authorNode.asText();
            
            // Validate it's not empty
            if (author.trim().isEmpty()) {
                throw new IOException("JSON parsing error: 'author' field is empty\n" +
                                    "The author name is blank.");
            }
            
            // STEP 4: Create and return a new Quote object
            return new Quote(content, author);
            
        } catch (IOException e) {
            // Rethrow IOException (our validation errors)
            throw e;
            
        } catch (Exception e) {
            // Catch any other exceptions (Jackson parsing errors, etc.)
            throw new IOException("Failed to parse JSON response\n" +
                                "The API returned data in an unexpected format.\n" +
                                "Error details: " + e.getMessage() + "\n" +
                                "JSON received: " + json.substring(0, Math.min(200, json.length())) + "...", e);
        }
    }
    
    // ========================================================================
    // ALTERNATIVE PARSING METHOD (FOR REFERENCE)
    // ========================================================================
    
    /**
     * Alternative method: Automatically parse the entire JSON into a Quote object.
     * 
     * HOW THIS DIFFERS FROM fetchRandomQuote():
     * 
     * The main fetchRandomQuote() method uses manual field extraction for:
     * - Better error messages (we can tell exactly which field is missing)
     * - Field validation (we can check for empty values)
     * - Flexibility (we can ignore extra fields or handle structure changes)
     * 
     * This alternative method uses Jackson's automatic mapping:
     * - Simpler code (one line to parse)
     * - Less flexible (field names must match exactly)
     * - Generic error messages (harder to debug)
     * 
     * HOW AUTOMATIC MAPPING WORKS:
     * Jackson looks at the Quote class and tries to match JSON field names
     * to Java field names (or setter methods). For example:
     * - JSON "content" → Quote.setContent()
     * - JSON "author" → Quote.setAuthor()
     * 
     * This method is kept for educational purposes to show the difference
     * between manual and automatic JSON parsing approaches.
     * 
     * @return A Quote object parsed from the API response
     * @throws IOException If the request or parsing fails
     */
    public Quote fetchRandomQuoteAuto() throws IOException {
        Request request = new Request.Builder()
                .url(API_URL)
                .get()
                .build();
        
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("API request failed with status code: " + response.code());
            }
            
            if (response.body() == null) {
                throw new IOException("API response body is null");
            }
            
            String jsonResponse = response.body().string();
            
            // Jackson automatically maps JSON fields to Quote object fields
            return mapper.readValue(jsonResponse, Quote.class);
        }
    }
}
