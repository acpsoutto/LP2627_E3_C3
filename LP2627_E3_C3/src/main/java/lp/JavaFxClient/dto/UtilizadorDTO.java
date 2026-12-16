package lp.JavaFxClient.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UtilizadorDTO(
		int id, 
		String nome, 
		String email, 
		TipoUtilizador tipo
	) {
}

