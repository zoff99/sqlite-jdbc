import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Types;

/**
 * TEST: Prepared Statements
 * Binds values of different types to a prepared statement and checks
 * that the same values are read back. Also checks SQL NULL handling.
 */
public class TestPreparedStatement
{
    private static final String DB_PATH = "./unit_test_prepared_statement.db";

    public static void run()
    {
        System.out.println("\n--- Test: Prepared Statements ---");
        SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);

        Connection conn = null;
        Statement stmt = null;
        PreparedStatement insert = null;
        PreparedStatement select = null;
        ResultSet rs = null;
        try
        {
            conn = SqliteJdbcUnitTest.openDb(DB_PATH, SqliteJdbcUnitTest.PASSWORD);
            stmt = conn.createStatement();
            stmt.executeUpdate("CREATE TABLE typed (id INTEGER PRIMARY KEY, i INTEGER, l INTEGER, d REAL, s TEXT)");

            insert = conn.prepareStatement("INSERT INTO typed (id, i, l, d, s) VALUES (?, ?, ?, ?, ?)");

            // Row 1: a value in every column
            insert.setInt(1, 1);
            insert.setInt(2, 42);
            insert.setLong(3, 5000000000L);
            insert.setDouble(4, 2.5);
            insert.setString(5, "hello");
            int insertedFirst = insert.executeUpdate();
            SqliteJdbcUnitTest.assertCondition("Insert of typed row changes 1 row", insertedFirst == 1);

            // Row 2: SQL NULL in every value column
            insert.setInt(1, 2);
            insert.setNull(2, Types.INTEGER);
            insert.setNull(3, Types.INTEGER);
            insert.setNull(4, Types.REAL);
            insert.setString(5, null);
            int insertedSecond = insert.executeUpdate();
            SqliteJdbcUnitTest.assertCondition("Insert of NULL row changes 1 row", insertedSecond == 1);

            select = conn.prepareStatement("SELECT i, l, d, s FROM typed WHERE id = ?");

            // Read row 1
            select.setInt(1, 1);
            rs = select.executeQuery();
            boolean hasFirst = rs.next();
            SqliteJdbcUnitTest.assertCondition("Typed row is found", hasFirst);
            if (hasFirst)
            {
                SqliteJdbcUnitTest.assertCondition("int value matches", rs.getInt("i") == 42);
                SqliteJdbcUnitTest.assertCondition("long value matches", rs.getLong("l") == 5000000000L);
                SqliteJdbcUnitTest.assertCondition("double value matches", rs.getDouble("d") == 2.5);
                SqliteJdbcUnitTest.assertCondition("String value matches", "hello".equals(rs.getString("s")));
            }
            SqliteJdbcUnitTest.closeQuietly(rs);
            rs = null;

            // Read row 2
            select.setInt(1, 2);
            rs = select.executeQuery();
            boolean hasSecond = rs.next();
            SqliteJdbcUnitTest.assertCondition("NULL row is found", hasSecond);
            if (hasSecond)
            {
                SqliteJdbcUnitTest.assertCondition("NULL String is read as null", rs.getString("s") == null);

                rs.getLong("l");
                SqliteJdbcUnitTest.assertCondition("NULL number is reported by wasNull()", rs.wasNull());
            }
            SqliteJdbcUnitTest.closeQuietly(rs);
            rs = null;

            // Read a row that does not exist
            select.setInt(1, 999);
            rs = select.executeQuery();
            SqliteJdbcUnitTest.assertCondition("Unknown id returns no row", !rs.next());
        }
        catch (Exception e)
        {
            SqliteJdbcUnitTest.assertCondition("Prepared statement test failed with exception", false);
            e.printStackTrace();
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(rs);
            SqliteJdbcUnitTest.closeQuietly(select);
            SqliteJdbcUnitTest.closeQuietly(insert);
            SqliteJdbcUnitTest.closeQuietly(stmt);
            SqliteJdbcUnitTest.closeQuietly(conn);
            SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);
        }
    }
}
