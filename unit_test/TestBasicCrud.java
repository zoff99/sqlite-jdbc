import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * TEST: Basic CRUD Operations
 * Verifies that INSERT, SELECT, UPDATE and DELETE work on an encrypted
 * database.
 */
public class TestBasicCrud
{
    private static final String DB_PATH = "./unit_test_basic_crud.db";

    public static void run()
    {
        System.out.println("--- Test: Basic CRUD Operations ---");
        SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);

        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        try
        {
            conn = SqliteJdbcUnitTest.openDb(DB_PATH, SqliteJdbcUnitTest.PASSWORD);
            stmt = conn.createStatement();

            stmt.executeUpdate("CREATE TABLE person (id INTEGER PRIMARY KEY, name TEXT)");

            // INSERT
            int inserted = stmt.executeUpdate("INSERT INTO person (id, name) VALUES (1, 'leo')");
            SqliteJdbcUnitTest.assertCondition("Insert changes exactly 1 row", inserted == 1);

            // SELECT
            rs = stmt.executeQuery("SELECT id, name FROM person WHERE id = 1");
            boolean hasRow = rs.next();
            SqliteJdbcUnitTest.assertCondition("Select finds the inserted row", hasRow);
            if (hasRow)
            {
                SqliteJdbcUnitTest.assertCondition("Selected id matches", rs.getInt("id") == 1);
                SqliteJdbcUnitTest.assertCondition("Selected name matches", "leo".equals(rs.getString("name")));
            }
            SqliteJdbcUnitTest.closeQuietly(rs);
            rs = null;

            // UPDATE
            int updated = stmt.executeUpdate("UPDATE person SET name = 'yui' WHERE id = 1");
            SqliteJdbcUnitTest.assertCondition("Update changes exactly 1 row", updated == 1);

            rs = stmt.executeQuery("SELECT name FROM person WHERE id = 1");
            boolean hasUpdatedRow = rs.next();
            SqliteJdbcUnitTest.assertCondition("Updated row is still there", hasUpdatedRow);
            if (hasUpdatedRow)
            {
                SqliteJdbcUnitTest.assertCondition("Updated name matches", "yui".equals(rs.getString("name")));
            }
            SqliteJdbcUnitTest.closeQuietly(rs);
            rs = null;

            // DELETE
            int deleted = stmt.executeUpdate("DELETE FROM person WHERE id = 1");
            SqliteJdbcUnitTest.assertCondition("Delete changes exactly 1 row", deleted == 1);

            rs = stmt.executeQuery("SELECT count(*) FROM person");
            boolean hasCount = rs.next();
            SqliteJdbcUnitTest.assertCondition("Count query returns a row", hasCount);
            if (hasCount)
            {
                SqliteJdbcUnitTest.assertCondition("Table is empty after delete", rs.getLong(1) == 0);
            }
        }
        catch (Exception e)
        {
            SqliteJdbcUnitTest.assertCondition("Basic CRUD test failed with exception", false);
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
