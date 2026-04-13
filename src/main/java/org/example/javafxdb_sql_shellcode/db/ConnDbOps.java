package org.example.javafxdb_sql_shellcode.db;

import org.example.javafxdb_sql_shellcode.Person;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ConnDbOps {

    final String DB_URL = "jdbc:derby:DBname;create=true";
    private Connection conn = null;

    public boolean connectToDatabase() {
        boolean hasRegisteredUsers = false;
        try {
            conn = DriverManager.getConnection(DB_URL);
            createOrUpdateTable();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
                if (rs.next() && rs.getInt(1) > 0) hasRegisteredUsers = true;
            }
            System.out.println("Connected to Derby DB.");
        } catch (SQLException e) {
            System.err.println("Connection failed: " + e.getMessage());
        }
        return hasRegisteredUsers;
    }

    private Connection getConn() throws SQLException {
        if (conn == null || conn.isClosed()) connectToDatabase();
        return conn;
    }

    private void createOrUpdateTable() {
        String create = "CREATE TABLE users ("
                + "id INT NOT NULL PRIMARY KEY GENERATED ALWAYS AS IDENTITY,"
                + "name VARCHAR(200) NOT NULL,"
                + "email VARCHAR(200) NOT NULL UNIQUE,"
                + "phone VARCHAR(200),"
                + "address VARCHAR(200),"
                + "password VARCHAR(200) NOT NULL)";
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(create);
        } catch (SQLException e) {
            if (!e.getSQLState().equals("X0Y32")) {
                System.err.println("Table error: " + e.getMessage());
            }
        }
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("ALTER TABLE users ADD COLUMN photo_path VARCHAR(255)");
        } catch (SQLException ignored) {}
    }

    public boolean insertPerson(Person p) {
        String sql = "INSERT INTO users (name, email, phone, address, password, photo_path) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, p.getFirstName() + " " + p.getLastName());
            ps.setString(2, p.getEmail());
            ps.setString(3, p.getPhone());
            ps.setString(4, p.getAddress());
            ps.setString(5, p.getPassword());
            ps.setString(6, p.getPhotoPath());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Insert failed: " + e.getMessage());
            return false;
        }
    }

    public void insertUser(String name, String email, String phone, String address, String password) {
        String[] parts = name.split(" ", 2);
        insertPerson(new Person(parts[0], parts.length > 1 ? parts[1] : "", email, phone, address, password));
    }

    public List<Person> getAllPersons() {
        List<Person> list = new ArrayList<>();
        try (Statement stmt = getConn().createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM users")) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("getAllPersons failed: " + e.getMessage());
        }
        return list;
    }

    public void listAllUsers() {
        getAllPersons().forEach(System.out::println);
    }

    public List<Person> queryByName(String name) {
        List<Person> list = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE UPPER(name) LIKE ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, "%" + name.toUpperCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Query failed: " + e.getMessage());
        }
        return list;
    }

    public void queryUserByName(String name) {
        queryByName(name).forEach(System.out::println);
    }

    public boolean updatePerson(Person p) {
        String sql = "UPDATE users SET name=?, email=?, phone=?, address=?, password=?, photo_path=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, p.getFirstName() + " " + p.getLastName());
            ps.setString(2, p.getEmail());
            ps.setString(3, p.getPhone());
            ps.setString(4, p.getAddress());
            ps.setString(5, p.getPassword());
            ps.setString(6, p.getPhotoPath());
            ps.setInt(7, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update failed: " + e.getMessage());
            return false;
        }
    }

    public boolean deletePerson(int id) {
        String sql = "DELETE FROM users WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Delete failed: " + e.getMessage());
            return false;
        }
    }

    private Person mapRow(ResultSet rs) throws SQLException {
        String fullName = rs.getString("name");
        String[] parts = fullName != null ? fullName.split(" ", 2) : new String[]{"", ""};
        return new Person(
                rs.getInt("id"), parts[0], parts.length > 1 ? parts[1] : "",
                rs.getString("email"), rs.getString("phone"),
                rs.getString("address"), rs.getString("password"),
                rs.getString("photo_path")
        );
    }

    public void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) conn.close();
            DriverManager.getConnection("jdbc:derby:;shutdown=true");
        } catch (SQLException e) {
            if (e.getSQLState().equals("XJ015")) System.out.println("Derby shut down cleanly.");
        }
    }
}
