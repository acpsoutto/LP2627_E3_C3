package lp.JavaFxClient.dto;

/**
 * Enumeração que representa os possíveis estados de entidades no cliente JavaFX
 * (como anúncios ou denúncias) recebidos ou enviados para a API REST.
 */

public enum Estado {
	
    PENDENTE("Pendente"),
    RESOLVIDO("Resolvido"),
    APAGADO_RESOLVIDO("Apagado (resolvido)"),
    APAGADO_PENDENTE("Apagado (pendente)"),
    DESCARTADO("Descartada"),
    ACEITE("Aceite");

    private final String rotulo;

    /**
     * Inicializa a constante de estado com o respetivo rótulo legível.
     *
     * @param rotulo texto apresentado na interface do utilizador
     */
    
    private Estado(String rotulo) {
        this.rotulo = rotulo;
    }

    /**
     * Devolve o rótulo legível do estado para apresentação na interface.
     *
     * @return texto descritivo do estado
     */
    @Override
    public String toString() {
        return rotulo;
    }
}
