package lp.JavaFxClient.dto;

public enum TipoAnuncio {
	
    ENCONTRADO("Encontrado"),
    PERDIDO("Perdido");

    private final String rotulo;

    private TipoAnuncio(String rotulo) {
        this.rotulo = rotulo;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
