package com.mycompany.oop.core.finals.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Purpose: Thread-safe RFC-4180 CSV table storage helper under the local {@code data/} directory.
 *
 * OOP Pillars & Concepts Used:
 * - Encapsulation: Private static constants ({@code DATA_DIR}, {@code LOCK}), private constructor
 *   to prevent instantiation, and private {@code parseCsv(String)} helper.
 * - Abstraction: Hides file I/O, synchronization locking, ID generation, and CSV quoting/parsing
 *   behind high-level table operations ({@code ensureTable}, {@code readAllRows}, {@code writeAllRows}).
 */
public final class CsvStorage { // Final utility class providing synchronized CSV table persistence

    private static final Path DATA_DIR = Paths.get("data"); // [OOP: Encapsulation] Root directory path for CSV table files
    private static final Object LOCK = new Object(); // [OOP: Encapsulation] Synchronization monitor for thread-safe file access

    private CsvStorage() { // [OOP: Encapsulation] Private constructor prevents instantiation of this static utility class
    }

    public static void ensureTable(String fileName, String[] headers) throws SQLException { // [OOP: Abstraction] Ensures the CSV file and header row exist
        synchronized (LOCK) { // Acquires lock to serialize file creation across threads
            try { // Starts I/O block
                if (!Files.exists(DATA_DIR)) { // Checks whether the data directory exists
                    Files.createDirectories(DATA_DIR); // Creates the data directory if missing
                }
                Path file = DATA_DIR.resolve(fileName); // Resolves target CSV file path inside data/
                if (!Files.exists(file)) { // Checks whether the CSV file exists
                    Files.writeString(file, toCsvLine(headers) + System.lineSeparator(), StandardCharsets.UTF_8); // Creates file with CSV header line
                }
            } catch (IOException e) { // Catches file-system errors
                throw new SQLException("Failed to initialize CSV table " + fileName + ": " + e.getMessage(), e); // Wraps IOException in SQLException for DAO compatibility
            }
        }
    }

    public static List<String[]> readAllRows(String fileName, String[] headers) throws SQLException { // [OOP: Abstraction] Reads all data rows (excluding header) from a CSV table
        synchronized (LOCK) { // Acquires lock for thread-safe read
            ensureTable(fileName, headers); // Guarantees the file exists before reading
            Path file = DATA_DIR.resolve(fileName); // Resolves target CSV file path
            try { // Starts file-read block
                String content = Files.readString(file, StandardCharsets.UTF_8); // Reads entire CSV file as UTF-8 text
                List<String[]> parsed = parseCsv(content); // Parses raw text into rows of fields
                if (parsed.isEmpty()) { // Checks if the file had no rows
                    return new ArrayList<>(); // Returns an empty list
                }
                // Skip header row
                return new ArrayList<>(parsed.subList(1, parsed.size())); // Returns all rows after the header row
            } catch (IOException e) { // Catches read errors
                throw new SQLException("Failed to read CSV table " + fileName + ": " + e.getMessage(), e); // Wraps IOException in SQLException
            }
        }
    }

    public static void writeAllRows(String fileName, String[] headers, List<String[]> rows) throws SQLException { // [OOP: Abstraction] Overwrites a CSV table with headers and data rows
        synchronized (LOCK) { // Acquires lock for thread-safe write
            ensureTable(fileName, headers); // Guarantees the data directory and file exist
            Path file = DATA_DIR.resolve(fileName); // Resolves target CSV file path
            StringBuilder sb = new StringBuilder(); // Builds the full CSV file content
            sb.append(toCsvLine(headers)).append(System.lineSeparator()); // Appends the serialized header row
            for (String[] row : rows) { // Iterates over each data row
                sb.append(toCsvLine(row)).append(System.lineSeparator()); // Appends the serialized data row
            }
            try { // Starts file-write block
                Files.writeString(file, sb.toString(), StandardCharsets.UTF_8); // Writes the serialized CSV content to disk
            } catch (IOException e) { // Catches write errors
                throw new SQLException("Failed to write CSV table " + fileName + ": " + e.getMessage(), e); // Wraps IOException in SQLException
            }
        }
    }

    public static int nextIntId(List<String[]> rows, int idCol) { // Computes the next auto-increment int ID from existing rows
        int max = 0; // Tracks the highest existing ID
        for (String[] row : rows) { // Scans all rows
            if (row.length > idCol && !row[idCol].isEmpty()) { // Ensures the ID column exists and is non-empty
                int val = Integer.parseInt(row[idCol]); // Parses the current row's ID
                if (val > max) { // Checks if this ID is larger than current max
                    max = val; // Updates max
                }
            }
        }
        return max + 1; // Returns the next sequential ID
    }

    public static long nextLongId(List<String[]> rows, int idCol) { // Computes the next auto-increment long ID from existing rows
        long max = 0; // Tracks the highest existing ID
        for (String[] row : rows) { // Scans all rows
            if (row.length > idCol && !row[idCol].isEmpty()) { // Ensures the ID column exists and is non-empty
                long val = Long.parseLong(row[idCol]); // Parses the current row's ID as long
                if (val > max) { // Checks if this ID is larger than current max
                    max = val; // Updates max
                }
            }
        }
        return max + 1; // Returns the next sequential long ID
    }

    public static String str(Object val) { // Null-safe helper converting an object to its string representation
        return val == null ? "" : val.toString(); // Returns empty string for null, otherwise val.toString()
    }

    public static Integer parseNullableInt(String s) { // Parses a nullable Integer from a CSV field
        return (s == null || s.isEmpty()) ? null : Integer.parseInt(s); // Returns null if blank, otherwise parsed Integer
    }

    public static Long parseNullableLong(String s) { // Parses a nullable Long from a CSV field
        return (s == null || s.isEmpty()) ? null : Long.parseLong(s); // Returns null if blank, otherwise parsed Long
    }

    public static LocalDateTime parseNullableDateTime(String s) { // Parses a nullable LocalDateTime from a CSV field
        return (s == null || s.isEmpty()) ? null : LocalDateTime.parse(s); // Returns null if blank, otherwise parsed LocalDateTime
    }

    public static String toCsvLine(String[] fields) { // Serializes an array of fields into an RFC-4180 CSV line
        StringBuilder sb = new StringBuilder(); // Accumulates the formatted CSV line
        for (int i = 0; i < fields.length; i++) { // Iterates over each field
            if (i > 0) { // Checks if a comma separator is needed
                sb.append(','); // Appends comma delimiter between fields
            }
            String f = fields[i] == null ? "" : fields[i]; // Treats null field as empty string
            boolean needsQuotes = f.indexOf(',') >= 0 || f.indexOf('"') >= 0 // Checks for comma or quote characters
                    || f.indexOf('\n') >= 0 || f.indexOf('\r') >= 0; // Checks for newline or carriage-return characters
            if (needsQuotes) { // Wraps field in double quotes when required by RFC-4180
                sb.append('"'); // Appends opening quote
                for (int j = 0; j < f.length(); j++) { // Scans each character of the field
                    char c = f.charAt(j); // Reads current character
                    if (c == '"') { // Checks for embedded double quote
                        sb.append("\"\""); // Escapes double quote as ""
                    } else { // Handles normal characters
                        sb.append(c); // Appends character as-is
                    }
                }
                sb.append('"'); // Appends closing quote
            } else { // Handles simple fields that do not need quoting
                sb.append(f); // Appends field directly
            }
        }
        return sb.toString(); // Returns the completed CSV line
    }

    private static List<String[]> parseCsv(String content) { // [OOP: Encapsulation] Private RFC-4180 CSV parser
        List<String[]> rows = new ArrayList<>(); // Stores all parsed rows
        if (content == null || content.isEmpty()) { // Returns early on null or empty input
            return rows; // Returns empty row list
        }
        List<String> currentRow = new ArrayList<>(); // Accumulates fields for the current row
        StringBuilder field = new StringBuilder(); // Accumulates characters for the current field
        boolean inQuotes = false; // Tracks whether parser is inside a quoted field

        for (int i = 0; i < content.length(); i++) { // Iterates over every character in the CSV content
            char c = content.charAt(i); // Reads current character
            if (inQuotes) { // Handles characters inside double-quoted fields
                if (c == '"') { // Checks for quote character
                    if (i + 1 < content.length() && content.charAt(i + 1) == '"') { // Checks for escaped "" quote pair
                        field.append('"'); // Appends literal quote character
                        i++; // Skips the second quote of the pair
                    } else { // Handles closing quote
                        inQuotes = false; // Exits quoted mode
                    }
                } else { // Handles regular characters inside quotes
                    field.append(c); // Appends character to current field
                }
            } else { // Handles characters outside quotes
                if (c == '"') { // Checks for opening quote
                    inQuotes = true; // Enters quoted mode
                } else if (c == ',') { // Checks for field delimiter
                    currentRow.add(field.toString()); // Saves completed field to currentRow
                    field.setLength(0); // Resets field buffer
                } else if (c == '\r') { // Checks for CR or CRLF line ending
                    if (i + 1 < content.length() && content.charAt(i + 1) == '\n') { // Checks for following LF in CRLF
                        i++; // Consumes LF as part of CRLF
                    }
                    currentRow.add(field.toString()); // Saves final field of the row
                    field.setLength(0); // Resets field buffer
                    if (!(currentRow.size() == 1 && currentRow.get(0).isEmpty())) { // Skips completely blank lines
                        rows.add(currentRow.toArray(new String[0])); // Adds completed row to result list
                    }
                    currentRow.clear(); // Resets currentRow for the next line
                } else if (c == '\n') { // Checks for LF line ending
                    currentRow.add(field.toString()); // Saves final field of the row
                    field.setLength(0); // Resets field buffer
                    if (!(currentRow.size() == 1 && currentRow.get(0).isEmpty())) { // Skips completely blank lines
                        rows.add(currentRow.toArray(new String[0])); // Adds completed row to result list
                    }
                    currentRow.clear(); // Resets currentRow for the next line
                } else { // Handles ordinary unquoted characters
                    field.append(c); // Appends character to current field
                }
            }
        }
        if (field.length() > 0 || !currentRow.isEmpty()) { // Flushes any trailing row without a final newline
            currentRow.add(field.toString()); // Adds the last field
            if (!(currentRow.size() == 1 && currentRow.get(0).isEmpty())) { // Skips trailing empty line
                rows.add(currentRow.toArray(new String[0])); // Adds the final row
            }
        }
        return rows; // Returns all parsed CSV rows
    }
}
