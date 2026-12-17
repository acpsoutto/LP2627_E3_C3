package lp.JavaFxClient.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * DTO (Data Transfer Object) que representa os dados públicos ou de sessão de um utilizador
 * trocados entre a API REST e o cliente JavaFX.
 *
 * <p>A anotação {@code @JsonIgnoreProperties(ignoreUnknown = true)} evita falhas na
 * desserialização caso a resposta JSON da API inclua propriedades adicionais (por exemplo,
 * campos internos ou metadados).</p>
 *
 * @param id   identificador único do utilizador
 * @param nome nome do utilizador apresentado na aplicação
 * @param email endereço de correio eletrónico do utilizador
 * @param tipo perfil ou estado de acesso do utilizador ({@code NORMAL}, {@code GESTOR} ou {@code BANIDO})
 */

@JsonIgnoreProperties(ignoreUnknown = true)
public record UtilizadorDTO(
		int id, 
		String nome, 
		String email, 
		TipoUtilizador tipo
	) {
}

