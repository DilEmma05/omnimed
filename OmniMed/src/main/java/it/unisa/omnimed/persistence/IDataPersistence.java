package it.unisa.omnimed.persistence;

import java.sql.Connection;
import java.sql.SQLException;

public interface IDataPersistence {
    Connection getConnection() throws SQLException;
    void releaseConnection(Connection conn);

    CarrelloDAO getCarrelloDAO();
    OrdineDAO getOrdineDAO();
    FarmacoDAO getFarmacoDAO();
    RicettaDAO getRicettaDAO();
}
