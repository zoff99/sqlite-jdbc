import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * TEST: Database File Is Encrypted On Disk
 * Writes a known text into an encrypted database and then reads the raw
 * file bytes. The text and the plain SQLite file header must not be
 * visible in the file.
 */
public class TestEncryptedFile
{
    private static final String DB_PATH = "./unit_test_encrypted_file.db";

    // A text that is easy to search for in the raw file bytes
    private static final String MARKER = "PLAINTEXT_MARKER_4711_DO_NOT_LEAK";

    // Every unencrypted SQLite database file starts with this text
    private static final String PLAIN_HEADER = "SQLite format 3";

    public static void run()
    {
        System.out.println("\n--- Test: Database File Is Encrypted On Disk ---");
        SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);

        try
        {
            writeMarker();

            byte[] fileBytes = Files.readAllBytes(new File(DB_PATH).toPath());
            SqliteJdbcUnitTest.assertCondition("Database file is not empty", fileBytes.length > 0);

            byte[] headerBytes = PLAIN_HEADER.getBytes(StandardCharsets.US_ASCII);
            boolean startsWithPlainHeader = (indexOf(fileBytes, headerBytes) == 0);
            SqliteJdbcUnitTest.assertCondition("File does not start with the plain SQLite header", !startsWithPlainHeader);

            byte[] markerBytes = MARKER.getBytes(StandardCharsets.US_ASCII);
            boolean markerVisible = (indexOf(fileBytes, markerBytes) >= 0);
            SqliteJdbcUnitTest.assertCondition("Stored text is not readable in the file", !markerVisible);

            String readBack = readMarker();
            SqliteJdbcUnitTest.assertCondition("Stored text is readable with the password", MARKER.equals(readBack));
        }
        catch (Exception e)
        {
            SqliteJdbcUnitTest.assertCondition("Encrypted file test failed with exception", false);
            e.printStackTrace();
        }
        finally
        {
            SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);
        }
    }

    // Creates the database and stores the marker text in it.
    private static void writeMarker() throws Exception
    {
        Connection conn = null;
        Statement stmt = null;
        try
        {
            conn = SqliteJdbcUnitTest.openDb(DB_PATH, SqliteJdbcUnitTest.PASSWORD);
            stmt = conn.createStatement();
            stmt.executeUpdate("CREATE TABLE secret (id INTEGER PRIMARY KEY, note TEXT)");
            stmt.executeUpdate("INSERT INTO secret (id, note) VALUES (1, '" + MARKER + "')");
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(stmt);
            SqliteJdbcUnitTest.closeQuietly(conn);
        }
    }

    // Opens the database again and returns the stored text (or null).
    private static String readMarker() throws Exception
    {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        try
        {
            conn = SqliteJdbcUnitTest.openDb(DB_PATH, SqliteJdbcUnitTest.PASSWORD);
            stmt = conn.createStatement();
            rs = stmt.executeQuery("SELECT note FROM secret WHERE id = 1");
            if (rs.next())
            {
                return rs.getString(1);
            }
            return null;
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(rs);
            SqliteJdbcUnitTest.closeQuietly(stmt);
            SqliteJdbcUnitTest.closeQuietly(conn);
        }
    }

    // Returns the first position of "needle" inside "haystack", or -1.
    private static int indexOf(byte[] haystack, byte[] needle)
    {
        if ((needle.length == 0) || (needle.length > haystack.length))
        {
            return -1;
        }

        int lastStart = haystack.length - needle.length;
        for (int start = 0; start <= lastStart; start++)
        {
            boolean match = true;
            for (int i = 0; i < needle.length; i++)
            {
                if (haystack[start + i] != needle[i])
                {
                    match = false;
                    break;
                }
            }

            if (match)
            {
                return start;
            }
        }
        return -1;
    }
}
