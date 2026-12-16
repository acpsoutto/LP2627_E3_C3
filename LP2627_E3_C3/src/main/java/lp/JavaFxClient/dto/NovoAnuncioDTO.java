package lp.JavaFxClient.dto;

import java.time.LocalDate;

public record NovoAnuncioDTO( 
	int utilizadorId,
    TipoAnuncio tipo,
    String titulo,
    Categoria categoria,
    String cor,
    String descricao,
    String localizacao,
    LocalDate dataPerda) {}

