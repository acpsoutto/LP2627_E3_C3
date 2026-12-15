package lp.JavaFxClient.dto;

import java.time.LocalDate;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true) 
public record ChatDTO(
		Integer id, 
		Integer anuncioId, 
		LocalDate dataCriacao, 
		List<Integer> utilizadorIds
) {}