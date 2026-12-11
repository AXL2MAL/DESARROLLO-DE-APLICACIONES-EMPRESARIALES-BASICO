package pe.inventario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

final class ProductoDao {
    private static final String CAMPOS = "SELECT id, nombre, precio, stock FROM producto";

    List<Producto> buscar(String texto) throws SQLException {
        String sql = CAMPOS + " WHERE LOCATE(LOWER(?), LOWER(nombre)) > 0 ORDER BY id DESC";
        try (var cn = BaseDatos.abrir(); var ps = cn.prepareStatement(sql)) {
            ps.setString(1, texto);
            try (var filas = ps.executeQuery()) {
                var productos = new ArrayList<Producto>();
                while (filas.next()) productos.add(leer(filas));
                return productos;
            }
        }
    }

    Producto obtener(long id) throws SQLException {
        try (var cn = BaseDatos.abrir(); var ps = cn.prepareStatement(CAMPOS + " WHERE id = ?")) {
            ps.setLong(1, id);
            try (var filas = ps.executeQuery()) {
                return filas.next() ? leer(filas) : null;
            }
        }
    }

    private Producto leer(ResultSet fila) throws SQLException {
        return new Producto(fila.getLong("id"), fila.getString("nombre"),
                fila.getBigDecimal("precio"), fila.getInt("stock"));
    }

    boolean guardar(Producto producto) throws SQLException {
        boolean nuevo = producto.id() == 0;
        String sql = nuevo ? "INSERT INTO producto (nombre, precio, stock) VALUES (?, ?, ?)"
                : "UPDATE producto SET nombre = ?, precio = ?, stock = ? WHERE id = ?";
        try (var cn = BaseDatos.abrir(); var ps = cn.prepareStatement(sql)) {
            ps.setString(1, producto.nombre());
            ps.setBigDecimal(2, producto.precio());
            ps.setInt(3, producto.stock());
            if (!nuevo) ps.setLong(4, producto.id());
            return ps.executeUpdate() == 1;
        }
    }

    boolean eliminar(long id) throws SQLException {
        try (var cn = BaseDatos.abrir(); var ps = cn.prepareStatement("DELETE FROM producto WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        }
    }
}
