package es.curso.ad.navidad03b;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class Conexion {
    public static Connection abrir() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/navidad_modelo_03?useUnicode=true&characterEncoding=utf8", "ad_user",
                "ad_pass");
    }
}
