package pe.inventario;

import java.nio.file.Files;
import org.apache.catalina.startup.Tomcat;

public final class Inicio {
    public static void main(String[] args) throws Exception {
        BaseDatos.inicializar();
        if (args.length > 0 && args[0].equals("consulta")) {
            try (var cn = BaseDatos.abrir(); var st = cn.createStatement()) {
                var sql = "SELECT id, nombre, precio, stock FROM producto ORDER BY id";
                System.out.println(sql);
                try (var rs = st.executeQuery(sql)) {
                    while (rs.next()) System.out.printf("%d | %s | %s | %d%n",
                            rs.getLong(1), rs.getString(2), rs.getBigDecimal(3), rs.getInt(4));
                }
            }
            return;
        }
        var tomcat = new Tomcat();
        var temporal = Files.createTempDirectory("catalogo-tomcat");
        tomcat.setBaseDir(temporal.toString());
        tomcat.setPort(Integer.getInteger("puerto", 3000));
        tomcat.getConnector().setProperty("address", "127.0.0.1");
        var contexto = tomcat.addContext("", temporal.toString());
        Tomcat.addServlet(contexto, "productos", new ProductoServlet());
        contexto.addServletMappingDecoded("/", "productos");
        tomcat.start();
        System.out.println("Catálogo disponible en http://localhost:" + tomcat.getConnector().getLocalPort() + "/productos");
        tomcat.getServer().await();
    }
}
