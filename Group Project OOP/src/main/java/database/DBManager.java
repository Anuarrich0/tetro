package database;

import java.sql.*;
import game.ConsoleColors;

public class DBManager {
    private static final String URL = "jdbc:postgresql://localhost:5432/Tetris";
    private static final String USER = "postgres";
    private static final String PASS = "ANUARKZ08"; 

    public static boolean checkConnection() {
        try {
            Class.forName("org.postgresql.Driver");
            try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
                if (conn != null) {
                    System.out.println("✅ SUCCESS: Database connected!");
                    return true;
                }
            }
        } catch (Exception e) {
            System.err.println("❌ CONNECTION ERROR: " + e.getMessage());
            return false;
        }
        return false;
    }

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static boolean registerUser(String username, String password) {
        String sql = "INSERT INTO users (username, password, roles, coins) VALUES (?, ?, 'User', 100)";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) { return false; }
    }

    public static int loginUser(String username, String password) {
        String sql = "SELECT id FROM users WHERE username = ? AND password = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt("id");
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public static String getUserRole(int userId) {
        String sql = "SELECT roles FROM users WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getString("roles");
        } catch (SQLException e) { e.printStackTrace(); }
        return "User";
    }

    public static int getUserCoins(int userId) {
        String sql = "SELECT coins FROM users WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt("coins");
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public static void promoteToAdmin(int userId) {
        String sql = "UPDATE users SET roles = 'Admin' WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.executeUpdate();
            System.out.println(ConsoleColors.GREEN + "✅ PRIVILEGES ESCALATED: You are now an Admin." + ConsoleColors.RESET);
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void banUser(String username) {
        String sql = "UPDATE users SET roles = 'Banned' WHERE username = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            int rows = pstmt.executeUpdate();
            if (rows > 0) System.out.println(ConsoleColors.GREEN + "✅ User " + username + " BANNED." + ConsoleColors.RESET);
            else System.out.println(ConsoleColors.RED + "❌ User not found." + ConsoleColors.RESET);
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void unbanUser(String username) {
        String sql = "UPDATE users SET roles = 'User' WHERE username = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            int rows = pstmt.executeUpdate();
            if (rows > 0) System.out.println(ConsoleColors.GREEN + "✅ User " + username + " UNBANNED." + ConsoleColors.RESET);
            else System.out.println(ConsoleColors.RED + "❌ User not found." + ConsoleColors.RESET);
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static String getActiveSymbol(int userId) {
        String sql = "SELECT s.value_data FROM user_inventory u " +
                     "JOIN shop_items s ON u.item_id = s.id " +
                     "WHERE u.user_id = ? ORDER BY s.price DESC LIMIT 1";
        
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getString("value_data");
        } catch (SQLException e) { e.printStackTrace(); }
        return "[]";
    }

    public static void showShop() {
        String sql = "SELECT * FROM shop_items ORDER BY price ASC";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("\n" + ConsoleColors.BRIGHT_PURPLE + "--- BLOCK STYLES SHOP ---" + ConsoleColors.RESET);
            System.out.println(String.format("%-5s | %-10s | %-10s | %s", "ID", "Name", "Symbol", "Price"));
            System.out.println("----------------------------------------------");
            while (rs.next()) {
                System.out.println(String.format("%-5d | %-10s | %-10s | %d coins", 
                    rs.getInt("id"), 
                    rs.getString("name"), 
                    rs.getString("value_data"), 
                    rs.getInt("price")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static String buyItem(int userId, int itemId) {
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            PreparedStatement pPrice = conn.prepareStatement("SELECT price FROM shop_items WHERE id = ?");
            pPrice.setInt(1, itemId);
            ResultSet rsPrice = pPrice.executeQuery();
            if (!rsPrice.next()) { conn.rollback(); return "Item not found."; }
            int price = rsPrice.getInt("price");

            PreparedStatement pBalance = conn.prepareStatement("SELECT coins FROM users WHERE id = ?");
            pBalance.setInt(1, userId);
            ResultSet rsBalance = pBalance.executeQuery();
            if (!rsBalance.next()) { conn.rollback(); return "User error."; }
            if (rsBalance.getInt("coins") < price) { conn.rollback(); return "Not enough coins!"; }

            PreparedStatement pCheck = conn.prepareStatement("SELECT 1 FROM user_inventory WHERE user_id=? AND item_id=?");
            pCheck.setInt(1, userId);
            pCheck.setInt(2, itemId);
            if (pCheck.executeQuery().next()) { conn.rollback(); return "Already owned."; }

            PreparedStatement pDeduct = conn.prepareStatement("UPDATE users SET coins = coins - ? WHERE id = ?");
            pDeduct.setInt(1, price);
            pDeduct.setInt(2, userId);
            pDeduct.executeUpdate();

            PreparedStatement pAdd = conn.prepareStatement("INSERT INTO user_inventory (user_id, item_id) VALUES (?, ?)");
            pAdd.setInt(1, userId);
            pAdd.setInt(2, itemId);
            pAdd.executeUpdate();

            conn.commit();
            return "Successfully purchased!";
        } catch (SQLException e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) {}
            return "Transaction failed.";
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) {}
        }
    }

    public static void saveScore(int userId, String mode, int score, double timeTaken) {
        String sql = "INSERT INTO leaderboards (user_id, mode, score, time_taken) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, mode);
            pstmt.setInt(3, score);
            pstmt.setDouble(4, timeTaken);
            pstmt.executeUpdate();
            
            int coins = score / 10;
            if (coins > 0) {
                addCoins(userId, coins);
                System.out.println(ConsoleColors.YELLOW + "💰 Earned " + coins + " coins!" + ConsoleColors.RESET);
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void addCoins(int userId, int amount) {
        String sql = "UPDATE users SET coins = coins + ? WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, amount);
            pstmt.setInt(2, userId);
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void showLeaderboard() {
        String sql = "SELECT u.username, l.mode, MAX(l.score) AS max_score FROM leaderboards l " +
                     "INNER JOIN users u ON l.user_id = u.id GROUP BY u.username, l.mode ORDER BY max_score DESC LIMIT 5";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("\n" + ConsoleColors.BRIGHT_YELLOW + "=== 🏆 LEADERBOARD ===" + ConsoleColors.RESET);
            while (rs.next()) {
                System.out.println(rs.getString("username") + ": " + rs.getInt("max_score"));
            }
            System.out.println("Press Enter...");
            new java.util.Scanner(System.in).nextLine();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}