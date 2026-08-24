package com.jgc.monolith.legacy;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.stereotype.Service;

/**
 * ============================================================================
 *  CLASE LEGACY -- ESTE CODIGO ES MALO A PROPOSITO.
 * ============================================================================
 *
 * Reproduce el tipo de codigo que uno se encuentra al abrir un sistema con
 * quince anios de parches encima. Cada defecto esta marcado con "PROBLEMA N"
 * y resuelto en la version migrada (carpeta services/).
 *
 * No copies este archivo a produccion. Es el "antes" de la comparacion.
 */
@Service
public class LogisticaService {

    private final DataSource dataSource;

    // PROBLEMA 1 -- Estado mutable compartido en un singleton de Spring.
    // Dos requests concurrentes se pisan el contador. Es el clasico bug que
    // solo aparece en produccion y nunca en la maquina del desarrollador.
    private int contadorGuias = 0;

    // PROBLEMA 2 -- Reglas de negocio como constantes magicas dispersas.
    // Cambiar una tarifa obliga a recompilar y desplegar todo el monolito.
    private static final double TARIFA_BASE = 12.50;
    private static final double TARIFA_KM = 0.85;
    private static final double RECARGO_LIMA = 1.15;

    public LogisticaService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * PROBLEMA 3 -- Metodo "Dios": valida, calcula tarifas, arma SQL a mano,
     * persiste, cambia estados y notifica. Cinco responsabilidades en un solo
     * lugar, imposible de testear por partes.
     *
     * PROBLEMA 4 -- Concatenacion de strings para armar SQL. Inyeccion SQL
     * de manual: un destino con comilla simple rompe la consulta o algo peor.
     *
     * PROBLEMA 5 -- Devuelve Map<String,Object>. Sin contrato, sin tipos.
     * Quien consume esto adivina las claves leyendo el codigo fuente.
     */
    public Map<String, Object> registrarGuia(String cliente,
                                             String destino,
                                             double kilometros,
                                             String observaciones) {

        Map<String, Object> resultado = new HashMap<>();

        // PROBLEMA 6 -- Validaciones a medias y mensajes en el mismo Map.
        if (cliente == null || cliente.trim().isEmpty()) {
            resultado.put("error", "cliente vacio");
            return resultado;
        }
        if (kilometros <= 0) {
            resultado.put("error", "km invalido");
            return resultado;
        }

        // Calculo de tarifa embebido en la capa de acceso a datos
        double tarifa = TARIFA_BASE + (kilometros * TARIFA_KM);
        if (destino != null && destino.toUpperCase().contains("LIMA")) {
            tarifa = tarifa * RECARGO_LIMA;
        }

        contadorGuias++;
        String numeroGuia = "GR-" + System.currentTimeMillis() + "-" + contadorGuias;

        Connection conn = null;
        Statement st = null;
        try {
            conn = dataSource.getConnection();

            // PROBLEMA 7 -- SQL concatenado. Vulnerable y sin plan cacheado.
            String sql = "INSERT INTO guia_remision "
                    + "(numero, cliente, destino, kilometros, tarifa, estado, observaciones) "
                    + "VALUES ('" + numeroGuia + "', '"
                    + cliente + "', '"
                    + destino + "', "
                    + kilometros + ", "
                    + tarifa + ", "
                    + "'REGISTRADA', '"
                    + observaciones + "')";

            st = conn.createStatement();
            st.executeUpdate(sql);

            // PROBLEMA 8 -- Sin transaccion explicita. Si el envio de correo
            // de abajo falla, la guia ya quedo grabada y los datos se separan.
            enviarCorreoNotificacion(cliente, numeroGuia);

            resultado.put("numero", numeroGuia);
            resultado.put("tarifa", tarifa);
            resultado.put("estado", "REGISTRADA");

        } catch (SQLException e) {
            // PROBLEMA 9 -- Excepcion tragada. El error muere en la consola
            // del servidor y el cliente recibe un 200 con un Map vacio.
            e.printStackTrace();
            resultado.put("error", "error al grabar");
        } finally {
            // PROBLEMA 10 -- Cierre manual de recursos, propenso a fugas.
            try { if (st != null) st.close(); } catch (SQLException ignored) { }
            try { if (conn != null) conn.close(); } catch (SQLException ignored) { }
        }

        return resultado;
    }

    /**
     * PROBLEMA 11 -- El sustento de entrega (POD) vive en la misma clase que
     * el transporte. Dos procesos de negocio distintos, acoplados en el mismo
     * despliegue: un cambio en POD obliga a redesplegar transporte.
     */
    public Map<String, Object> registrarEntrega(String numeroGuia,
                                                String receptor,
                                                String dni) {

        Map<String, Object> resultado = new HashMap<>();
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;

        try {
            conn = dataSource.getConnection();
            st = conn.createStatement();

            // PROBLEMA 12 -- SELECT * y lectura por indice de columna.
            // Agregar una columna a la tabla rompe este metodo en silencio.
            rs = st.executeQuery("SELECT * FROM guia_remision WHERE numero = '" + numeroGuia + "'");

            if (!rs.next()) {
                resultado.put("error", "guia no existe");
                return resultado;
            }

            String estadoActual = rs.getString(6);

            // PROBLEMA 13 -- Maquina de estados con strings sueltos.
            // Un typo ("ENTREGADO" vs "ENTREGADA") pasa la compilacion.
            if ("ENTREGADA".equals(estadoActual)) {
                resultado.put("error", "guia ya entregada");
                return resultado;
            }

            st.executeUpdate("UPDATE guia_remision SET estado = 'ENTREGADA' "
                    + "WHERE numero = '" + numeroGuia + "'");

            st.executeUpdate("INSERT INTO prueba_entrega (numero_guia, receptor, dni, fecha) "
                    + "VALUES ('" + numeroGuia + "', '" + receptor + "', '" + dni + "', NOW())");

            resultado.put("numero", numeroGuia);
            resultado.put("estado", "ENTREGADA");

        } catch (SQLException e) {
            e.printStackTrace();
            resultado.put("error", "error al registrar entrega");
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException ignored) { }
            try { if (st != null) st.close(); } catch (SQLException ignored) { }
            try { if (conn != null) conn.close(); } catch (SQLException ignored) { }
        }

        return resultado;
    }

    /**
     * PROBLEMA 14 -- Listado sin paginacion. Con 200 registros va bien; con
     * dos millones tumba la memoria del servidor.
     */
    public List<Map<String, Object>> listarGuias() {
        List<Map<String, Object>> lista = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM guia_remision");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> fila = new HashMap<>();
                fila.put("numero", rs.getString("numero"));
                fila.put("cliente", rs.getString("cliente"));
                fila.put("destino", rs.getString("destino"));
                fila.put("tarifa", rs.getDouble("tarifa"));
                fila.put("estado", rs.getString("estado"));
                lista.add(fila);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    /**
     * PROBLEMA 15 -- Notificacion sincrona dentro del flujo transaccional.
     * Si el servidor de correo tarda 30 segundos, el usuario espera 30
     * segundos. Si se cae, se cae el registro de la guia.
     */
    private void enviarCorreoNotificacion(String cliente, String numeroGuia) {
        System.out.println("[MAIL] Notificando a " + cliente + " la guia " + numeroGuia);
        try {
            Thread.sleep(150); // simula la latencia del servidor SMTP
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
