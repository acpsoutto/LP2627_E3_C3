package lp.JavaFxClient.dto;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;


/**
 * DTO (Data Transfer Object) que representa uma mensagem trocada numa conversa
 * entre a API REST e o cliente JavaFX.
 *
 * <p>A anotação {@code @JsonIgnoreProperties(ignoreUnknown = true)} garante que
 * campos extra presentes no JSON devolvido pela API não causam falhas na desserialização.</p>
 *
 * @param id        identificador único da mensagem
 * @param chatId    identificador do chat a que a mensagem pertence
 * @param emissorId identificador do utilizador que enviou a mensagem
 * @param hora      data e hora em que a mensagem foi enviada
 * @param texto     conteúdo textual da mensagem
 */

@JsonIgnoreProperties(ignoreUnknown = true)
public record MensagemDTO(
		Integer id, 
		Integer chatId, 
		Integer emissorId, 
		LocalDateTime hora, 
		String texto
		) {}