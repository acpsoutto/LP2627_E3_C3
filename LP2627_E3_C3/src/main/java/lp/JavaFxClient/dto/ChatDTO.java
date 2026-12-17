package lp.JavaFxClient.dto;

import java.time.LocalDate;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;


/**
 * DTO (Data Transfer Object) que representa uma conversa de chat associada a um anúncio
 * entre a API REST e o cliente JavaFX.
 *
 * <p>A anotação {@code @JsonIgnoreProperties(ignoreUnknown = true)} evita falhas na
 * desserialização caso a resposta JSON da API inclua campos adicionais.</p>
 *
 * @param id            identificador único do chat
 * @param anuncioId     identificador do anúncio ao qual o chat pertence
 * @param dataCriacao   data em que o chat foi criado
 * @param utilizadorIds lista de identificadores dos utilizadores participantes no chat
 */


@JsonIgnoreProperties(ignoreUnknown = true) 
public record ChatDTO(
		Integer id, 
		Integer anuncioId, 
		LocalDate dataCriacao, 
		List<Integer> utilizadorIds
) {}