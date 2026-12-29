import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * TEST: Wrong Password Is Rejected
 * An encrypted database must not be readable with a wrong password or
 * without a password. After failed attempts the right password must
 * still work.
 */
public class TestWrongPassword
{
    private static final String DB_PATH = "./unit_test_wrong_password.db";

    public static void run()
    {
        System.out.println("\n--- Test: Wrong Password Is Rejected ---");
        SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);

        try
        {
            createDb();

            boolean readWithRight = canRead(SqliteJdbcUnitTest.PASSWORD);
            SqliteJdbcUnitTest.assertCondition("Right password can read the database", readWithRight);

            boolean readWithWrong = canRead("this_is_the_wrong_password");
            SqliteJdbcUnitTest.assertCondition("Wrong password cannot read the database", !readWithWrong);

            boolean readWithSimilar = canRead(SqliteJdbcUnitTest.PASSWORD + "x");
            SqliteJdbcUnitTest.assertCondition("Almost right password cannot read the database", !readWithSimilar);

            boolean readWithoutPassword = canRead(null);
            SqliteJdbcUnitTest.assertCondition("No password cannot read the database", !readWithoutPassword);

            boolean readAgainWithRight = canRead(SqliteJdbcUnitTest.PASSWORD);
            SqliteJdbcUnitTest.assertCondition("Right password still works after failed attempts", readAgainWithRight);
        }
        catch (Exception e)
        {
            SqliteJdbcUnitTest.assertCondition("Wrong password test failed with exception", false);
            e.printStackTrace();
        }
        finally
        {
            SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);
        }
    }

    // Creates an encrypted database with one row.
    private static void createDb() throws Exception
    {
        Connection conn = null;
        Statement stmt = null;
        try
        {
            conn = SqliteJdbcUnitTest.openDb(DB_PATH, SqliteJdbcUnitTest.PASSWORD);
            stmt = conn.createStatement();
            stmt.executeUpdate("CREATE TABLE item (id INTEGER PRIMARY KEY, note TEXT)");
            stmt.executeUpdate("INSERT INTO item (id, note) VALUES (1, 'hello')");
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(stmt);
            SqliteJdbcUnitTest.closeQuietly(conn);
        }
    }

    // Returns true if the stored row can be read with the given password.
    // A wrong password makes either the open or the first query fail,
    // both cases count as "cannot read".
    private static boolean canRead(String password)
    {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        try
        {
            conn = SqliteJdbcUnitTest.openDb(DB_PATH, password);
            stmt = conn.createStatement();
            rs = stmt.executeQuery("SELECT note FROM item WHERE id = 1");
            if (rs.next())
            {
                return "hello".equals(rs.getString(1));
            }
            return false;
        }
        catch (Exception e)
        {
            return false;
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(rs);
            SqliteJdbcUnitTest.closeQuietly(stmt);
            SqliteJdbcUnitTest.closeQuietly(conn);
        }
    }
}
