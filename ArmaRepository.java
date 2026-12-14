package cl.duoc.armeria.repository;

import cl.duoc.armeria.dao.ArmaDAO;
import cl.duoc.armeria.dao.PersistenciaException;
import cl.duoc.armeria.model.Arma;
import cl.duoc.armeria.model.Escopeta;
import cl.duoc.armeria.model.FusilAsalto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ArmaRepository {

    private final ArmaDAO armaDAO;
    private final List<Arma> inventario = new ArrayList<>();

    public ArmaRepository(ArmaDAO armaDAO) {
        if (armaDAO == null) {
            throw new IllegalArgumentException("El DAO no puede ser nulo.");
        }
        this.armaDAO = armaDAO;
    }

    public List<Arma> obtenerTodos() throws PersistenciaException {
        sincronizar();
        return Collections.unmodifiableList(inventario);
    }

    public List<Arma> obtenerPublicas() throws PersistenciaException {
        sincronizar();
        List<Arma> publicas = new ArrayList<>();
        for (Arma arma : inventario) {
            if (!arma.esFantasma()) {
                publicas.add(arma);
            }
        }
        return publicas;
    }

    public List<Arma> obtenerFantasmas() throws PersistenciaException {
        sincronizar();
        List<Arma> fantasmas = new ArrayList<>();
        for (Arma arma : inventario) {
            if (arma.esFantasma()) {
                fantasmas.add(arma);
            }
        }
        return fantasmas;
    }

    public List<Arma> buscar(String textoBusqueda) {
        List<Arma> resultados = new ArrayList<>();
        String filtro = textoBusqueda == null ? "" : textoBusqueda.trim().toLowerCase();
        for (Arma arma : inventario) {
            if (arma.esFantasma() && coincideTexto(arma, filtro)) {
                resultados.add(arma);
            }
        }
        return resultados;
    }

    public List<Arma> buscar(String textoBusqueda, String tipoFiltro) {
        List<Arma> resultados = new ArrayList<>();
        String filtro = textoBusqueda == null ? "" : textoBusqueda.trim().toLowerCase();
        for (Arma arma : inventario) {
            if (arma.esFantasma()) {
                continue;
            }
            boolean coincideTipo = tipoFiltro == null
                    || "Todos".equals(tipoFiltro)
                    || arma.getTipo().equalsIgnoreCase(tipoFiltro);
            if (coincideTipo && coincideTexto(arma, filtro)) {
                resultados.add(arma);
            }
        }
        return resultados;
    }

    public String generarSiguienteCodigoFantasma() {
        int maxCorrelativo = 0;
        try {
            sincronizar();
            for (Arma arma : inventario) {
                String serie = arma.getNumeroSerie();
                if (serie != null && serie.startsWith("FAN-") && serie.length() == 8) {
                    int numero = Integer.parseInt(serie.substring(4));
                    if (numero > maxCorrelativo) {
                        maxCorrelativo = numero;
                    }
                }
            }
        } catch (PersistenciaException | NumberFormatException ignored) {
        }
        return String.format("FAN-%04d", maxCorrelativo + 1);
    }

    public void registrar(Arma arma) throws PersistenciaException {
        if (arma == null) {
            throw new PersistenciaException("No se puede registrar un arma nula.");
        }
        sincronizar();
        String serieNueva = arma.getNumeroSerie().trim().toUpperCase();
        for (Arma existente : inventario) {
            if (existente.getNumeroSerie().equalsIgnoreCase(serieNueva)) {
                throw new PersistenciaException("Ya existe un arma registrada con el número de serie " + serieNueva + ".");
            }
        }
        validarReglasNegocio(arma, null);
        armaDAO.registrar(arma);
        sincronizar();
    }

    public void actualizar(String serieOriginal, Arma arma) throws PersistenciaException {
        if (arma == null || serieOriginal == null || serieOriginal.isBlank()) {
            throw new PersistenciaException("Datos inválidos para actualizar el arma.");
        }
        sincronizar();
        validarReglasNegocio(arma, serieOriginal.trim());
        armaDAO.actualizar(serieOriginal, arma);
        sincronizar();
    }

    public void eliminar(String numeroSerie) throws PersistenciaException {
        armaDAO.eliminar(numeroSerie);
        sincronizar();
    }

    private void sincronizar() throws PersistenciaException {
        List<Arma> datosActualizados = armaDAO.obtenerTodos();
        inventario.clear();
        inventario.addAll(datosActualizados);
    }

    private boolean coincideTexto(Arma arma, String filtro) {
        return filtro.isEmpty()
                || arma.getNumeroSerie().toLowerCase().contains(filtro)
                || arma.getCliente().getRut().toLowerCase().contains(filtro)
                || arma.getCliente().getNombreCompleto().toLowerCase().contains(filtro);
    }

    private void validarReglasNegocio(Arma candidata, String serieExcluida) throws PersistenciaException {
        int armasCliente = 0;
        int activosPorTipo = 0;

        for (Arma existente : inventario) {
            if (serieExcluida != null && existente.getNumeroSerie().equalsIgnoreCase(serieExcluida)) {
                continue;
            }
            if (existente.getCliente().getRut().equalsIgnoreCase(candidata.getCliente().getRut())) {
                armasCliente++;
            }
            if (existente.getTipo().equals(candidata.getTipo()) && !"Entregada".equals(existente.getEstado())) {
                activosPorTipo++;
            }
        }

        if (armasCliente >= 3) {
            throw new PersistenciaException("El cliente " + candidata.getCliente().getRut()
                    + " ya alcanzó el límite máximo de 3 armas asociadas.");
        }

        if (!"Entregada".equals(candidata.getEstado())) {
            int limiteTipo = obtenerLimitePorTipo(candidata.getTipo());
            if (activosPorTipo >= limiteTipo) {
                throw new PersistenciaException("Se alcanzó la capacidad máxima en inventario sin entregar para "
                        + candidata.getTipo() + " (" + limiteTipo + " unidades).");
            }
        }
    }

    private int obtenerLimitePorTipo(String tipo) {
        if (FusilAsalto.TIPO.equals(tipo)) {
            return 5;
        }
        if (Escopeta.TIPO.equals(tipo)) {
            return 8;
        }
        return 12;
    }
}
