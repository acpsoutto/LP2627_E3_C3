package lp.JavaFxClient.dto;

public enum Estado {
	
    PENDENTE("Pendente"),
    RESOLVIDO("Resolvido"),
    APAGADO_RESOLVIDO("Apagado (resolvido)"),
    APAGADO_PENDENTE("Apagado (pendente)"),
    DESCARTADO("Descartada"),
    ACEITE("Aceite");

    private final String rotulo;

    private Estado(String rotulo) {
        this.rotulo = rotulo;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
