package cl.duoc.armeria.model;

import java.util.List;

public abstract class Arma implements Verificable {

    public static final List<String> CALIBRES_VALIDOS = List.of("9mm", "12 Gauge", "5.56mm", ".44 Magnum");
    public static final List<String> CONDICIONES_VALIDAS = List.of(
            "Con papeles",
            "Sin papeles",
            "Irrastreable / Fantasma"
    );
    public static final List<String> ESTADOS_VALIDOS = List.of(
            "Ingresada",
            "En revisión",
            "Lista para entrega",
            "Entregada"
    );

    private String numeroSerie;
    private String calibre;
    private double pesoKg;
    private String condicionPapeles;
    private String estado;
    private Cliente cliente;

    protected Arma(String numeroSerie, String calibre, double pesoKg,
                   String condicionPapeles, String estado, Cliente cliente) {
        setCondicionPapeles(condicionPapeles);
        setNumeroSerie(numeroSerie);
        setCalibre(calibre);
        setPesoKg(pesoKg);
        setEstado(estado == null || estado.isBlank() ? ESTADOS_VALIDOS.get(0) : estado);
        setCliente(cliente);
    }

    public String getNumeroSerie() {
        return numeroSerie;
    }

    public void setNumeroSerie(String numeroSerie) {
        if (numeroSerie == null || !numeroSerie.trim().toUpperCase().matches("^[A-Z]{3}-[0-9]{4}$")) {
            throw new IllegalArgumentException("Número de serie: debe cumplir el formato AAA-0000 (Ej: ARM-1024).");
        }
        String serieNormalizada = numeroSerie.trim().toUpperCase();
        if (esFantasma() && !serieNormalizada.startsWith("FAN-")) {
            throw new IllegalArgumentException("Las armas irrastreables deben usar código interno con prefijo FAN-0000.");
        }
        if (!esFantasma() && serieNormalizada.startsWith("FAN-")) {
            throw new IllegalArgumentException("El prefijo FAN- está reservado exclusivamente para armas irrastreables.");
        }
        this.numeroSerie = serieNormalizada;
    }

    public String getCalibre() {
        return calibre;
    }

    public void setCalibre(String calibre) {
        if (calibre == null || !CALIBRES_VALIDOS.contains(calibre)) {
            throw new IllegalArgumentException("Calibre: debe seleccionar un calibre válido de la lista.");
        }
        this.calibre = calibre;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        if (Double.isNaN(pesoKg) || Double.isInfinite(pesoKg) || pesoKg < 0.5 || pesoKg > 15.0) {
            throw new IllegalArgumentException("Peso (kg): debe estar entre 0.5 y 15.0 kg.");
        }
        this.pesoKg = pesoKg;
    }

    public String getCondicionPapeles() {
        return condicionPapeles;
    }

    public void setCondicionPapeles(String condicionPapeles) {
        if (condicionPapeles == null || !CONDICIONES_VALIDAS.contains(condicionPapeles)) {
            throw new IllegalArgumentException("Condición documental: debe seleccionar una opción válida.");
        }
        this.condicionPapeles = condicionPapeles;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !ESTADOS_VALIDOS.contains(estado)) {
            throw new IllegalArgumentException("Estado: debe seleccionar un estado válido.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente: debe asociar un cliente válido.");
        }
        this.cliente = cliente;
    }

    public boolean esFantasma() {
        return "Irrastreable / Fantasma".equals(condicionPapeles);
    }

    public String obtenerSiguienteEstado() {
        int indice = ESTADOS_VALIDOS.indexOf(estado);
        if (indice >= 0 && indice + 1 < ESTADOS_VALIDOS.size()) {
            return ESTADOS_VALIDOS.get(indice + 1);
        }
        return estado;
    }

    protected double calcularRecargoPapeles() {
        if ("Sin papeles".equals(condicionPapeles)) {
            return 150000;
        }
        if ("Irrastreable / Fantasma".equals(condicionPapeles)) {
            return 350000;
        }
        return 0;
    }

    public abstract String getTipo();

    public abstract double calcularPrecioFinal();

    public abstract String obtenerDetalleTecnico();

    public abstract String obtenerReglaEspecificacion();
}
