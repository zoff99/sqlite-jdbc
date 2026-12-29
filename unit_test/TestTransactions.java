import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * TEST: Transactions
 * Verifies that COMMIT keeps changes and ROLLBACK discards them.
 */
public class TestTransactions
{
    private static final String DB_PATH = "./unit_test_transactions.db";

    public static void run()
    {
        System.out.println("\n--- Test: Transactions ---");
        SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);

        Connection conn = null;
        Statement stmt = null;
        try
        {
            conn = SqliteJdbcUnitTest.openDb(DB_PATH, SqliteJdbcUnitTest.PASSWORD);
            stmt = conn.createStatement();
            stmt.executeUpdate("CREATE TABLE account (id INTEGER PRIMARY KEY, balance INTEGER)");

            // From here on changes are only kept after commit()
            conn.setAutoCommit(false);

            // COMMIT keeps the row
            stmt.executeUpdate("INSERT INTO account (id, balance) VALUES (1, 100)");
            conn.commit();
            SqliteJdbcUnitTest.assertCondition("Row is there after commit", countRows(stmt) == 1);

            // ROLLBACK discards an insert
            stmt.executeUpdate("INSERT INTO account (id, balance) VALUES (2, 200)");
            SqliteJdbcUnitTest.assertCondition("Row is visible inside the transaction", countRows(stmt) == 2);
            conn.rollback();
            SqliteJdbcUnitTest.assertCondition("Inserted row is gone after rollback", countRows(stmt) == 1);

            // ROLLBACK discards an update
            stmt.executeUpdate("UPDATE account SET balance = 999 WHERE id = 1");
            conn.rollback();
            SqliteJdbcUnitTest.assertCondition("Update is undone after rollback", readBalance(stmt) == 100);

            // ROLLBACK discards a delete
            stmt.executeUpdate("DELETE FROM account");
            conn.rollback();
            SqliteJdbcUnitTest.assertCondition("Delete is undone after rollback", countRows(stmt) == 1);

            conn.setAutoCommit(true);
        }
        catch (Exception e)
        {
            SqliteJdbcUnitTest.assertCondition("Transactions test failed with exception", false);
            e.printStackTrace();
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(stmt);
            SqliteJdbcUnitTest.closeQuietly(conn);
            SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);
        }
    }

    // Returns the number of rows in the account table (or -1).
    private static long countRows(Statement stmt) throws Exception
    {
        ResultSet rs = null;
        try
        {
            rs = stmt.executeQuery("SELECT count(*) FROM account");
            if (rs.next())
            {
                return rs.getLong(1);
            }
            return -1;
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(rs);
        }
    }

    // Returns the balance of account 1 (or -1 if it does not exist).
    private static long readBalance(Statement stmt) throws Exception
    {
        ResultSet rs = null;
        try
        {
            rs = stmt.executeQuery("SELECT balance FROM account WHERE id = 1");
            if (rs.next())
            {
                return rs.getLong(1);
            }
            return -1;
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(rs);
        }
    }
}
