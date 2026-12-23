package it.unisa.omnimed.persistence;

import java.sql.Connection;
import java.sql.SQLException;

public class DataPersistence implements IDataPersistence {

    private final CarrelloDAO carrelloDAO;
    private final OrdineDAO ordineDAO;
    private final FarmacoDAO farmacoDAO;
    private final RicettaDAO ricettaDAO;

    public DataPersistence() {
        this.carrelloDAO = new CarrelloDAO();
        this.ordineDAO = new OrdineDAO();
        this.farmacoDAO = new FarmacoDAO();
        this.ricettaDAO = new RicettaDAO();
    }

    @Override
    public Connection getConnection() throws SQLException {
        return ConnectionPoolManager.getInstance().getConnection();
    }

    @Override
    public void releaseConnection(Connection conn) {
        ConnectionPoolManager.getInstance().releaseConnection(conn);
    }

    @Override
    public CarrelloDAO getCarrelloDAO() {
        return carrelloDAO;
    }

    @Override
    public OrdineDAO getOrdineDAO() {
        return ordineDAO;
    }

    @Override
    public FarmacoDAO getFarmacoDAO() {
        return farmacoDAO;
    }

    @Override
    public RicettaDAO getRicettaDAO() {
        return ricettaDAO;
    }
}
