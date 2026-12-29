import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * TEST: WAL Journal Mode
 * Switches an encrypted database to write-ahead logging (WAL) and
 * checks that data written in WAL mode is still there after the
 * database is closed and opened again.
 */
public class TestWalMode
{
    private static final String DB_PATH = "./unit_test_wal_mode.db";
    private static final int ROW_COUNT = 100;

    public static void run()
    {
        System.out.println("\n--- Test: WAL Journal Mode ---");
        SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);

        try
        {
            writeInWalMode();

            long rowsAfterReopen = countRowsAfterReopen();
            SqliteJdbcUnitTest.assertCondition("All rows are there after reopen", rowsAfterReopen == ROW_COUNT);
        }
        catch (Exception e)
        {
            SqliteJdbcUnitTest.assertCondition("WAL mode test failed with exception", false);
            e.printStackTrace();
        }
        finally
        {
            SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);
        }
    }

    // Creates the database, switches to WAL mode and inserts the rows.
    private static void writeInWalMode() throws Exception
    {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        try
        {
            conn = SqliteJdbcUnitTest.openDb(DB_PATH, SqliteJdbcUnitTest.PASSWORD);
            stmt = conn.createStatement();

            // The pragma answers with the journal mode that is now active
            String journalMode = null;
            rs = stmt.executeQuery("PRAGMA journal_mode = WAL");
            if (rs.next())
            {
                journalMode = rs.getString(1);
            }
            SqliteJdbcUnitTest.closeQuietly(rs);
            rs = null;

            SqliteJdbcUnitTest.assertCondition("Journal mode is switched to WAL", "wal".equalsIgnoreCase(journalMode));

            stmt.executeUpdate("CREATE TABLE log (id INTEGER PRIMARY KEY, note TEXT)");
            for (int i = 0; i < ROW_COUNT; i++)
            {
                stmt.executeUpdate("INSERT INTO log (id, note) VALUES (" + i + ", 'entry " + i + "')");
            }
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(rs);
            SqliteJdbcUnitTest.closeQuietly(stmt);
            SqliteJdbcUnitTest.closeQuietly(conn);
        }
    }

    // Opens the database again and returns the number of rows (or -1).
    private static long countRowsAfterReopen() throws Exception
    {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        try
        {
            conn = SqliteJdbcUnitTest.openDb(DB_PATH, SqliteJdbcUnitTest.PASSWORD);
            stmt = conn.createStatement();
            rs = stmt.executeQuery("SELECT count(*) FROM log");
            if (rs.next())
            {
                return rs.getLong(1);
            }
            return -1;
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(rs);
            SqliteJdbcUnitTest.closeQuietly(stmt);
            SqliteJdbcUnitTest.closeQuietly(conn);
        }
    }
}
