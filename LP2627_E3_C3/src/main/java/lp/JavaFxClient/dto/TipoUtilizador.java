package lp.JavaFxClient.dto;

/**
 * Enumeração que define os tipos de perfil ou estado de acesso de um utilizador
 * no cliente JavaFX e na API REST.
 */

public enum TipoUtilizador {
	
    NORMAL("Normal"),
    GESTOR("Gestor"),
    BANIDO("Banido");

    private final String rotulo;

    
    /**
     * Inicializa a constante do tipo de utilizador com o respetivo rótulo legível.
     *
     * @param rotulo texto descritivo apresentado na interface JavaFX
     */
    private TipoUtilizador(String rotulo) {
        this.rotulo = rotulo;
    }

    /**
     * Devolve o rótulo legível do tipo de utilizador para exibição na interface.
     *
     * @return rótulo descritivo do tipo de utilizador
     */
    @Override
    public String toString() {
        return rotulo;
    }
}
