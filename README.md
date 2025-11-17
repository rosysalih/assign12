# Motivation Quote App

A Java console application that fetches random quotes from **https://api.quotable.io/random** and stores them in a SQLite database.

## What It Does

- Fetches random motivational quotes from the Quotable API
- Extracts **`content`** (quote text) and **`author`** (who said it) from JSON
- Stores quotes in a SQLite database (`quotes.db`) using JDBC
- Interactive menu to view, manage, and export quotes

## Features

- Fetch and save random quotes
- View all stored quotes
- Export to CSV, JSON, and TXT formats
- Professional error handling
- Comprehensive code documentation

## Project Structure

```
assign12/
├── src/main/java/com/motivationapp/
│   ├── Quote.java                 # Data model
│   ├── ApiService.java            # HTTP & JSON handling
│   ├── DatabaseManager.java       # SQLite operations
│   ├── FileExportService.java     # Export functionality
│   └── MotivationQuoteApp.java    # Main application
├── pom.xml                        # Maven dependencies
├── schema.sql                     # Database schema
└── quotes.db                      # SQLite database (auto-created)
```

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- Internet connection (for API calls)

## How to Build

```powershell
mvn clean compile
```

## How to Run

```powershell
mvn exec:java
```

Or build a JAR:
```powershell
mvn clean package
java -jar target/motivation-quote-app.jar
```

## Menu

```
╔════════════════════════════════════╗
║   Welcome to Motivation Quote App! ║
╠════════════════════════════════════╣
║ 1. Get a new random quote          ║
║ 2. View all stored quotes          ║
║ 3. Show database stats             ║
║ 4. Export all quotes to CSV        ║
║ 5. Export all quotes to JSON       ║
║ 6. Export all quotes to TXT        ║
║ 7. Show export directory           ║
║ 0. Exit                            ║
╚════════════════════════════════════╝
```

## How It Works

### API Request
- **Endpoint**: `https://api.quotable.io/random`
- **Method**: GET
- **Library**: OkHttp for HTTP requests

```java
// Makes HTTP GET request
Request request = new Request.Builder()
    .url("https://api.quotable.io/random")
    .build();
Response response = client.newCall(request).execute();
```

### JSON Parsing
- **Library**: Jackson ObjectMapper
- **Fields extracted**: `content` and `author`

```java
// Parse JSON and extract fields
ObjectMapper mapper = new ObjectMapper();
JsonNode root = mapper.readTree(jsonResponse);
String content = root.get("content").asText();  // Quote text
String author = root.get("author").asText();    // Author name
```

Example JSON response:
```json
{
  "content": "The happiness of your life depends upon the quality of your thoughts.",
  "author": "Marcus Aurelius",
  "tags": ["wisdom"]
}
```

### JDBC Database Operations
- **Database**: SQLite (`quotes.db`)
- **Driver**: SQLite JDBC
- **Table**: `quotes` with fields: id, content, author, created_at

```java
// Connect to database
Connection conn = DriverManager.getConnection("jdbc:sqlite:quotes.db");

// Insert quote using PreparedStatement (prevents SQL injection)
String sql = "INSERT INTO quotes (content, author) VALUES (?, ?)";
PreparedStatement pstmt = conn.prepareStatement(sql);
pstmt.setString(1, quote.getContent());
pstmt.setString(2, quote.getAuthor());
pstmt.executeUpdate();
```

Database schema:
```sql
CREATE TABLE quotes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    content TEXT NOT NULL,
    author TEXT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

## Database Access

**Option 1: Automatic** (Recommended)
- Database created automatically on first run at `quotes.db`

**Option 2: DB Browser for SQLite**
1. Download from https://sqlitebrowser.org/
2. Open `quotes.db` file
3. View and query data

**Option 3: Command Line**
```powershell
sqlite3 quotes.db
SELECT * FROM quotes;

## Refreshing Data

Each time you select "Get a new random quote" (Option 1):
- Makes a fresh API call
- Receives a different random quote
- Saves it to the database
- Your collection grows over time

The API has 2,000+ quotes, so you'll rarely see duplicates.
## Dependencies

Defined in `pom.xml`:
- **OkHttp 4.9.3** - HTTP client
- **Jackson 2.13.5** - JSON parsing
- **SQLite JDBC 3.36.0.3** - Database driver

## Error Handling
The application handles:
- **Network errors**: No internet, timeouts, DNS failures
- **API errors**: HTTP 404, 429, 500+ status codes
- **JSON errors**: Missing fields, malformed responses
- **Database errors**: Connection failures, SQL exceptions
- **Export errors**: File I/O issues, permission problems

All errors show user-friendly messages with troubleshooting tips.

## Level 2 Features
- SQL schema documentation in `schema.sql`
- Enhanced error handling with specific messages
- 1000+ lines of educational code comments
- Database indexes for performance
- Timestamp tracking for all quotes
## Level 3 Features

- Export to CSV (Excel-compatible)
- Export to JSON (structured data)
- Export to TXT (human-readable)
- Professional menu UI with box-drawing characters
- Timestamped export filenames
- Modular architecture for easy extension

## Project Files

| File | Purpose |
|------|---------|
| `Quote.java` | POJO model with id, content, author |
| `ApiService.java` | HTTP client and JSON parser |
| `DatabaseManager.java` | SQLite CRUD operations |
| `FileExportService.java` | CSV/JSON/TXT export |
| `MotivationQuoteApp.java` | Main application with menu |
| `schema.sql` | Database schema documentation |
| `pom.xml` | Maven dependencies |

## Documentation

- `README.md` - This file
## Example Workflow

```
1. Run application → mvn exec:java
2. Select "1" → Fetches "Success is not final..." by Winston Churchill
3. Quote displayed and saved to database
4. Select "2" → View all saved quotes
5. Select "4" → Export to CSV in exports/ folder
6. Open exports/quotes_20241116_143022.csv in Excel

## Troubleshooting

**"No internet connection"**
- Check your network connection
- Verify you can access api.quotable.io

**"Database error"**
- Check file permissions for quotes.db
- Ensure disk space available

## Architecture

Three-layer design:
- **Presentation**: MotivationQuoteApp (UI/menu)
- **Service**: ApiService, FileExportService (business logic)
- **Data**: DatabaseManager (persistence)
## License

Educational project for CSC385 Assignment 12
