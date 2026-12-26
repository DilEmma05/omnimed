package it.unisa.omnimed.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

public class ConnectionPoolManager {

    private static final String PROPERTIES_FILE = "db.properties";
    private static final int DEFAULT_POOL_SIZE = 10;

    private static ConnectionPoolManager instance;
    private final BlockingQueue<Connection> pool;
    private final String url;
    private final String user;
    private final String password;

    private ConnectionPoolManager(String url, String user, String password, int poolSize) {
        this.url = url;
        this.user = user;
        this.password = password;
        this.pool = new ArrayBlockingQueue<>(poolSize);
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            for (int i = 0; i < poolSize; i++) {
                pool.offer(createNewConnection());
            }
        } catch (ClassNotFoundException | SQLException e) {
            throw new ExceptionInInitializerError("Errore inizializzazione ConnectionPoolManager: " + e.getMessage());
        }
    }

    public static synchronized ConnectionPoolManager getInstance() {
        if (instance == null) {
            Properties props = loadProperties();
            String url = props.getProperty("db.url");
            String user = props.getProperty("db.user");
            String password = props.getProperty("db.password");
            int poolSize = Integer.parseInt(props.getProperty("db.poolSize", String.valueOf(DEFAULT_POOL_SIZE)));

            if (url == null || url.isBlank() || user == null || user.isBlank() || password == null) {
                throw new ExceptionInInitializerError(
                        "Configurazione incompleta in db.properties: verificare db.url, db.user e db.password.");
            }
            instance = new ConnectionPoolManager(url.trim(), user.trim(), password, poolSize);
        }
        return instance;
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = ConnectionPoolManager.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (in == null) {
                throw new ExceptionInInitializerError(
                        "File db.properties non trovato nel classpath. "
                        + "Copia db.properties.example in db.properties e imposta le tue credenziali MySQL.");
            }
            props.load(in);
            return props;
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Impossibile leggere db.properties: " + e.getMessage());
        }
    }

    private Connection createNewConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(url, user, password);
        conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
        conn.setAutoCommit(true);
        return conn;
    }

    public Connection getConnection() throws SQLException {
        try {
            Connection conn = pool.poll(5, TimeUnit.SECONDS);
            if (conn == null || conn.isClosed() || !conn.isValid(2)) {
                conn = createNewConnection();
            }
            conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            conn.setAutoCommit(true);
            return conn;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("Interruzione durante l'attesa di una connessione dal pool", e);
        }
    }

    public void releaseConnection(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            if (!conn.isClosed()) {
                if (!conn.getAutoCommit()) {
                    conn.rollback();
                    conn.setAutoCommit(true);
                }
                if (!pool.offer(conn)) {
                    conn.close();
                }
            }
        } catch (SQLException e) {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
