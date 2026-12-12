package cl.duoc.armeria.model;

import java.util.List;

public class Pistola extends Arma {

    public static final String TIPO = "Pistola";
    public static final List<String> MODELOS_VALIDOS = List.of("9mm", "Revólver", "Magnum");
    private static final double PRECIO_BASE = 380000;

    private String modelo;
    private int capacidadCargador;

    public Pistola(String numeroSerie, String calibre, double pesoKg,
                   String condicionPapeles, String estado, Cliente cliente,
                   String modelo, int capacidadCargador) {
        super(numeroSerie, calibre, pesoKg, condicionPapeles, estado, cliente);
        setModelo(modelo);
        setCapacidadCargador(capacidadCargador);
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || !MODELOS_VALIDOS.contains(modelo)) {
            throw new IllegalArgumentException("Modelo (Pistola): debe ser 9mm, Revólver o Magnum.");
        }
        this.modelo = modelo;
    }

    public int getCapacidadCargador() {
        return capacidadCargador;
    }

    public void setCapacidadCargador(int capacidadCargador) {
        if (capacidadCargador < 5 || capacidadCargador > 20) {
            throw new IllegalArgumentException("Capacidad de cargador o tambor: debe estar entre 5 y 20 balas.");
        }
        this.capacidadCargador = capacidadCargador;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        double precio = PRECIO_BASE;
        if ("Magnum".equals(modelo)) {
            precio += 120000;
        } else if ("Revólver".equals(modelo)) {
            precio += 40000;
        }
        return precio + calcularRecargoPapeles();
    }

    @Override
    public boolean validarEspecificacion() {
        return ("9mm".equals(getCalibre()) || ".44 Magnum".equals(getCalibre()))
                && getPesoKg() >= 0.5 && getPesoKg() <= 2.5;
    }

    @Override
    public String obtenerDetalleTecnico() {
        return "Modelo: " + modelo + " | Capacidad: " + capacidadCargador + " balas";
    }

    @Override
    public String obtenerReglaEspecificacion() {
        return "Una Pistola requiere calibre 9mm o .44 Magnum y peso entre 0.5 y 2.5 kg.";
    }
}
