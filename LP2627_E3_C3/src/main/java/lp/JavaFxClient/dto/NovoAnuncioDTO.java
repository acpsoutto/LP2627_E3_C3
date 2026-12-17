package lp.JavaFxClient.dto;

import java.time.LocalDate;


/**
 * DTO (Data Transfer Object) que transporta os dados necessários para criar
 * um novo anúncio a partir do cliente JavaFX para a API REST.
 *
 * @param utilizadorId identificador do utilizador que cria o anúncio
 * @param tipo         tipo de anúncio ({@code PERDIDO} ou {@code ENCONTRADO})
 * @param titulo       título resumido do anúncio
 * @param categoria    categoria do objeto
 * @param cor          cor predominante do objeto
 * @param descricao    descrição detalhada do objeto
 * @param localizacao  local onde o objeto foi encontrado (quando aplicável)
 * @param dataPerda    data em que o objeto foi perdido (quando aplicável)
 */


public record NovoAnuncioDTO( 
	int utilizadorId,
    TipoAnuncio tipo,
    String titulo,
    Categoria categoria,
    String cor,
    String descricao,
    String localizacao,
    LocalDate dataPerda) {}

