import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * TEST: Invalid Operations
 * Wrong usage must end in an SQLException. It must never crash the
 * Java process and must not damage the connection.
 */
public class TestInvalidOperations
{
    private static final String DB_PATH = "./unit_test_invalid_operations.db";

    public static void run()
    {
        System.out.println("\n--- Test: Invalid Operations ---");
        SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);

        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        try
        {
            conn = SqliteJdbcUnitTest.openDb(DB_PATH, SqliteJdbcUnitTest.PASSWORD);
            stmt = conn.createStatement();
            stmt.executeUpdate("CREATE TABLE item (id INTEGER PRIMARY KEY, note TEXT NOT NULL)");
            stmt.executeUpdate("INSERT INTO item (id, note) VALUES (1, 'hello')");

            SqliteJdbcUnitTest.assertCondition("Invalid SQL throws SQLException", updateThrows(stmt, "THIS IS NOT SQL"));
            SqliteJdbcUnitTest.assertCondition("Unknown table throws SQLException", updateThrows(stmt, "INSERT INTO no_such_table (id) VALUES (1)"));
            SqliteJdbcUnitTest.assertCondition("Unknown column throws SQLException", updateThrows(stmt, "UPDATE item SET no_such_column = 1"));
            SqliteJdbcUnitTest.assertCondition("Duplicate primary key throws SQLException", updateThrows(stmt, "INSERT INTO item (id, note) VALUES (1, 'again')"));
            SqliteJdbcUnitTest.assertCondition("NULL in NOT NULL column throws SQLException", updateThrows(stmt, "INSERT INTO item (id, note) VALUES (2, NULL)"));

            // Reading a column that is not in the result
            rs = stmt.executeQuery("SELECT id, note FROM item WHERE id = 1");
            boolean hasRow = rs.next();
            SqliteJdbcUnitTest.assertCondition("Row is found before column checks", hasRow);
            if (hasRow)
            {
                SqliteJdbcUnitTest.assertCondition("Unknown column name throws SQLException", getStringByNameThrows(rs, "no_such_column"));
                SqliteJdbcUnitTest.assertCondition("Column index 99 throws SQLException", getStringByIndexThrows(rs, 99));
                SqliteJdbcUnitTest.assertCondition("Column index 0 throws SQLException", getStringByIndexThrows(rs, 0));
            }
            SqliteJdbcUnitTest.closeQuietly(rs);
            rs = null;

            // After all these errors the connection must still work
            rs = stmt.executeQuery("SELECT count(*) FROM item");
            long count = -1;
            if (rs.next())
            {
                count = rs.getLong(1);
            }
            SqliteJdbcUnitTest.closeQuietly(rs);
            rs = null;
            SqliteJdbcUnitTest.assertCondition("Connection still works after errors", count == 1);

            // Using a closed connection
            conn.close();
            SqliteJdbcUnitTest.assertCondition("Connection reports closed", conn.isClosed());
            SqliteJdbcUnitTest.assertCondition("Closed connection throws SQLException", prepareThrows(conn, "SELECT 1"));

            // Closing twice must be harmless
            boolean secondCloseIsFine = true;
            try
            {
                conn.close();
            }
            catch (Exception e)
            {
                secondCloseIsFine = false;
            }
            SqliteJdbcUnitTest.assertCondition("Closing a connection twice is harmless", secondCloseIsFine);
        }
        catch (Exception e)
        {
            SqliteJdbcUnitTest.assertCondition("Invalid operations test failed with exception", false);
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

    // Returns true if running the statement throws an SQLException.
    private static boolean updateThrows(Statement stmt, String sql)
    {
        try
        {
            stmt.executeUpdate(sql);
            return false;
        }
        catch (SQLException e)
        {
            return true;
        }
    }

    // Returns true if preparing the statement throws an SQLException.
    private static boolean prepareThrows(Connection conn, String sql)
    {
        PreparedStatement prepared = null;
        try
        {
            prepared = conn.prepareStatement(sql);
            return false;
        }
        catch (SQLException e)
        {
            return true;
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(prepared);
        }
    }

    // Returns true if reading the named column throws an SQLException.
    private static boolean getStringByNameThrows(ResultSet rs, String columnName)
    {
        try
        {
            rs.getString(columnName);
            return false;
        }
        catch (SQLException e)
        {
            return true;
        }
    }

    // Returns true if reading the column at the index throws an SQLException.
    private static boolean getStringByIndexThrows(ResultSet rs, int columnIndex)
    {
        try
        {
            rs.getString(columnIndex);
            return false;
        }
        catch (SQLException e)
        {
            return true;
        }
    }
}
