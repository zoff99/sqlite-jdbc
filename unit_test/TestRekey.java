import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * TEST: Change The Password (rekey)
 * Changes the password of an encrypted database with "PRAGMA rekey".
 * Afterwards only the new password may open the database.
 */
public class TestRekey
{
    private static final String DB_PATH = "./unit_test_rekey.db";
    private static final String OLD_PASSWORD = "old_password_111";
    private static final String NEW_PASSWORD = "new_password_222";

    public static void run()
    {
        System.out.println("\n--- Test: Change The Password (rekey) ---");
        SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);

        try
        {
            createAndRekey();

            boolean readWithNew = canRead(NEW_PASSWORD);
            SqliteJdbcUnitTest.assertCondition("New password can read the database", readWithNew);

            boolean readWithOld = canRead(OLD_PASSWORD);
            SqliteJdbcUnitTest.assertCondition("Old password cannot read the database", !readWithOld);
        }
        catch (Exception e)
        {
            SqliteJdbcUnitTest.assertCondition("Rekey test failed with exception", false);
            e.printStackTrace();
        }
        finally
        {
            SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);
        }
    }

    // Creates the database with the old password and changes it.
    private static void createAndRekey() throws Exception
    {
        Connection conn = null;
        Statement stmt = null;
        try
        {
            conn = SqliteJdbcUnitTest.openDb(DB_PATH, OLD_PASSWORD);
            stmt = conn.createStatement();
            stmt.executeUpdate("CREATE TABLE item (id INTEGER PRIMARY KEY, note TEXT)");
            stmt.executeUpdate("INSERT INTO item (id, note) VALUES (1, 'hello')");

            // The passwords here are fixed test values without quotes,
            // so it is safe to put them directly into the statement.
            stmt.execute("PRAGMA rekey = '" + NEW_PASSWORD + "'");
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(stmt);
            SqliteJdbcUnitTest.closeQuietly(conn);
        }
    }

    // Returns true if the stored row can be read with the given password.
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
