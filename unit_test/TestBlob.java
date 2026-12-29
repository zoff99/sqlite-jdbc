import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Arrays;

/**
 * TEST: Binary Data (BLOB)
 * Stores binary data of different sizes and checks that exactly the
 * same bytes are read back.
 */
public class TestBlob
{
    private static final String DB_PATH = "./unit_test_blob.db";

    // Size of the large test blob: 1 MB
    private static final int LARGE_BLOB_SIZE = 1024 * 1024;

    public static void run()
    {
        System.out.println("\n--- Test: Binary Data (BLOB) ---");
        SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);

        Connection conn = null;
        Statement stmt = null;
        try
        {
            conn = SqliteJdbcUnitTest.openDb(DB_PATH, SqliteJdbcUnitTest.PASSWORD);
            stmt = conn.createStatement();
            stmt.executeUpdate("CREATE TABLE files (id INTEGER PRIMARY KEY, data BLOB)");

            // A small blob that contains every possible byte value
            byte[] allByteValues = new byte[256];
            for (int i = 0; i < allByteValues.length; i++)
            {
                allByteValues[i] = (byte) i;
            }
            storeBlob(conn, 1, allByteValues);
            byte[] readAllByteValues = loadBlob(conn, 1);
            SqliteJdbcUnitTest.assertCondition("Blob with all byte values is read back unchanged", Arrays.equals(allByteValues, readAllByteValues));

            // An empty blob
            byte[] empty = new byte[0];
            storeBlob(conn, 2, empty);
            byte[] readEmpty = loadBlob(conn, 2);
            boolean emptyIsEmpty = (readEmpty != null) && (readEmpty.length == 0);
            SqliteJdbcUnitTest.assertCondition("Empty blob is read back as empty array", emptyIsEmpty);

            // A large blob with a repeating pattern
            byte[] large = new byte[LARGE_BLOB_SIZE];
            for (int i = 0; i < large.length; i++)
            {
                large[i] = (byte) (i % 251);
            }
            storeBlob(conn, 3, large);
            byte[] readLarge = loadBlob(conn, 3);
            SqliteJdbcUnitTest.assertCondition("1 MB blob is read back unchanged", Arrays.equals(large, readLarge));
        }
        catch (Exception e)
        {
            SqliteJdbcUnitTest.assertCondition("Blob test failed with exception", false);
            e.printStackTrace();
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(stmt);
            SqliteJdbcUnitTest.closeQuietly(conn);
            SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);
        }
    }

    // Stores one blob under the given id.
    private static void storeBlob(Connection conn, int id, byte[] data) throws Exception
    {
        PreparedStatement insert = null;
        try
        {
            insert = conn.prepareStatement("INSERT INTO files (id, data) VALUES (?, ?)");
            insert.setInt(1, id);
            insert.setBytes(2, data);
            insert.executeUpdate();
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(insert);
        }
    }

    // Loads the blob stored under the given id (or null if not found).
    private static byte[] loadBlob(Connection conn, int id) throws Exception
    {
        PreparedStatement select = null;
        ResultSet rs = null;
        try
        {
            select = conn.prepareStatement("SELECT data FROM files WHERE id = ?");
            select.setInt(1, id);
            rs = select.executeQuery();
            if (rs.next())
            {
                return rs.getBytes(1);
            }
            return null;
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(rs);
            SqliteJdbcUnitTest.closeQuietly(select);
        }
    }
}
