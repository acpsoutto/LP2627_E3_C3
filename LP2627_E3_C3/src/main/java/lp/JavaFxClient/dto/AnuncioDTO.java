package lp.JavaFxClient.dto;

import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;


@JsonIgnoreProperties(ignoreUnknown = true)

public record AnuncioDTO(
		Integer id,
		Tipo tipo,          
		String titulo,
		Categoria categoria,
		String cor,
		String descricao,
		String localizacao,
		LocalDate dataPerda,
		LocalDate dataPublicacao,
		EstadoDTO estado,
		Integer publicadorId,
		String publicadorNome
) {
	public record Novo(
			int utilizadorId, 
			Tipo tipo, 
			String titulo, 
			Categoria categoria,
            String cor, 
            String descricao, 
            String localizacao, 
            LocalDate dataPerda
            ) {}

	   public enum Tipo {
	        ENCONTRADO("Encontrado"),
	        PERDIDO("Perdido");

	        private final String rotulo;

	        Tipo(String rotulo) {
	            this.rotulo = rotulo;
	        }

	        @Override
	        public String toString() {
	            return rotulo;
	        }
	    }

	    public enum Categoria {
	        ELETRONICOS("Eletrónicos"),
	        LIVROS("Livros"),
	        MATERIAL_ESCRITA("Material de escrita"),
	        ROUPA("Roupa"),
	        OUTROS("Outros");

	        private final String rotulo;

	        Categoria(String rotulo) {
	            this.rotulo = rotulo;
	        }

	        @Override
	        public String toString() {
	            return rotulo;
	        }
	    }
}
