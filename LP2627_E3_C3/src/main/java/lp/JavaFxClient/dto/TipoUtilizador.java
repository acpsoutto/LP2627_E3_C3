package lp.JavaFxClient.dto;

public enum TipoUtilizador {
	
    NORMAL("Normal"),
    GESTOR("Gestor"),
    BANIDO("Banido");

    private final String rotulo;

    private TipoUtilizador(String rotulo) {
        this.rotulo = rotulo;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
