package empresa;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

        

public class DBConnection {
    
    private static final String URL = 
        "jdbc:mysql://34.9.94.244:3306/grupo5"
        + "?useSSL=false"
        + "&allowPublicKeyRetrieval=true"
        + "&serverTimezone=America/Sao_Paulo";

    private static final String USER = "Vinicius";
    private static final String PASS = "123456";

    // Carregamento do driver (boa prática)
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("Driver JDBC carregado com sucesso.");
        } catch (ClassNotFoundException e) {
            System.err.println("Erro ao carregar o driver JDBC: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        try {
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (SQLException e) {
            System.err.println("Erro ao conectar ao banco: " + e.getMessage());
            throw e; // reenvia o erro para a camada acima tratar
        }
    }
}
