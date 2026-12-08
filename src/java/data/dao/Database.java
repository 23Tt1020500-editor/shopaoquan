package data.dao;

import java.sql.Connection;
import java.sql.DriverManager;

public class Database {
  public static Connection getConnection() throws Exception {
    Class.forName("com.mysql.cj.jdbc.Driver");
    String url = System.getenv("DB_URL");
    String user = System.getenv("DB_USER");
    String pass = System.getenv("DB_PASS");
    if (url == null || url.isEmpty()) {
      url = "jdbc:mysql://localhost:3306/shopquanao?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
      user = "root";
      pass = "";
    }
    return DriverManager.getConnection(url, user, pass);
  }
}