package lp.JavaFxClient.dto;

import java.time.LocalDate;

public record EstatisticaDTO (
		LocalDate dataInicio, 
		LocalDate dataFim,
        int objetosPerdidos, 
        int objetosEncontrados, 
        int objetosPerdidosResolvidos,
        String categoriaMaisPerdida, 
        String categoriaMaisEncontrada,
        int totalDenuncias, 
        int denunciasAceites, 
        int utilizadoresBanidos
) {}

