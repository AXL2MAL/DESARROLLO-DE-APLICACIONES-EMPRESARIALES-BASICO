package pe.inventario;

import java.math.BigDecimal;

public record Producto(long id, String nombre, BigDecimal precio, int stock) {}
