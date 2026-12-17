package lp.JavaFxClient.dto;


/**
 * Enumeração que representa as categorias disponíveis para classificar
 * os objetos perdidos ou encontrados na interface JavaFX.
 */


public enum Categoria {
	
	ELETRONICOS("Eletrónicos"),
    LIVROS("Livros"),
    MATERIAL_ESCRITA("Material de escrita"),
    ROUPA("Roupa"),
    OUTROS("Outros");

    private final String rotulo;

    /**
     * Inicializa a constante de categoria com o respetivo rótulo legível.
     *
     * @param rotulo texto descritivo apresentado na interface
     */
    private Categoria (String rotulo) {
        this.rotulo = rotulo;
    }

    /**
     * Devolve o rótulo legível da categoria em vez do nome da constante em maiúsculas.
     *
     * @return rótulo descritivo da categoria
     */
    @Override
    public String toString() {
        return rotulo;
    }
}
