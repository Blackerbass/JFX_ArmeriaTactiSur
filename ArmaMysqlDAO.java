package cl.duoc.armeria.dao;

import cl.duoc.armeria.model.Arma;
import cl.duoc.armeria.model.Cliente;
import cl.duoc.armeria.model.Escopeta;
import cl.duoc.armeria.model.FusilAsalto;
import cl.duoc.armeria.model.Pistola;
import cl.duoc.armeria.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ArmaMysqlDAO implements ArmaDAO {

    private void crearTablasSiNoExisten(Connection conn) throws SQLException {
        String sqlClientes = "CREATE TABLE IF NOT EXISTS clientes ("
                + "rut VARCHAR(12) PRIMARY KEY, "
                + "nombre_completo VARCHAR(120) NOT NULL, "
                + "telefono VARCHAR(9) NOT NULL"
                + ")";

        String sqlArmas = "CREATE TABLE IF NOT EXISTS armas ("
                + "numero_serie VARCHAR(8) PRIMARY KEY, "
                + "tipo VARCHAR(20) NOT NULL, "
                + "calibre VARCHAR(20) NOT NULL, "
                + "peso_kg DECIMAL(5,2) NOT NULL, "
                + "condicion_papeles VARCHAR(30) NOT NULL, "
                + "estado VARCHAR(25) NOT NULL, "
                + "rut_cliente VARCHAR(12) NOT NULL, "
                + "FOREIGN KEY (rut_cliente) REFERENCES clientes(rut) ON UPDATE CASCADE ON DELETE RESTRICT"
                + ")";

        String sqlEscopetas = "CREATE TABLE IF NOT EXISTS escopetas ("
                + "numero_serie VARCHAR(8) PRIMARY KEY, "
                + "tipo_uso VARCHAR(20) NOT NULL, "
                + "capacidad_cartuchos INT NOT NULL, "
                + "FOREIGN KEY (numero_serie) REFERENCES armas(numero_serie) ON UPDATE CASCADE ON DELETE CASCADE"
                + ")";

        String sqlPistolas = "CREATE TABLE IF NOT EXISTS pistolas ("
                + "numero_serie VARCHAR(8) PRIMARY KEY, "
                + "modelo_pistola VARCHAR(20) NOT NULL, "
                + "capacidad_cargador INT NOT NULL, "
                + "FOREIGN KEY (numero_serie) REFERENCES armas(numero_serie) ON UPDATE CASCADE ON DELETE CASCADE"
                + ")";

        String sqlFusiles = "CREATE TABLE IF NOT EXISTS fusiles_asalto ("
                + "numero_serie VARCHAR(8) PRIMARY KEY, "
                + "plataforma VARCHAR(20) NOT NULL, "
                + "modo_disparo VARCHAR(25) NOT NULL, "
                + "FOREIGN KEY (numero_serie) REFERENCES armas(numero_serie) ON UPDATE CASCADE ON DELETE CASCADE"
                + ")";

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sqlClientes);
            stmt.execute(sqlArmas);
            stmt.execute(sqlEscopetas);
            stmt.execute(sqlPistolas);
            stmt.execute(sqlFusiles);
        }
    }

    private void guardarCliente(Connection conn, Cliente cliente) throws SQLException, PersistenciaException {
        String sqlBuscar = "SELECT COUNT(*) FROM clientes WHERE UPPER(rut) = UPPER(?)";
        boolean existe = false;

        try (PreparedStatement pstmt = conn.prepareStatement(sqlBuscar)) {
            pstmt.setString(1, cliente.getRut());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    existe = true;
                }
            }
        }

        if (existe) {
            String sqlUpdate = "UPDATE clientes SET nombre_completo = ?, telefono = ? WHERE UPPER(rut) = UPPER(?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlUpdate)) {
                pstmt.setString(1, cliente.getNombreCompleto());
                pstmt.setString(2, cliente.getTelefono());
                pstmt.setString(3, cliente.getRut());
                int filas = pstmt.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No se pudo actualizar los datos del cliente asociado.");
                }
            }
        } else {
            String sqlInsert = "INSERT INTO clientes (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlInsert)) {
                pstmt.setString(1, cliente.getRut());
                pstmt.setString(2, cliente.getNombreCompleto());
                pstmt.setString(3, cliente.getTelefono());
                int filas = pstmt.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No se pudo registrar el cliente asociado.");
                }
            }
        }
    }

    @Override
    public List<Arma> obtenerTodos() throws PersistenciaException {
        List<Arma> lista = new ArrayList<>();
        String sql = "SELECT a.numero_serie, a.tipo, a.calibre, a.peso_kg, a.condicion_papeles, a.estado, "
                + "a.rut_cliente, c.nombre_completo, c.telefono, "
                + "e.tipo_uso, e.capacidad_cartuchos, "
                + "p.modelo_pistola, p.capacidad_cargador, "
                + "f.plataforma, f.modo_disparo "
                + "FROM armas a "
                + "INNER JOIN clientes c ON a.rut_cliente = c.rut "
                + "LEFT JOIN escopetas e ON a.numero_serie = e.numero_serie "
                + "LEFT JOIN pistolas p ON a.numero_serie = p.numero_serie "
                + "LEFT JOIN fusiles_asalto f ON a.numero_serie = f.numero_serie "
                + "ORDER BY a.numero_serie ASC";

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            crearTablasSiNoExisten(conn);

            try (PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {
                    Cliente cliente = new Cliente(
                            rs.getString("rut_cliente"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono")
                    );

                    String serie = rs.getString("numero_serie");
                    String tipo = rs.getString("tipo");
                    String calibre = rs.getString("calibre");
                    double peso = rs.getDouble("peso_kg");
                    String papeles = rs.getString("condicion_papeles");
                    String estado = rs.getString("estado");

                    if ("ESCOPETA".equals(tipo)) {
                        String uso = rs.getString("tipo_uso");
                        int cartuchos = rs.getInt("capacidad_cartuchos");
                        lista.add(new Escopeta(serie, calibre, peso, papeles, estado, cliente, uso, cartuchos));
                    } else if ("PISTOLA".equals(tipo)) {
                        String modelo = rs.getString("modelo_pistola");
                        int cargador = rs.getInt("capacidad_cargador");
                        lista.add(new Pistola(serie, calibre, peso, papeles, estado, cliente, modelo, cargador));
                    } else if ("FUSIL".equals(tipo)) {
                        String plataforma = rs.getString("plataforma");
                        String modo = rs.getString("modo_disparo");
                        lista.add(new FusilAsalto(serie, calibre, peso, papeles, estado, cliente, plataforma, modo));
                    }
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar las armas en MySQL: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }

        return lista;
    }

    @Override
    public void registrar(Arma arma) throws PersistenciaException {
        if (arma == null) {
            throw new PersistenciaException("No se puede registrar un arma nula.");
        }

        String serieNueva = arma.getNumeroSerie().trim().toUpperCase();
        String tipoCodigo = obtenerCodigoTipo(arma);

        String sqlArma = "INSERT INTO armas (numero_serie, tipo, calibre, peso_kg, condicion_papeles, estado, rut_cliente) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            crearTablasSiNoExisten(conn);
            conn.setAutoCommit(false);

            guardarCliente(conn, arma.getCliente());

            try (PreparedStatement pstmtArma = conn.prepareStatement(sqlArma)) {
                pstmtArma.setString(1, serieNueva);
                pstmtArma.setString(2, tipoCodigo);
                pstmtArma.setString(3, arma.getCalibre());
                pstmtArma.setDouble(4, arma.getPesoKg());
                pstmtArma.setString(5, arma.getCondicionPapeles());
                pstmtArma.setString(6, arma.getEstado());
                pstmtArma.setString(7, arma.getCliente().getRut());

                int filasPadre = pstmtArma.executeUpdate();
                if (filasPadre == 0) {
                    throw new PersistenciaException("No se pudo insertar el registro principal del arma.");
                }
            }

            insertarSubtipo(conn, serieNueva, arma);
            conn.commit();
        } catch (SQLException e) {
            revertirTransaccion(conn);
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe un arma registrada con el número de serie " + serieNueva + ".", e);
            }
            throw new PersistenciaException("Error al guardar el arma en MySQL: " + e.getMessage(), e);
        } catch (PersistenciaException e) {
            revertirTransaccion(conn);
            throw e;
        } finally {
            restaurarAutoCommit(conn);
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void actualizar(String serieOriginal, Arma arma) throws PersistenciaException {
        if (arma == null || serieOriginal == null || serieOriginal.isBlank()) {
            throw new PersistenciaException("Datos inválidos para actualizar el arma.");
        }

        String serie = serieOriginal.trim().toUpperCase();
        String sqlArma = "UPDATE armas SET calibre = ?, peso_kg = ?, condicion_papeles = ?, estado = ?, rut_cliente = ? "
                + "WHERE UPPER(numero_serie) = UPPER(?)";

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            crearTablasSiNoExisten(conn);
            conn.setAutoCommit(false);

            guardarCliente(conn, arma.getCliente());

            try (PreparedStatement pstmtArma = conn.prepareStatement(sqlArma)) {
                pstmtArma.setString(1, arma.getCalibre());
                pstmtArma.setDouble(2, arma.getPesoKg());
                pstmtArma.setString(3, arma.getCondicionPapeles());
                pstmtArma.setString(4, arma.getEstado());
                pstmtArma.setString(5, arma.getCliente().getRut());
                pstmtArma.setString(6, serie);

                int filasPadre = pstmtArma.executeUpdate();
                if (filasPadre == 0) {
                    throw new PersistenciaException("No se encontró el arma " + serie + " para actualizar.");
                }
            }

            actualizarSubtipo(conn, serie, arma);
            conn.commit();
        } catch (SQLException e) {
            revertirTransaccion(conn);
            throw new PersistenciaException("Error al actualizar el arma en MySQL: " + e.getMessage(), e);
        } catch (PersistenciaException e) {
            revertirTransaccion(conn);
            throw e;
        } finally {
            restaurarAutoCommit(conn);
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void eliminar(String numeroSerie) throws PersistenciaException {
        if (numeroSerie == null || numeroSerie.isBlank()) {
            throw new PersistenciaException("Debe indicar un número de serie válido para eliminar.");
        }

        String sql = "DELETE FROM armas WHERE UPPER(numero_serie) = UPPER(?)";

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            crearTablasSiNoExisten(conn);

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, numeroSerie.trim());
                int filas = pstmt.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No se encontró ningún arma con el número de serie " + numeroSerie + ".");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el arma en MySQL: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    private String obtenerCodigoTipo(Arma arma) throws PersistenciaException {
        if (arma instanceof Escopeta) {
            return "ESCOPETA";
        }
        if (arma instanceof Pistola) {
            return "PISTOLA";
        }
        if (arma instanceof FusilAsalto) {
            return "FUSIL";
        }
        throw new PersistenciaException("Tipo de arma no soportado.");
    }

    private void insertarSubtipo(Connection conn, String serie, Arma arma) throws SQLException, PersistenciaException {
        if (arma instanceof Escopeta escopeta) {
            String sql = "INSERT INTO escopetas (numero_serie, tipo_uso, capacidad_cartuchos) VALUES (?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, serie);
                pstmt.setString(2, escopeta.getTipoUso());
                pstmt.setInt(3, escopeta.getCapacidadCartuchos());
                if (pstmt.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo guardar el detalle técnico de la escopeta.");
                }
            }
        } else if (arma instanceof Pistola pistola) {
            String sql = "INSERT INTO pistolas (numero_serie, modelo_pistola, capacidad_cargador) VALUES (?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, serie);
                pstmt.setString(2, pistola.getModelo());
                pstmt.setInt(3, pistola.getCapacidadCargador());
                if (pstmt.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo guardar el detalle técnico de la pistola.");
                }
            }
        } else if (arma instanceof FusilAsalto fusil) {
            String sql = "INSERT INTO fusiles_asalto (numero_serie, plataforma, modo_disparo) VALUES (?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, serie);
                pstmt.setString(2, fusil.getPlataforma());
                pstmt.setString(3, fusil.getModoDisparo());
                if (pstmt.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo guardar el detalle técnico del fusil.");
                }
            }
        }
    }

    private void actualizarSubtipo(Connection conn, String serie, Arma arma) throws SQLException, PersistenciaException {
        if (arma instanceof Escopeta escopeta) {
            String sql = "UPDATE escopetas SET tipo_uso = ?, capacidad_cartuchos = ? WHERE UPPER(numero_serie) = UPPER(?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, escopeta.getTipoUso());
                pstmt.setInt(2, escopeta.getCapacidadCartuchos());
                pstmt.setString(3, serie);
                if (pstmt.executeUpdate() == 0) {
                    throw new PersistenciaException("No se encontró el detalle técnico de la escopeta.");
                }
            }
        } else if (arma instanceof Pistola pistola) {
            String sql = "UPDATE pistolas SET modelo_pistola = ?, capacidad_cargador = ? WHERE UPPER(numero_serie) = UPPER(?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, pistola.getModelo());
                pstmt.setInt(2, pistola.getCapacidadCargador());
                pstmt.setString(3, serie);
                if (pstmt.executeUpdate() == 0) {
                    throw new PersistenciaException("No se encontró el detalle técnico de la pistola.");
                }
            }
        } else if (arma instanceof FusilAsalto fusil) {
            String sql = "UPDATE fusiles_asalto SET plataforma = ?, modo_disparo = ? WHERE UPPER(numero_serie) = UPPER(?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, fusil.getPlataforma());
                pstmt.setString(2, fusil.getModoDisparo());
                pstmt.setString(3, serie);
                if (pstmt.executeUpdate() == 0) {
                    throw new PersistenciaException("No se encontró el detalle técnico del fusil.");
                }
            }
        }
    }

    private void revertirTransaccion(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void restaurarAutoCommit(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }
}
