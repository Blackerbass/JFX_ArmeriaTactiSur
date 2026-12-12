package cl.duoc.armeria.model;

import java.util.List;

public class FusilAsalto extends Arma {

    public static final String TIPO = "Fusil de Asalto";
    public static final List<String> PLATAFORMAS_VALIDAS = List.of("SCAR", "M4A1", "GALIL");
    public static final List<String> MODOS_VALIDOS = List.of("Semiautomático", "Ráfaga", "Automático");
    private static final double PRECIO_BASE = 1200000;

    private String plataforma;
    private String modoDisparo;

    public FusilAsalto(String numeroSerie, String calibre, double pesoKg,
                       String condicionPapeles, String estado, Cliente cliente,
                       String plataforma, String modoDisparo) {
        super(numeroSerie, calibre, pesoKg, condicionPapeles, estado, cliente);
        setPlataforma(plataforma);
        setModoDisparo(modoDisparo);
    }

    public String getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(String plataforma) {
        if (plataforma == null || !PLATAFORMAS_VALIDAS.contains(plataforma)) {
            throw new IllegalArgumentException("Plataforma (Fusil): debe ser SCAR, M4A1 o GALIL.");
        }
        this.plataforma = plataforma;
    }

    public String getModoDisparo() {
        return modoDisparo;
    }

    public void setModoDisparo(String modoDisparo) {
        if (modoDisparo == null || !MODOS_VALIDOS.contains(modoDisparo)) {
            throw new IllegalArgumentException("Modo de disparo: debe ser Semiautomático, Ráfaga o Automático.");
        }
        this.modoDisparo = modoDisparo;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        double precio = PRECIO_BASE;
        if ("SCAR".equals(plataforma)) {
            precio += 250000;
        } else if ("M4A1".equals(plataforma)) {
            precio += 150000;
        }
        return precio + calcularRecargoPapeles();
    }

    @Override
    public boolean validarEspecificacion() {
        return "5.56mm".equals(getCalibre()) && getPesoKg() >= 2.5 && getPesoKg() <= 6.5;
    }

    @Override
    public String obtenerDetalleTecnico() {
        return "Plataforma: " + plataforma + " | Modo: " + modoDisparo;
    }

    @Override
    public String obtenerReglaEspecificacion() {
        return "Un Fusil de Asalto requiere calibre 5.56mm y peso entre 2.5 y 6.5 kg.";
    }
}
