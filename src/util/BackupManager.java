package util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringJoiner;

/**
 * Handles CSV backup (export/import) for both ERP and Auth databases.
 * Creates one CSV per table so the admin can archive or restore data quickly.
 */
public class BackupManager {
    private static final String ERP_DB_URL = "jdbc:sqlite:data/erp.db";
    private static final String AUTH_DB_URL = "jdbc:sqlite:data/auth.db";

    private static final List<String> ERP_TABLE_ORDER = Arrays.asList(
            "students",
            "instructors",
            "courses",
            "sections",
            "grading_criteria",
            "enrollments",
            "grades",
            "grade_breakdown",
            "settings"
    );

    private static final List<String> AUTH_TABLE_ORDER = List.of("users");

    private BackupManager() {}

    public static BackupResult exportToCsv(File directory) {
        if (directory == null) {
            return BackupResult.failure("No directory was selected.");
        }
        if (!directory.exists() && !directory.mkdirs()) {
            return BackupResult.failure("Unable to create directory: " + directory.getAbsolutePath());
        }
        List<String> exported = new ArrayList<>();
        try (Connection erpConn = DriverManager.getConnection(ERP_DB_URL);
             Connection authConn = DriverManager.getConnection(AUTH_DB_URL)) {
            for (String table : ERP_TABLE_ORDER) {
                File target = new File(directory, "erp_" + table + ".csv");
                exportTable(erpConn, table, target);
                exported.add(target.getName());
            }
            for (String table : AUTH_TABLE_ORDER) {
                File target = new File(directory, "auth_" + table + ".csv");
                exportTable(authConn, table, target);
                exported.add(target.getName());
            }
            return BackupResult.success("Exported " + exported.size() + " tables.", exported);
        } catch (SQLException | IOException ex) {
            return BackupResult.failure("Export failed: " + ex.getMessage());
        }
    }

    public static BackupResult importFromCsv(File directory) {
        if (directory == null || !directory.isDirectory()) {
            return BackupResult.failure("Select a folder that contains the CSV files.");
        }
        try (Connection erpConn = DriverManager.getConnection(ERP_DB_URL);
             Connection authConn = DriverManager.getConnection(AUTH_DB_URL)) {
            erpConn.setAutoCommit(false);
            authConn.setAutoCommit(false);
            disableForeignKeys(erpConn, true);
            try {
                clearTables(erpConn, reverse(ERP_TABLE_ORDER));
                clearTables(authConn, reverse(AUTH_TABLE_ORDER));

                for (String table : ERP_TABLE_ORDER) {
                    File source = new File(directory, "erp_" + table + ".csv");
                    if (!source.exists()) {
                        throw new IOException("Missing CSV file: " + source.getName());
                    }
                    importTable(erpConn, table, source);
                }
                for (String table : AUTH_TABLE_ORDER) {
                    File source = new File(directory, "auth_" + table + ".csv");
                    if (!source.exists()) {
                        throw new IOException("Missing CSV file: " + source.getName());
                    }
                    importTable(authConn, table, source);
                }
                erpConn.commit();
                authConn.commit();
                return BackupResult.success("Import completed successfully.",
                        List.of("ERP + Auth data restored from CSV files."));
            } catch (Exception ex) {
                erpConn.rollback();
                authConn.rollback();
                return BackupResult.failure("Import failed: " + ex.getMessage());
            } finally {
                disableForeignKeys(erpConn, false);
            }
        } catch (SQLException ex) {
            return BackupResult.failure("Unable to open databases: " + ex.getMessage());
        }
    }

    private static void exportTable(Connection conn, String table, File file) throws SQLException, IOException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM " + table);
             BufferedWriter writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();
            writer.write(buildCsvLine(getColumnNames(meta)));
            writer.newLine();
            while (rs.next()) {
                List<String> values = new ArrayList<>();
                for (int i = 1; i <= columnCount; i++) {
                    Object value = rs.getObject(i);
                    values.add(value == null ? "" : value.toString());
                }
                writer.write(buildCsvLine(values));
                writer.newLine();
            }
        }
    }

    private static void importTable(Connection conn, String table, File file) throws IOException, SQLException {
        try (BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null) {
                return;
            }
            List<String> columns = parseCsvLine(header);
            if (columns.isEmpty()) {
                return;
            }
            String placeholders = preparePlaceholders(columns.size());
            String sql = "INSERT INTO " + table + " (" + String.join(", ", columns) + ") VALUES (" + placeholders + ")";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    List<String> values = parseCsvLine(line);
                    for (int i = 0; i < columns.size(); i++) {
                        String value = i < values.size() ? values.get(i) : "";
                        if (value == null || value.isEmpty()) {
                            pstmt.setNull(i + 1, Types.NULL);
                        } else {
                            pstmt.setString(i + 1, value);
                        }
                    }
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
            }
        }
    }

    private static List<String> getColumnNames(ResultSetMetaData meta) throws SQLException {
        List<String> columns = new ArrayList<>();
        for (int i = 1; i <= meta.getColumnCount(); i++) {
            columns.add(meta.getColumnName(i));
        }
        return columns;
    }

    private static String buildCsvLine(List<String> values) {
        StringJoiner joiner = new StringJoiner(",");
        for (String value : values) {
            joiner.add(escape(value));
        }
        return joiner.toString();
    }

    private static String escape(String value) {
        if (value == null) {
            return "\"\"";
        }
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }

    private static List<String> parseCsvLine(String line) {
        List<String> tokens = new ArrayList<>();
        if (line == null) {
            return tokens;
        }
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    tokens.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(c);
                }
            }
        }
        tokens.add(current.toString());
        return tokens;
    }

    private static void clearTables(Connection conn, List<String> tables) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            for (String table : tables) {
                stmt.executeUpdate("DELETE FROM " + table);
                if (isAutoIncrementTable(table)) {
                    stmt.execute("DELETE FROM sqlite_sequence WHERE name='" + table + "'");
                }
            }
        }
    }

    private static boolean isAutoIncrementTable(String table) {
        return switch (table) {
            case "students", "instructors", "courses", "sections",
                    "grading_criteria", "enrollments", "grades",
                    "grade_breakdown" -> true;
            default -> false;
        };
    }

    private static void disableForeignKeys(Connection conn, boolean disable) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = " + (disable ? "OFF" : "ON"));
        }
    }

    private static List<String> reverse(List<String> source) {
        List<String> reversed = new ArrayList<>(source);
        java.util.Collections.reverse(reversed);
        return reversed;
    }

    private static String preparePlaceholders(int count) {
        StringJoiner joiner = new StringJoiner(", ");
        for (int i = 0; i < count; i++) {
            joiner.add("?");
        }
        return joiner.toString();
    }

    public static class BackupResult {
        private final boolean success;
        private final String message;
        private final List<String> details;

        private BackupResult(boolean success, String message, List<String> details) {
            this.success = success;
            this.message = message;
            this.details = details;
        }

        public static BackupResult success(String message, List<String> details) {
            return new BackupResult(true, message, details);
        }

        public static BackupResult failure(String message) {
            return new BackupResult(false, message, List.of());
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public List<String> getDetails() {
            return details;
        }
    }
}

