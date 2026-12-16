package lp.JavaFxClient.dto;

import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;


@JsonIgnoreProperties(ignoreUnknown = true)

public record AnuncioDTO(
		Integer id,
		TipoAnuncio tipo,          
		String titulo,
		Categoria categoria,
		String cor,
		String descricao,
		String localizacao,
		LocalDate dataPerda,
		LocalDate dataPublicacao,
		Estado estado,
		Integer publicadorId,
		String publicadorNome ) {}
