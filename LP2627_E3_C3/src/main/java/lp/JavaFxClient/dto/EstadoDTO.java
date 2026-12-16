package lp.JavaFxClient.dto;

public enum EstadoDTO {
    PENDENTE("Pendente"),
    RESOLVIDO("Resolvido"),
    APAGADO_RESOLVIDO("Apagado (resolvido)"),
    APAGADO_PENDENTE("Apagado (pendente)"),
    DESCARTADO("Descartada"),
    ACEITE("Aceite");
	
    private final String rotulo;

    EstadoDTO(String rotulo) {
        this.rotulo = rotulo;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}