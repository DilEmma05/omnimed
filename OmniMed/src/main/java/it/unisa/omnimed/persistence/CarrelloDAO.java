package it.unisa.omnimed.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import it.unisa.omnimed.cartorder.entity.Carrello;
import it.unisa.omnimed.catalog.entity.Farmaco;

public class CarrelloDAO {

    public Carrello findByPaziente(int idPaziente) throws SQLException {
        String sql = "SELECT c.id AS id_carrello, vc.id AS id_voce, vc.quantita, "
                   + "f.id AS id_farmaco, f.nome, f.principio_attivo, f.tipologia, "
                   + "f.prezzo_unitario, f.quantita_disponibile "
                   + "FROM CARRELLO c "
                   + "LEFT JOIN VOCE_CARRELLO vc ON c.id = vc.id_carrello "
                   + "LEFT JOIN FARMACO f ON vc.id_farmaco = f.id "
                   + "WHERE c.id_paziente = ?";
        Connection conn = null;
        try {
            conn = ConnectionPoolManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idPaziente);
                try (ResultSet rs = ps.executeQuery()) {
                    Carrello carrello = null;
                    while (rs.next()) {
                        if (carrello == null) {
                            carrello = new Carrello(rs.getInt("id_carrello"), idPaziente);
                        }
                        int idVoce = rs.getInt("id_voce");
                        if (!rs.wasNull()) {
                            Farmaco farmaco = new Farmaco(
                                    rs.getInt("id_farmaco"),
                                    rs.getString("nome"),
                                    rs.getString("principio_attivo"),
                                    rs.getString("tipologia"),
                                    rs.getBigDecimal("prezzo_unitario"),
                                    rs.getInt("quantita_disponibile")
                            );
                            carrello.aggiungiVoce(farmaco, rs.getInt("quantita"));
                        }
                    }
                    return carrello;
                }
            }
        } finally {
            ConnectionPoolManager.getInstance().releaseConnection(conn);
        }
    }

    public void aggiungiVoce(int idPaziente, int idFarmaco, int quantita) throws SQLException {
        String sql = "INSERT INTO VOCE_CARRELLO (id_carrello, id_farmaco, quantita) "
                   + "SELECT id, ?, ? FROM CARRELLO WHERE id_paziente = ? "
                   + "ON DUPLICATE KEY UPDATE quantita = quantita + VALUES(quantita)";
        Connection conn = null;
        try {
            conn = ConnectionPoolManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idFarmaco);
                ps.setInt(2, quantita);
                ps.setInt(3, idPaziente);
                ps.executeUpdate();
            }
        } finally {
            ConnectionPoolManager.getInstance().releaseConnection(conn);
        }
    }

    public void aggiornaQuantita(int idPaziente, int idFarmaco, int quantita) throws SQLException {
        String sql = "UPDATE VOCE_CARRELLO vc "
                   + "JOIN CARRELLO c ON vc.id_carrello = c.id "
                   + "SET vc.quantita = ? "
                   + "WHERE c.id_paziente = ? AND vc.id_farmaco = ?";
        Connection conn = null;
        try {
            conn = ConnectionPoolManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, quantita);
                ps.setInt(2, idPaziente);
                ps.setInt(3, idFarmaco);
                ps.executeUpdate();
            }
        } finally {
            ConnectionPoolManager.getInstance().releaseConnection(conn);
        }
    }

    public void rimuoviVoce(int idPaziente, int idFarmaco) throws SQLException {
        String sql = "DELETE vc FROM VOCE_CARRELLO vc "
                   + "JOIN CARRELLO c ON vc.id_carrello = c.id "
                   + "WHERE c.id_paziente = ? AND vc.id_farmaco = ?";
        Connection conn = null;
        try {
            conn = ConnectionPoolManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idPaziente);
                ps.setInt(2, idFarmaco);
                ps.executeUpdate();
            }
        } finally {
            ConnectionPoolManager.getInstance().releaseConnection(conn);
        }
    }

    public void svuotaCarrello(int idPaziente) throws SQLException {
        Connection conn = null;
        try {
            conn = ConnectionPoolManager.getInstance().getConnection();
            svuotaCarrello(idPaziente, conn);
        } finally {
            ConnectionPoolManager.getInstance().releaseConnection(conn);
        }
    }

    public void svuotaCarrello(int idPaziente, Connection conn) throws SQLException {
        String sql = "DELETE vc FROM VOCE_CARRELLO vc "
                   + "JOIN CARRELLO c ON vc.id_carrello = c.id "
                   + "WHERE c.id_paziente = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPaziente);
            ps.executeUpdate();
        }
    }
}
