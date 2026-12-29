import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * TEST: Concurrent Inserts
 * Several threads write to the same encrypted database at the same
 * time. Every thread uses its own connection. No insert may be lost
 * and no thread may fail.
 */
public class TestConcurrentInserts
{
    private static final String DB_PATH = "./unit_test_concurrent_inserts.db";
    private static final int THREAD_COUNT = 4;
    private static final int ROWS_PER_THREAD = 50;

    // How long a connection waits for a lock held by another thread
    private static final int BUSY_TIMEOUT_MS = 30000;

    // How long the test waits for one worker thread to finish
    private static final long JOIN_TIMEOUT_MS = 120000;

    public static void run()
    {
        System.out.println("\n--- Test: Concurrent Inserts ---");
        SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);

        try
        {
            createTable();

            final AtomicInteger errorCount = new AtomicInteger(0);
            Thread[] workers = new Thread[THREAD_COUNT];

            for (int t = 0; t < THREAD_COUNT; t++)
            {
                final int threadNumber = t;
                workers[t] = new Thread(new Runnable()
                {
                    @Override
                    public void run()
                    {
                        insertRows(threadNumber, errorCount);
                    }
                });
                workers[t].start();
            }

            boolean allFinished = true;
            for (int t = 0; t < THREAD_COUNT; t++)
            {
                workers[t].join(JOIN_TIMEOUT_MS);
                if (workers[t].isAlive())
                {
                    allFinished = false;
                }
            }

            SqliteJdbcUnitTest.assertCondition("All worker threads finished", allFinished);
            SqliteJdbcUnitTest.assertCondition("No worker thread had an error", errorCount.get() == 0);

            long expectedRows = (long) THREAD_COUNT * ROWS_PER_THREAD;
            SqliteJdbcUnitTest.assertCondition("No insert was lost", countRows() == expectedRows);
        }
        catch (Exception e)
        {
            SqliteJdbcUnitTest.assertCondition("Concurrent inserts test failed with exception", false);
            e.printStackTrace();
        }
        finally
        {
            SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);
        }
    }

    private static void createTable() throws Exception
    {
        Connection conn = null;
        Statement stmt = null;
        try
        {
            conn = SqliteJdbcUnitTest.openDb(DB_PATH, SqliteJdbcUnitTest.PASSWORD);
            stmt = conn.createStatement();
            stmt.executeUpdate("CREATE TABLE entries (id INTEGER PRIMARY KEY AUTOINCREMENT, thread INTEGER, n INTEGER)");
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(stmt);
            SqliteJdbcUnitTest.closeQuietly(conn);
        }
    }

    // Runs in a worker thread: inserts the rows of one thread.
    // Errors are counted, they never leave this method.
    private static void insertRows(int threadNumber, AtomicInteger errorCount)
    {
        Connection conn = null;
        Statement stmt = null;
        PreparedStatement insert = null;
        try
        {
            conn = SqliteJdbcUnitTest.openDb(DB_PATH, SqliteJdbcUnitTest.PASSWORD);

            stmt = conn.createStatement();
            stmt.execute("PRAGMA busy_timeout = " + BUSY_TIMEOUT_MS);

            insert = conn.prepareStatement("INSERT INTO entries (thread, n) VALUES (?, ?)");
            for (int n = 0; n < ROWS_PER_THREAD; n++)
            {
                insert.setInt(1, threadNumber);
                insert.setInt(2, n);
                insert.executeUpdate();
            }
        }
        catch (Exception e)
        {
            errorCount.incrementAndGet();
            System.out.println(">> worker " + threadNumber + " error: " + SqliteJdbcUnitTest.getRootCauseMessage(e));
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(insert);
            SqliteJdbcUnitTest.closeQuietly(stmt);
            SqliteJdbcUnitTest.closeQuietly(conn);
        }
    }

    // Returns the number of rows in the table (or -1).
    private static long countRows() throws Exception
    {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        try
        {
            conn = SqliteJdbcUnitTest.openDb(DB_PATH, SqliteJdbcUnitTest.PASSWORD);
            stmt = conn.createStatement();
            rs = stmt.executeQuery("SELECT count(*) FROM entries");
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
