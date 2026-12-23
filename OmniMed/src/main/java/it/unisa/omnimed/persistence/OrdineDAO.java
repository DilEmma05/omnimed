package it.unisa.omnimed.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import it.unisa.omnimed.cartorder.entity.Ordine;
import it.unisa.omnimed.cartorder.entity.StatoOrdine;
import it.unisa.omnimed.cartorder.entity.VoceOrdine;
import it.unisa.omnimed.catalog.entity.Farmaco;
import it.unisa.omnimed.prescription.entity.Ricetta;

public class OrdineDAO {

    private final RicettaDAO ricettaDAO = new RicettaDAO();

    public Ordine salvaOrdine(Ordine ordine, Connection conn) throws SQLException {
        String sqlOrdine = "INSERT INTO ORDINE (id_paziente, id_farmacista, data_ritiro, stato, totale) "
                         + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlOrdine, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, ordine.getIdPaziente());
            if (ordine.getIdFarmacista() != null) {
                ps.setInt(2, ordine.getIdFarmacista());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            if (ordine.getDataRitiro() != null) {
                ps.setTimestamp(3, Timestamp.valueOf(ordine.getDataRitiro()));
            } else {
                ps.setNull(3, Types.TIMESTAMP);
            }
            ps.setString(4, ordine.getStato().getDbValue());
            ps.setBigDecimal(5, ordine.getTotale());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    ordine.setId(keys.getInt(1));
                }
            }
        }

        String sqlVoce = "INSERT INTO VOCE_ORDINE (id_ordine, id_farmaco, quantita, prezzo_acquisto) "
                       + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement psVoce = conn.prepareStatement(sqlVoce)) {
            for (VoceOrdine voce : ordine.getVociOrdine()) {
                psVoce.setInt(1, ordine.getId());
                psVoce.setInt(2, voce.getFarmaco().getId());
                psVoce.setInt(3, voce.getQuantita());
                psVoce.setBigDecimal(4, voce.getPrezzoAcquisto());
                psVoce.addBatch();
            }
            psVoce.executeBatch();
        }

        if (ordine.getRicetta() != null) {
            ricettaDAO.salvaRicetta(ordine.getRicetta(), ordine.getId(), conn);
        }

        return ordine;
    }

    public Ordine findById(int idOrdine) throws SQLException {
        String sql = "SELECT id, id_paziente, id_farmacista, data_creazione, data_ritiro, stato, totale "
                   + "FROM ORDINE WHERE id = ?";
        Connection conn = null;
        try {
            conn = ConnectionPoolManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idOrdine);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return buildOrdineFromResultSet(rs, conn);
                    }
                    return null;
                }
            }
        } finally {
            ConnectionPoolManager.getInstance().releaseConnection(conn);
        }
    }

    public List<Ordine> findByPaziente(int idPaziente) throws SQLException {
        String sql = "SELECT id, id_paziente, id_farmacista, data_creazione, data_ritiro, stato, totale "
                   + "FROM ORDINE WHERE id_paziente = ? ORDER BY data_creazione DESC, id DESC";
        Connection conn = null;
        try {
            conn = ConnectionPoolManager.getInstance().getConnection();
            List<Ordine> ordini = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idPaziente);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ordini.add(buildOrdineFromResultSet(rs, conn));
                    }
                }
            }
            return ordini;
        } finally {
            ConnectionPoolManager.getInstance().releaseConnection(conn);
        }
    }

    public List<Ordine> findDaGestire() throws SQLException {
        String sql = "SELECT id, id_paziente, id_farmacista, data_creazione, data_ritiro, stato, totale "
                   + "FROM ORDINE "
                   + "WHERE stato IN ('In attesa di validazione', 'Approvato', 'Pronto per il ritiro') "
                   + "ORDER BY data_creazione ASC, id ASC";
        Connection conn = null;
        try {
            conn = ConnectionPoolManager.getInstance().getConnection();
            List<Ordine> ordini = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ordini.add(buildOrdineFromResultSet(rs, conn));
                }
            }
            return ordini;
        } finally {
            ConnectionPoolManager.getInstance().releaseConnection(conn);
        }
    }

    public void aggiornaStato(int idOrdine, StatoOrdine nuovoStato, Integer idFarmacista,
                              LocalDateTime dataRitiro, Connection conn) throws SQLException {
        String sql = "UPDATE ORDINE "
                   + "SET stato = ?, id_farmacista = COALESCE(?, id_farmacista), data_ritiro = ? "
                   + "WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuovoStato.getDbValue());
            if (idFarmacista != null) {
                ps.setInt(2, idFarmacista);
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            if (dataRitiro != null) {
                ps.setTimestamp(3, Timestamp.valueOf(dataRitiro));
            } else {
                ps.setNull(3, Types.TIMESTAMP);
            }
            ps.setInt(4, idOrdine);
            ps.executeUpdate();
        }
    }

    public void eliminaOrdine(int idOrdine, Connection conn) throws SQLException {
        String sql = "DELETE FROM ORDINE WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idOrdine);
            ps.executeUpdate();
        }
    }

    private Ordine buildOrdineFromResultSet(ResultSet rs, Connection conn) throws SQLException {
        int idOrdine = rs.getInt("id");
        int idPaziente = rs.getInt("id_paziente");
        StatoOrdine stato = StatoOrdine.fromDbValue(rs.getString("stato"));

        List<VoceOrdine> voci = loadVociOrdine(idOrdine, conn);
        Ricetta ricetta = loadRicetta(idOrdine, conn);

        Ordine ordine = new Ordine(idPaziente, voci, ricetta, stato);
        ordine.setId(idOrdine);

        int idFarmacista = rs.getInt("id_farmacista");
        if (!rs.wasNull()) {
            ordine.setIdFarmacista(idFarmacista);
        }

        Timestamp tsCreazione = rs.getTimestamp("data_creazione");
        if (tsCreazione != null) {
            ordine.setDataCreazione(tsCreazione.toLocalDateTime());
        }

        Timestamp tsRitiro = rs.getTimestamp("data_ritiro");
        if (tsRitiro != null) {
            ordine.setDataRitiro(tsRitiro.toLocalDateTime());
        }

        return ordine;
    }

    private List<VoceOrdine> loadVociOrdine(int idOrdine, Connection conn) throws SQLException {
        String sql = "SELECT vo.id AS id_voce, vo.quantita, vo.prezzo_acquisto, "
                   + "f.id AS id_farmaco, f.nome, f.principio_attivo, f.tipologia, "
                   + "f.prezzo_unitario, f.quantita_disponibile "
                   + "FROM VOCE_ORDINE vo "
                   + "JOIN FARMACO f ON vo.id_farmaco = f.id "
                   + "WHERE vo.id_ordine = ?";
        List<VoceOrdine> voci = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idOrdine);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Farmaco farmaco = new Farmaco(
                            rs.getInt("id_farmaco"),
                            rs.getString("nome"),
                            rs.getString("principio_attivo"),
                            rs.getString("tipologia"),
                            rs.getBigDecimal("prezzo_unitario"),
                            rs.getInt("quantita_disponibile")
                    );
                    voci.add(new VoceOrdine(
                            rs.getInt("id_voce"),
                            farmaco,
                            rs.getInt("quantita"),
                            rs.getBigDecimal("prezzo_acquisto")
                    ));
                }
            }
        }
        return voci;
    }

    private Ricetta loadRicetta(int idOrdine, Connection conn) throws SQLException {
        String sql = "SELECT id, codice_nre, cod_fis_paziente, scadenza FROM RICETTA WHERE id_ordine = ?";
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
    }
}
