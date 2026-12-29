import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * SQLite JDBC (SQLCipher) Plain Java Unit Test Runner
 *
 * This is the main entry point. It runs all test suites and prints the
 * final summary. Common helper methods are defined here and used by all
 * individual test files. No external test library is needed.
 *
 * Every test suite uses its own database file, so the suites do not
 * depend on each other.
 */
public class SqliteJdbcUnitTest
{
    // Global test result counters (accessible from all test classes)
    public static int passed = 0;
    public static int failed = 0;

    // Password used for the encrypted test databases
    public static final String PASSWORD = "secure_test_password_123!";

    public static void main(String[] args)
    {
        System.out.println("========================================");
        System.out.println(" SQLite JDBC Plain Java Unit Tests");
        System.out.println("========================================\n");

        // =============================================
        // Run all test suites
        // =============================================
        TestBasicCrud.run();
        TestCipherVersion.run();
        TestEncryptedFile.run();
        TestWrongPassword.run();
        TestRekey.run();
        TestPreparedStatement.run();
        TestBlob.run();
        TestSpecialCharacters.run();
        TestTransactions.run();
        TestBoundaryValues.run();
        TestWalMode.run();
        TestInvalidOperations.run();
        TestConcurrentInserts.run();

        // Print final summary
        System.out.println("\n========================================");
        System.out.println(" TEST SUMMARY");
        System.out.println("========================================");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);

        if (failed > 0)
        {
            System.exit(1);
        }
    }

    // =========================================================================
    // HELPER: Simple assertion without external libraries
    // Prints [PASS] in green or [FAIL] in red and increments global counters.
    // =========================================================================
    public static synchronized void assertCondition(String testName, boolean condition)
    {
        if (condition)
        {
            System.out.println("\u001B[32m[PASS]\u001B[0m " + testName);
            passed++;
        }
        else
        {
            System.out.println("\u001B[31m[FAIL]\u001B[0m " + testName);
            failed++;
        }
    }

    // =========================================================================
    // HELPER: Get root cause message from an exception chain
    // Walks the cause chain to find the deepest error message.
    // =========================================================================
    public static String getRootCauseMessage(Throwable t)
    {
        Throwable cause = t;
        while (cause.getCause() != null)
        {
            cause = cause.getCause();
        }

        if (cause.getMessage() == null)
        {
            return "";
        }
        return cause.getMessage();
    }

    // =========================================================================
    // HELPER: Open a database file.
    // With a password the database is encrypted with SQLCipher.
    // With password == null the database is opened without a key.
    // =========================================================================
    public static Connection openDb(String dbPath, String password) throws SQLException
    {
        String url = "jdbc:sqlite:" + dbPath;
        if (password == null)
        {
            return DriverManager.getConnection(url);
        }
        return DriverManager.getConnection(url, null, password);
    }

    // =========================================================================
    // HELPER: Close a connection, statement or result set and ignore errors.
    // Safe to call with null.
    // =========================================================================
    public static void closeQuietly(AutoCloseable resource)
    {
        if (resource == null)
        {
            return;
        }

        try
        {
            resource.close();
        }
        catch (Exception ignored)
        {
            // nothing useful can be done here
        }
    }

    // =========================================================================
    // HELPER: Delete a database file and the helper files SQLite may
    // create next to it (write-ahead log, shared memory, journal).
    // =========================================================================
    public static void deleteDbFiles(String dbPath)
    {
        new File(dbPath).delete();
        new File(dbPath + "-wal").delete();
        new File(dbPath + "-shm").delete();
        new File(dbPath + "-journal").delete();
    }
}
