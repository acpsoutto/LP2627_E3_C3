package lp.JavaFxClient.dto;

/**
 * Enumeração que define os tipos de anúncio disponíveis no cliente JavaFX
 * e na API REST: objetos encontrados ou objetos perdidos.
 */

public enum TipoAnuncio {
	
    ENCONTRADO("Encontrado"),
    PERDIDO("Perdido");

    private final String rotulo;

    /**
     * Inicializa a constante do tipo de anúncio com o respetivo rótulo legível.
     *
     * @param rotulo texto descritivo apresentado na interface JavaFX
     */
    private TipoAnuncio(String rotulo) {
        this.rotulo = rotulo;
    }

    /**
     * Devolve o rótulo legível do tipo de anúncio para exibição na interface.
     *
     * @return rótulo descritivo do tipo de anúncio
     */
    @Override
    public String toString() {
        return rotulo;
    }
}
