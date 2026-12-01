package chamax;

import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// A única classe que sabe ONDE está o banco: lê os dados do config.properties
public class Conexao {

    public static Connection abrir() throws SQLException {
        Properties config = new Properties();
        try (FileReader arquivo = new FileReader("config.properties")) {
            config.load(arquivo);
        } catch (IOException e) {
            throw new SQLException("Não encontrei o config.properties na pasta do projeto.");
        }
        return DriverManager.getConnection(
                config.getProperty("db.url"),
                config.getProperty("db.usuario"),
                config.getProperty("db.senha"));
    }
}