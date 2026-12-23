package it.unisa.omnimed.persistence;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import it.unisa.omnimed.prescription.entity.Ricetta;

public class RicettaDAO {

    public void salvaRicetta(Ricetta ricetta, int idOrdine, Connection conn) throws SQLException {
        String sql = "INSERT INTO RICETTA (id_ordine, codice_nre, cod_fis_paziente, scadenza) "
                   + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idOrdine);
            ps.setString(2, ricetta.getCodiceNRE());
            ps.setString(3, ricetta.getCodFisPaziente());
            ps.setDate(4, Date.valueOf(ricetta.getScadenza()));
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    ricetta.setId(keys.getInt(1));
                }
            }
        }
    }

    public Ricetta findByOrdine(int idOrdine) throws SQLException {
        String sql = "SELECT id, codice_nre, cod_fis_paziente, scadenza FROM RICETTA WHERE id_ordine = ?";
        Connection conn = null;
        try {
            conn = ConnectionPoolManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idOrdine);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Ricetta ricetta = new Ricetta(
                                rs.getString("codice_nre"),
                                rs.getString("cod_fis_paziente"),
                                rs.getDate("scadenza").toLocalDate()
                        );
                        ricetta.setId(rs.getInt("id"));
                        return ricetta;
                    }
                    return null;
                }
            }
        } finally {
            ConnectionPoolManager.getInstance().releaseConnection(conn);
        }
    }
}
