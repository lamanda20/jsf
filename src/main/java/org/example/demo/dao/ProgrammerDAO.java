package org.example.demo.dao;

import org.example.demo.model.Programmer;

import java.io.Serializable;
import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * DAO pour les opérations CRUD sur les programmeurs via JDBC.
 */
public class ProgrammerDAO implements Serializable {

    private static final String URL = "jdbc:mysql://localhost:3306/jsf?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver introuvable", e);
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Récupère tous les programmeurs de la base.
     */
    public List<Programmer> findAll() {
        List<Programmer> list = new ArrayList<>();
        String sql = "SELECT p.id, p.first_name, p.last_name, p.level, " +
                     "GROUP_CONCAT(pl.language SEPARATOR ',') AS languages " +
                     "FROM programmer p LEFT JOIN programmer_language pl ON p.id = pl.programmer_id " +
                     "GROUP BY p.id, p.first_name, p.last_name, p.level";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Programmer p = new Programmer();
                p.setId(rs.getLong("id"));
                p.setFirstName(rs.getString("first_name"));
                p.setLastName(rs.getString("last_name"));
                p.setLevel(rs.getString("level"));
                String langs = rs.getString("languages");
                if (langs != null && !langs.isEmpty()) {
                    p.setLanguages(new ArrayList<>(Arrays.asList(langs.split(","))));
                } else {
                    p.setLanguages(new ArrayList<>());
                }
                list.add(p);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur findAll", e);
        }
        return list;
    }

    /**
     * Trouve un programmeur par son ID.
     */
    public Programmer findById(Long id) {
        String sql = "SELECT p.id, p.first_name, p.last_name, p.level, " +
                     "GROUP_CONCAT(pl.language SEPARATOR ',') AS languages " +
                     "FROM programmer p LEFT JOIN programmer_language pl ON p.id = pl.programmer_id " +
                     "WHERE p.id = ? GROUP BY p.id, p.first_name, p.last_name, p.level";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Programmer p = new Programmer();
                    p.setId(rs.getLong("id"));
                    p.setFirstName(rs.getString("first_name"));
                    p.setLastName(rs.getString("last_name"));
                    p.setLevel(rs.getString("level"));
                    String langs = rs.getString("languages");
                    if (langs != null && !langs.isEmpty()) {
                        p.setLanguages(new ArrayList<>(Arrays.asList(langs.split(","))));
                    } else {
                        p.setLanguages(new ArrayList<>());
                    }
                    return p;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur findById", e);
        }
        return null;
    }

    /**
     * Persiste un nouveau programmeur.
     */
    public void save(Programmer programmer) {
        String sqlProg = "INSERT INTO programmer (first_name, last_name, level) VALUES (?, ?, ?)";
        String sqlLang = "INSERT INTO programmer_language (programmer_id, language) VALUES (?, ?)";
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sqlProg, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, programmer.getFirstName());
                ps.setString(2, programmer.getLastName());
                ps.setString(3, programmer.getLevel());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        long id = keys.getLong(1);
                        programmer.setId(id);
                        if (programmer.getLanguages() != null) {
                            try (PreparedStatement psLang = conn.prepareStatement(sqlLang)) {
                                for (String lang : programmer.getLanguages()) {
                                    psLang.setLong(1, id);
                                    psLang.setString(2, lang);
                                    psLang.addBatch();
                                }
                                psLang.executeBatch();
                            }
                        }
                    }
                }
            }
            conn.commit();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur save", e);
        }
    }

    /**
     * Met à jour un programmeur existant.
     */
    public void update(Programmer programmer) {
        String sqlUpdate = "UPDATE programmer SET first_name = ?, last_name = ?, level = ? WHERE id = ?";
        String sqlDeleteLangs = "DELETE FROM programmer_language WHERE programmer_id = ?";
        String sqlInsertLang = "INSERT INTO programmer_language (programmer_id, language) VALUES (?, ?)";
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                ps.setString(1, programmer.getFirstName());
                ps.setString(2, programmer.getLastName());
                ps.setString(3, programmer.getLevel());
                ps.setLong(4, programmer.getId());
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlDeleteLangs)) {
                ps.setLong(1, programmer.getId());
                ps.executeUpdate();
            }
            if (programmer.getLanguages() != null) {
                try (PreparedStatement ps = conn.prepareStatement(sqlInsertLang)) {
                    for (String lang : programmer.getLanguages()) {
                        ps.setLong(1, programmer.getId());
                        ps.setString(2, lang);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
            }
            conn.commit();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur update", e);
        }
    }

    /**
     * Supprime un programmeur par son ID.
     */
    public void delete(Long id) {
        String sqlLangs = "DELETE FROM programmer_language WHERE programmer_id = ?";
        String sqlProg = "DELETE FROM programmer WHERE id = ?";
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sqlLangs)) {
                ps.setLong(1, id);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlProg)) {
                ps.setLong(1, id);
                ps.executeUpdate();
            }
            conn.commit();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur delete", e);
        }
    }

    /**
     * Compte le nombre de programmeurs dans la base.
     */
    public long count() {
        String sql = "SELECT COUNT(*) FROM programmer";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur count", e);
        }
        return 0;
    }
}

