package lp.JavaFxClient.dto;

import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;


/**
 * DTO (Data Transfer Object) que representa um anúncio de objeto perdido ou encontrado
 * trocado entre a API REST e o cliente JavaFX.
 *
 * <p>A anotação {@code @JsonIgnoreProperties(ignoreUnknown = true)} garante que,
 * se a API devolver campos adicionais no JSON, a desserialização com Jackson não falha.</p>
 *
 * @param id               identificador único do anúncio
 * @param tipo             tipo de anúncio ({@code PERDIDO} ou {@code ENCONTRADO})
 * @param titulo           título resumido do anúncio
 * @param categoria        categoria do objeto
 * @param cor              cor predominante do objeto
 * @param descricao        descrição detalhada do objeto
 * @param localizacao      local onde o objeto foi encontrado (aplicável a anúncios encontrados)
 * @param dataPerda        data em que o objeto foi perdido (aplicável a anúncios perdidos)
 * @param dataPublicacao   data em que o anúncio foi publicado
 * @param estado           estado atual do anúncio (ex.: ativo ou resolvido)
 * @param publicadorId     identificador do utilizador que criou o anúncio
 * @param publicadorNome   nome do utilizador que publicou o anúncio
 */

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
