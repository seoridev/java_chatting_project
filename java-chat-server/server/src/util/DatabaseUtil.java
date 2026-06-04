package util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.StringWriter;
import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

/**
 * Oracle 전용 DB 유틸
 * - SELECT → List<Map<String,Object>>
 * - INSERT/UPDATE/DELETE → boolean
 * - exists/existsRow 지원
 */
public class DatabaseUtil {

    // ====== 연결 정보 ======
    private static final String URL = System.getenv().getOrDefault("CHAT_DB_URL", "jdbc:oracle:thin:@localhost:1521:xe");
    private static final String USER = System.getenv().getOrDefault("CHAT_DB_USER", "C##PROJECT_USER");
    private static final String PASSWORD = System.getenv().getOrDefault("CHAT_DB_PASSWORD", "");

    // ====== 커넥션 ======
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // ====== 공통 exists (단일 컬럼) ======
    public boolean exists(String table, String column, String value) {
        String sql = "SELECT 1 FROM " + table + " WHERE " + column + " = ? FETCH FIRST 1 ROWS ONLY";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("[DB EXISTS ERROR] " + e.getMessage());
            return false;
        }
    }

    // ====== 공통 exists (개선, NULL/대소문 옵션) ======
    public boolean exists(String table, String column, String value, boolean caseInsensitive) {
        String sql;
        boolean bind = true;
        if (value == null) {
            sql = "SELECT 1 FROM " + table + " WHERE " + column + " IS NULL FETCH FIRST 1 ROWS ONLY";
            bind = false;
        } else {
            String L = caseInsensitive ? "UPPER(" + column + ")" : column;
            String R = caseInsensitive ? "UPPER(?)" : "?";
            sql = "SELECT 1 FROM " + table + " WHERE " + L + " = " + R + " FETCH FIRST 1 ROWS ONLY";
        }

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (bind) ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("[DB EXISTS (IMPROVED) ERROR] " + e.getMessage());
            return false;
        }
    }

    // ====== 공통 existsRow (다중 컬럼 AND) ======
    public boolean existsRow(String table, List<String> columns, List<Object> values) {
        if (columns == null || values == null || columns.isEmpty() || values.isEmpty())
            throw new IllegalArgumentException("columns/values must not be empty");
        if (columns.size() != values.size())
            throw new IllegalArgumentException("columns and values size mismatch");

        StringBuilder where = new StringBuilder();
        for (int i = 0; i < columns.size(); i++) {
            if (i > 0) where.append(" AND ");
            Object v = values.get(i);
            where.append(columns.get(i)).append(v == null ? " IS NULL" : " = ?");
        }

        String sql = "SELECT 1 FROM " + table + " WHERE " + where + " FETCH FIRST 1 ROWS ONLY";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            int idx = 1;
            for (Object v : values) {
                if (v != null) setParam(ps, idx++, v);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("[DB EXISTS ROW ERROR] " + e.getMessage());
            return false;
        }
    }

    // ====== INSERT (다중 컬럼) ======
    public boolean insertRow(String table, List<String> columns, List<Object> values) {
        if (columns == null || values == null || columns.isEmpty() || values.isEmpty())
            throw new IllegalArgumentException("columns/values must not be empty");
        if (columns.size() != values.size())
            throw new IllegalArgumentException("columns and values size mismatch");

        String placeholders = String.join(", ", Collections.nCopies(columns.size(), "?"));
        String cols = String.join(", ", columns);
        String sql = "INSERT INTO " + table + " (" + cols + ") VALUES (" + placeholders + ")";

        System.out.println("[DEBUG SQL INSERT] " + sql + " | " + values);

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            conn.setAutoCommit(true);
            for (int i = 0; i < values.size(); i++) {
                setParam(ps, i + 1, values.get(i));
            }
            int rows = ps.executeUpdate();
            System.out.println("[DB INSERT SUCCESS] " + rows + " rows");
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("[DB INSERT ROW ERROR] " + e.getMessage());
            return false;
        }
    }

    // ====== SELECT → List<Map<String,Object>> ======
    
    public List<Map<String, Object>> select(String sql) {
        System.out.println("[DEBUG SELECT SQL] " + sql);
        List<Map<String, Object>> list = new ArrayList<>();

        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            ResultSetMetaData md = rs.getMetaData();
            int c = md.getColumnCount();

            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();

                for (int i = 1; i <= c; i++) {
                    String col = md.getColumnName(i);
                    int type = md.getColumnType(i);

                    Object value;
                    
                    //BLOB 처리

                    if (type == Types.BLOB) {
                        Blob blob = rs.getBlob(i);
                        if (blob != null) {
                            try (InputStream is = blob.getBinaryStream();
                                 ByteArrayOutputStream buffer = new ByteArrayOutputStream()) {

                                byte[] temp = new byte[4096];
                                int read;
                                while ((read = is.read(temp)) != -1) {
                                    buffer.write(temp, 0, read);
                                }
                                

                                value = buffer.toByteArray();  // byte[]
                            }
                        } else {
                            value = null;
                        }
                    }
                    //CLOB / NCLOB 처리
                    
                    else if (type == Types.CLOB || type == Types.NCLOB) {

                        Clob clob = rs.getClob(i);

                        if (clob != null) {
                            try (Reader reader = clob.getCharacterStream();
                                 StringWriter writer = new StringWriter()) {

                                char[] buf = new char[2048];
                                int len;

                                while ((len = reader.read(buf)) != -1) {
                                    writer.write(buf, 0, len);
                                }

                                value = writer.toString();  // ⭐ CLOB → String 변환 완료
                            }
                        } else {
                            value = null;
                        }
                    }
                    
                    //기타 처리
                    
                    else {
                        value = rs.getObject(i);
                    }

                    row.put(col, value);
                }

                list.add(row);
            }

        } catch (SQLException|IOException e) {
            e.printStackTrace();
        }

        return list;
    }
    
 // ====== SELECT ONE (1행만 조회) ======
    public Map<String, Object> selectOne(String sql) {
        List<Map<String, Object>> list = select(sql);
        if (list == null || list.isEmpty()) return null;
        return list.get(0);
    }


//    public List<Map<String, Object>> select(String sql) {
//        System.out.println("[DEBUG SELECT SQL] " + sql);
//        List<Map<String, Object>> list = new ArrayList<>();
//        try (Connection conn = getConnection();
//             Statement st = conn.createStatement();
//             ResultSet rs = st.executeQuery(sql)) {
//            ResultSetMetaData md = rs.getMetaData();
//            int c = md.getColumnCount();
//            while (rs.next()) {
//                Map<String, Object> row = new LinkedHashMap<>();
//                for (int i = 1; i <= c; i++) {
//                    row.put(md.getColumnName(i), rs.getObject(i));
//                }
//                list.add(row);
//            }
//        } catch (SQLException e) {
//            System.err.println("[DB SELECT ERROR] " + e.getMessage());
//        }
//        return list;
//    }

    // ====== UPDATE/DELETE 실행 ======
    public boolean executeUpdate(String sql) {
        System.out.println("[DEBUG SQL UPDATE] " + sql);
        try (Connection conn = getConnection();
             Statement st = conn.createStatement()) {
            int rows = st.executeUpdate(sql);
            System.out.println("[DB UPDATE SUCCESS] " + rows + " rows");
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("[DB UPDATE ERROR] " + e.getMessage());
            return false;
        }
    }

    // ====== 임의 SQL 실행 (SELECT/비SELECT 모두) ======
    public boolean executeQuery(String sql) {
        System.out.println("[DEBUG SQL EXECUTE] " + sql);
        try (Connection conn = getConnection();
             Statement st = conn.createStatement()) {
            boolean hasRS = st.execute(sql);
            if (hasRS) {
                try (ResultSet rs = st.getResultSet()) {
                    ResultSetMetaData md = rs.getMetaData();
                    int c = md.getColumnCount();
                    System.out.println("============ RESULT ============");
                    while (rs.next()) {
                        for (int i = 1; i <= c; i++) {
                            System.out.print(md.getColumnName(i) + "=" + rs.getString(i));
                            if (i < c) System.out.print(", ");
                        }
                        System.out.println();
                    }
                    System.out.println("================================");
                }
            } else {
                int rows = st.getUpdateCount();
                System.out.println("[DB EXECUTE AFFECTED] " + rows + " rows");
            }
            return true;
        } catch (SQLException e) {
            System.err.println("[DB EXECUTE ERROR] " + e.getMessage());
            return false;
        }
    }

    // ====== 방 참가자 목록 조회 (JOIN) ======
    public List<Map<String, Object>> getChatRoomMembers(int roomId) {
        String sql = """
            SELECT u.USER_ID, u.NICKNAME, u.NAME, u.EMAIL
              FROM CHAT_ROOM_MEMBER m
              JOIN USERS_JAVA_PROJECT u ON m.USER_ID = u.USER_ID
             WHERE m.ROOM_ID = %d
             ORDER BY u.NICKNAME
        """.formatted(roomId);
        return select(sql);
    }

    // ====== setParam (타입 안전) ======
    private void setParam(PreparedStatement ps, int idx, Object v) throws SQLException {
        if (v == null) {
            ps.setNull(idx, Types.NULL);
        } else if (v instanceof String s) {
            ps.setString(idx, s);
        } else if (v instanceof Integer i) {
            ps.setInt(idx, i);
        } else if (v instanceof Long l) {
            ps.setLong(idx, l);
        } else if (v instanceof Double d) {
            ps.setDouble(idx, d);
        } else if (v instanceof Float f) {
            ps.setFloat(idx, f);
        } else if (v instanceof Boolean b) {
            ps.setBoolean(idx, b);
        } else if (v instanceof byte[] bytes) {
            ps.setBytes(idx, bytes);
        } else if (v instanceof java.sql.Date d) {
            ps.setDate(idx, d);
        } else if (v instanceof java.sql.Timestamp ts) {
            ps.setTimestamp(idx, ts);
        } else if (v instanceof LocalDate ld) {
            ps.setDate(idx, Date.valueOf(ld));
        } else {
            ps.setObject(idx, v);
        }
    }
    
}
