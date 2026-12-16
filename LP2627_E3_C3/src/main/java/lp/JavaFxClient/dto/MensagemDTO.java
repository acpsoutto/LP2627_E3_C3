package lp.JavaFxClient.dto;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MensagemDTO(
		Integer id, 
		Integer chatId, 
		Integer emissorId, 
		LocalDateTime hora, 
		String texto
		) {
	 public record Nova(int emissorId, String texto) {}
}
