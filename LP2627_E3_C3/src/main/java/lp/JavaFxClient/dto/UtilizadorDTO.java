package lp.JavaFxClient.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UtilizadorDTO(
		int id, 
		String nome, 
		String email, 
		Tipo tipo
	) {
    public enum Tipo {
        NORMAL("Normal"),
        GESTOR("Gestor"),
        BANIDO("Banido");

        private final String rotulo;

        Tipo(String rotulo) {
            this.rotulo = rotulo;
        }

        @Override
        public String toString() {
            return rotulo;
        }
    }

    public record Login(String email, String password) {}
    public record Dados(String nome, String email, String password) {}
}

