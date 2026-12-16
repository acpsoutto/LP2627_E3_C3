package lp.JavaFxClient.dto;

import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;


@JsonIgnoreProperties(ignoreUnknown = true)

public record AnuncioDTO(
		Integer id,
		String tipo,          
		String titulo,
		String descricao,
		String categoria,
		String cor,
		String localizacao,
		LocalDate dataPublicacao,
		String estado,
		Integer utilizadorId
) {}
