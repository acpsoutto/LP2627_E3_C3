package lp.JavaFxClient.dto;

public enum Categoria {
	
	ELETRONICOS("Eletrónicos"),
    LIVROS("Livros"),
    MATERIAL_ESCRITA("Material de escrita"),
    ROUPA("Roupa"),
    OUTROS("Outros");

    private final String rotulo;

    private Categoria (String rotulo) {
        this.rotulo = rotulo;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
