package cl.duoc.armeria.model;

import java.util.List;

public class Escopeta extends Arma {

    public static final String TIPO = "Escopeta";
    public static final List<String> USOS_VALIDOS = List.of("Recortada", "Disturbios", "Caza");
    private static final double PRECIO_BASE = 450000;

    private String tipoUso;
    private int capacidadCartuchos;

    public Escopeta(String numeroSerie, String calibre, double pesoKg,
                    String condicionPapeles, String estado, Cliente cliente,
                    String tipoUso, int capacidadCartuchos) {
        super(numeroSerie, calibre, pesoKg, condicionPapeles, estado, cliente);
        setTipoUso(tipoUso);
        setCapacidadCartuchos(capacidadCartuchos);
    }

    public String getTipoUso() {
        return tipoUso;
    }

    public void setTipoUso(String tipoUso) {
        if (tipoUso == null || !USOS_VALIDOS.contains(tipoUso)) {
            throw new IllegalArgumentException("Tipo de uso (Escopeta): debe ser Recortada, Disturbios o Caza.");
        }
        this.tipoUso = tipoUso;
    }

    public int getCapacidadCartuchos() {
        return capacidadCartuchos;
    }

    public void setCapacidadCartuchos(int capacidadCartuchos) {
        if (capacidadCartuchos < 2 || capacidadCartuchos > 12) {
            throw new IllegalArgumentException("Capacidad de cartuchos: debe estar entre 2 y 12.");
        }
        this.capacidadCartuchos = capacidadCartuchos;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        double precio = PRECIO_BASE;
        if ("Disturbios".equals(tipoUso)) {
            precio += 80000;
        } else if ("Recortada".equals(tipoUso)) {
            precio += 50000;
        }
        return precio + calcularRecargoPapeles();
    }

    @Override
    public boolean validarEspecificacion() {
        return "12 Gauge".equals(getCalibre()) && getPesoKg() >= 2.0 && getPesoKg() <= 6.0;
    }

    @Override
    public String obtenerDetalleTecnico() {
        return "Uso: " + tipoUso + " | Cartuchos: " + capacidadCartuchos;
    }

    @Override
    public String obtenerReglaEspecificacion() {
        return "Una Escopeta requiere calibre 12 Gauge y peso entre 2.0 y 6.0 kg.";
    }
}
