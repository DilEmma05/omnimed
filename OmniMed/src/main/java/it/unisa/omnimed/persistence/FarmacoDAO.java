package it.unisa.omnimed.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import it.unisa.omnimed.catalog.entity.Farmaco;

public class FarmacoDAO {

    public Farmaco findById(int idFarmaco) throws SQLException {
        String sql = "SELECT id, nome, principio_attivo, tipologia, prezzo_unitario, quantita_disponibile "
                   + "FROM FARMACO WHERE id = ?";
        Connection conn = null;
        try {
            conn = ConnectionPoolManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idFarmaco);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapRowToFarmaco(rs);
                    }
                    return null;
                }
            }
        } finally {
            ConnectionPoolManager.getInstance().releaseConnection(conn);
        }
    }

    public Farmaco findByIdForUpdate(int idFarmaco, Connection conn) throws SQLException {
        String sql = "SELECT id, nome, principio_attivo, tipologia, prezzo_unitario, quantita_disponibile "
                   + "FROM FARMACO WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idFarmaco);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToFarmaco(rs);
                }
                return null;
            }
        }
    }

    public void aggiornaGiacenza(int idFarmaco, int nuovaQuantita, Connection conn) throws SQLException {
        String sql = "UPDATE FARMACO SET quantita_disponibile = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nuovaQuantita);
            ps.setInt(2, idFarmaco);
            ps.executeUpdate();
        }
    }

    private Farmaco mapRowToFarmaco(ResultSet rs) throws SQLException {
        return new Farmaco(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("principio_attivo"),
                rs.getString("tipologia"),
                rs.getBigDecimal("prezzo_unitario"),
                rs.getInt("quantita_disponibile")
        );
    }
}
