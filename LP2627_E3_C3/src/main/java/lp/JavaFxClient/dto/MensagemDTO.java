package lp.JavaFxClient.dto;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record MensagemDTO(
		Integer id, 
		Integer chatId, 
		Integer emissorId, 
		LocalDateTime hora, 
		String texto
) {}
