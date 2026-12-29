import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * TEST: Boundary Values
 * Stores the smallest and largest int, long and double values and
 * checks that they are read back without any change.
 */
public class TestBoundaryValues
{
    private static final String DB_PATH = "./unit_test_boundary_values.db";

    public static void run()
    {
        System.out.println("\n--- Test: Boundary Values ---");
        SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);

        Connection conn = null;
        Statement stmt = null;
        try
        {
            conn = SqliteJdbcUnitTest.openDb(DB_PATH, SqliteJdbcUnitTest.PASSWORD);
            stmt = conn.createStatement();
            stmt.executeUpdate("CREATE TABLE numbers (id INTEGER PRIMARY KEY, l INTEGER, d REAL)");

            // long values, read back with getLong()
            long[] longValues = new long[]
            {
                Long.MIN_VALUE,
                -1L,
                0L,
                1L,
                Long.MAX_VALUE
            };
            for (int i = 0; i < longValues.length; i++)
            {
                int id = 100 + i;
                storeLong(conn, id, longValues[i]);
                long readBack = loadLong(conn, id);
                SqliteJdbcUnitTest.assertCondition("long " + longValues[i] + " is read back unchanged", readBack == longValues[i]);
            }

            // int values, read back with getInt()
            int[] intValues = new int[]
            {
                Integer.MIN_VALUE,
                -1,
                0,
                1,
                Integer.MAX_VALUE
            };
            for (int i = 0; i < intValues.length; i++)
            {
                int id = 200 + i;
                storeLong(conn, id, intValues[i]);
                int readBack = loadInt(conn, id);
                SqliteJdbcUnitTest.assertCondition("int " + intValues[i] + " is read back unchanged", readBack == intValues[i]);
            }

            // double values, read back with getDouble()
            double[] doubleValues = new double[]
            {
                -Double.MAX_VALUE,
                -1.5,
                0.0,
                Double.MIN_VALUE,
                Double.MAX_VALUE
            };
            for (int i = 0; i < doubleValues.length; i++)
            {
                int id = 300 + i;
                storeDouble(conn, id, doubleValues[i]);
                double readBack = loadDouble(conn, id);
                SqliteJdbcUnitTest.assertCondition("double " + doubleValues[i] + " is read back unchanged", readBack == doubleValues[i]);
            }
        }
        catch (Exception e)
        {
            SqliteJdbcUnitTest.assertCondition("Boundary values test failed with exception", false);
            e.printStackTrace();
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(stmt);
            SqliteJdbcUnitTest.closeQuietly(conn);
            SqliteJdbcUnitTest.deleteDbFiles(DB_PATH);
        }
    }

    private static void storeLong(Connection conn, int id, long value) throws Exception
    {
        PreparedStatement insert = null;
        try
        {
            insert = conn.prepareStatement("INSERT INTO numbers (id, l) VALUES (?, ?)");
            insert.setInt(1, id);
            insert.setLong(2, value);
            insert.executeUpdate();
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(insert);
        }
    }

    private static void storeDouble(Connection conn, int id, double value) throws Exception
    {
        PreparedStatement insert = null;
        try
        {
            insert = conn.prepareStatement("INSERT INTO numbers (id, d) VALUES (?, ?)");
            insert.setInt(1, id);
            insert.setDouble(2, value);
            insert.executeUpdate();
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(insert);
        }
    }

    private static long loadLong(Connection conn, int id) throws Exception
    {
        PreparedStatement select = null;
        ResultSet rs = null;
        try
        {
            select = conn.prepareStatement("SELECT l FROM numbers WHERE id = ?");
            select.setInt(1, id);
            rs = select.executeQuery();
            if (!rs.next())
            {
                throw new Exception("row " + id + " not found");
            }
            return rs.getLong(1);
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(rs);
            SqliteJdbcUnitTest.closeQuietly(select);
        }
    }

    private static int loadInt(Connection conn, int id) throws Exception
    {
        PreparedStatement select = null;
        ResultSet rs = null;
        try
        {
            select = conn.prepareStatement("SELECT l FROM numbers WHERE id = ?");
            select.setInt(1, id);
            rs = select.executeQuery();
            if (!rs.next())
            {
                throw new Exception("row " + id + " not found");
            }
            return rs.getInt(1);
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(rs);
            SqliteJdbcUnitTest.closeQuietly(select);
        }
    }

    private static double loadDouble(Connection conn, int id) throws Exception
    {
        PreparedStatement select = null;
        ResultSet rs = null;
        try
        {
            select = conn.prepareStatement("SELECT d FROM numbers WHERE id = ?");
            select.setInt(1, id);
            rs = select.executeQuery();
            if (!rs.next())
            {
                throw new Exception("row " + id + " not found");
            }
            return rs.getDouble(1);
        }
        finally
        {
            SqliteJdbcUnitTest.closeQuietly(rs);
            SqliteJdbcUnitTest.closeQuietly(select);
        }
    }
}
