package pe.inventario;

import com.github.mustachejava.DefaultMustacheFactory;
import com.github.mustachejava.Mustache;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public final class ProductoServlet extends HttpServlet {
    private final ProductoDao dao = new ProductoDao();
    private final Mustache vista = new DefaultMustacheFactory().compile("catalogo/productos.mustache");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (req.getRequestURI().equals("/")) {
            res.sendRedirect("/productos");
            return;
        }
        if (!req.getRequestURI().equals("/productos")) {
            res.sendError(404);
            return;
        }
        try {
            var modelo = new HashMap<String, Object>();
            if (req.getParameter("editar") != null) {
                var p = dao.obtener(id(req.getParameter("editar")));
                if (p == null) { res.sendError(404); return; }
                modelo.put("form", p);
                modelo.put("edicion", true);
            }
            mostrar(req, res, modelo);
        } catch (IllegalArgumentException ex) {
            res.sendError(400);
        } catch (SQLException ex) {
            throw new ServletException(ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (!req.getRequestURI().equals("/productos")) { res.sendError(404); return; }
        if ("cross-site".equals(req.getHeader("Sec-Fetch-Site"))) { res.sendError(403); return; }
        req.setCharacterEncoding("UTF-8");
        try {
            switch (param(req, "accion")) {
                case "guardar" -> {
                    String clave = param(req, "id");
                    long id = clave.isEmpty() ? 0 : id(clave);
                    String nombre = param(req, "nombre");
                    String precio = param(req, "precio");
                    String stock = param(req, "stock");
                    try {
                        if (nombre.isEmpty() || nombre.length() > 100 ||
                                !precio.matches("[0-9]{1,8}([.][0-9]{1,2})?") ||
                                !stock.matches("[0-9]{1,10}")) throw new IllegalArgumentException();
                        var importe = new BigDecimal(precio);
                        if (importe.signum() <= 0) throw new IllegalArgumentException();
                        var producto = new Producto(id, nombre, importe, Integer.parseInt(stock));
                        if (!dao.guardar(producto)) { res.sendError(404); return; }
                    } catch (IllegalArgumentException ex) {
                        var modelo = new HashMap<String, Object>();
                        modelo.put("error", "Revisa el nombre, el precio positivo con hasta dos decimales y el stock entero entre 0 y 2147483647.");
                        modelo.put("edicion", id != 0);
                        modelo.put("form", Map.of("id", clave, "nombre", nombre, "precio", precio, "stock", stock));
                        res.setStatus(422);
                        mostrar(req, res, modelo);
                        return;
                    }
                }
                case "eliminar" -> {
                    if (!dao.eliminar(id(param(req, "id")))) { res.sendError(404); return; }
                }
                default -> { res.sendError(400); return; }
            }
            res.setStatus(303);
            res.setHeader("Location", "/productos");
        } catch (IllegalArgumentException ex) {
            res.sendError(400);
        } catch (SQLException ex) {
            throw new ServletException(ex);
        }
    }

    private static long id(String valor) {
        long id = Long.parseLong(valor);
        if (id <= 0) throw new IllegalArgumentException();
        return id;
    }

    private static String param(HttpServletRequest req, String clave) {
        String s = req.getParameter(clave);
        return s == null ? "" : s.strip();
    }

    private void mostrar(HttpServletRequest req, HttpServletResponse res, Map<String,Object> modelo)
            throws SQLException, IOException {
        String filtro = param(req, "q");
        var productos = dao.buscar(filtro);
        modelo.put("q", filtro);
        modelo.put("productos", productos);
        modelo.put("total", productos.size());
        res.setContentType("text/html;charset=UTF-8");
        vista.execute(res.getWriter(), modelo);
    }
}
