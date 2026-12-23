package it.unisa.omnimed.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

public class ConnectionPoolManager {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/omnimed_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Europe/Rome";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "Trimon0405.,";
    private static final int POOL_SIZE = 10;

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
            instance = new ConnectionPoolManager(DEFAULT_URL, DEFAULT_USER, DEFAULT_PASSWORD, POOL_SIZE);
        }
        return instance;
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
