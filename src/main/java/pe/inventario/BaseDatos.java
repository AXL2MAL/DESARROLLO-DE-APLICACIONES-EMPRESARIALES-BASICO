package pe.inventario;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.Objects;
import org.h2.tools.RunScript;

final class BaseDatos {
    static Connection abrir() throws SQLException {
        return DriverManager.getConnection("jdbc:h2:file:./datos/catalogo", "sa", "");
    }

    static void inicializar() throws Exception {
        var script = Objects.requireNonNull(BaseDatos.class.getResourceAsStream("/catalogo/inventario.sql"));
        try (var lector = new InputStreamReader(script, StandardCharsets.UTF_8); var conexion = abrir()) {
            RunScript.execute(conexion, lector);
        }
    }
}
