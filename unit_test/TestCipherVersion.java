import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * TEST: SQLCipher Is Present
 * Verifies that the native library really contains SQLCipher.
 * A plain SQLite library gives no answer to "PRAGMA cipher_version",
 * so this test fails when a library without encryption is packaged.
 */
public class TestCipherVersion
{
    private static final String DB_PATH = "./unit_test_cipher_version.db";

    public static void run()
    {
        System.out.println("\n--- Test: SQLCipher Is Present ---");
        SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);

        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        try
        {
            conn = SqliteJdbcUnitTest.openDb(DB_PATH, SqliteJdbcUnitTest.PASSWORD);
            stmt = conn.createStatement();

            // SQLCipher version
            String cipherVersion = null;
            rs = stmt.executeQuery("PRAGMA cipher_version");
            if (rs.next())
            {
                cipherVersion = rs.getString(1);
            }
            SqliteJdbcUnitTest.closeQuietly(rs);
            rs = null;

            System.out.println(">> cipher_version: " + cipherVersion);
            boolean hasCipherVersion = (cipherVersion != null) && (!cipherVersion.isEmpty());
            SqliteJdbcUnitTest.assertCondition("PRAGMA cipher_version returns a version", hasCipherVersion);

            // SQLite version
            String sqliteVersion = null;
            rs = stmt.executeQuery("SELECT sqlite_version()");
            if (rs.next())
            {
                sqliteVersion = rs.getString(1);
            }

            System.out.println(">> sqlite_version: " + sqliteVersion);
            boolean hasSqliteVersion = (sqliteVersion != null) && (!sqliteVersion.isEmpty());
            SqliteJdbcUnitTest.assertCondition("sqlite_version() returns a version", hasSqliteVersion);
        }
        catch (Exception e)
        {
            SqliteJdbcUnitTest.assertCondition("Cipher version test failed with exception", false);
            e.printStackTrace();
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(rs);
            SqliteJdbcUnitTest.closeQuietly(stmt);
            SqliteJdbcUnitTest.closeQuietly(conn);
            SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);
        }
    }
}
