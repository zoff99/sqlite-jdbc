import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * TEST: Special Characters
 * Stores texts with Unicode, quotes and control characters, and uses a
 * password with special characters. Everything must be read back
 * exactly as it was written.
 */
public class TestSpecialCharacters
{
    private static final String DB_PATH = "./unit_test_special_characters.db";

    // A password with quotes, spaces, umlauts and other symbols
    private static final String SPECIAL_PASSWORD = "pass ' \" ; \\ äöü § $ % & / ( ) = ? * + 日本";

    private static final String[] TEXTS = new String[]
    {
        "plain ascii",
        "umlauts äöüÄÖÜß",
        "japanese 日本語のテキスト",
        "emoji 😀🚀",
        "single ' quote and double \" quote",
        "sql '; DROP TABLE texts; --",
        "tab\tand\nnewline",
        "backslash \\ and percent % and underscore _",
        ""
    };

    public static void run()
    {
        System.out.println("\n--- Test: Special Characters ---");
        SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);

        try
        {
            writeTexts();
            readAndCheckTexts();
        }
        catch (Exception e)
        {
            SqliteJdbcUnitTest.assertCondition("Special characters test failed with exception", false);
            e.printStackTrace();
        }
        finally
        {
            SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);
        }
    }

    // Creates the database and stores all test texts.
    private static void writeTexts() throws Exception
    {
        Connection conn = null;
        Statement stmt = null;
        PreparedStatement insert = null;
        try
        {
            conn = SqliteJdbcUnitTest.openDb(DB_PATH, SPECIAL_PASSWORD);
            stmt = conn.createStatement();
            stmt.executeUpdate("CREATE TABLE texts (id INTEGER PRIMARY KEY, note TEXT)");

            insert = conn.prepareStatement("INSERT INTO texts (id, note) VALUES (?, ?)");
            for (int i = 0; i < TEXTS.length; i++)
            {
                insert.setInt(1, i);
                insert.setString(2, TEXTS[i]);
                insert.executeUpdate();
            }
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(insert);
            SqliteJdbcUnitTest.closeQuietly(stmt);
            SqliteJdbcUnitTest.closeQuietly(conn);
        }
    }

    // Opens the database again with the special password and compares
    // every stored text with the original.
    private static void readAndCheckTexts() throws Exception
    {
        Connection conn = null;
        PreparedStatement select = null;
        Statement countStmt = null;
        ResultSet rs = null;
        try
        {
            conn = SqliteJdbcUnitTest.openDb(DB_PATH, SPECIAL_PASSWORD);
            SqliteJdbcUnitTest.assertCondition("Database reopens with special character password", conn != null);

            select = conn.prepareStatement("SELECT note FROM texts WHERE id = ?");
            for (int i = 0; i < TEXTS.length; i++)
            {
                select.setInt(1, i);
                rs = select.executeQuery();

                String readBack = null;
                if (rs.next())
                {
                    readBack = rs.getString(1);
                }
                SqliteJdbcUnitTest.closeQuietly(rs);
                rs = null;

                SqliteJdbcUnitTest.assertCondition("Text " + i + " is read back unchanged", TEXTS[i].equals(readBack));
            }

            // The table must have survived the "DROP TABLE" text above
            countStmt = conn.createStatement();
            rs = countStmt.executeQuery("SELECT count(*) FROM texts");
            long count = -1;
            if (rs.next())
            {
                count = rs.getLong(1);
            }
            SqliteJdbcUnitTest.assertCondition("All texts are still in the table", count == TEXTS.length);
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(rs);
            SqliteJdbcUnitTest.closeQuietly(countStmt);
            SqliteJdbcUnitTest.closeQuietly(select);
            SqliteJdbcUnitTest.closeQuietly(conn);
        }
    }
}
