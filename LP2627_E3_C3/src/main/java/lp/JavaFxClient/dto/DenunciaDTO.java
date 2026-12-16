package lp.JavaFxClient.dto;

import java.time.LocalDateTime;

public record DenunciaDTO(int idDenuncia, 
						int idDenunciante, 
						String nomeDenunciante,
                        int idDenunciado, 
                        String nomeDenunciado, 
                        int idChat,                  
                        String motivo, 
                        EstadoDTO estado, 
                        LocalDateTime dataHora) {
    public record Nova(int idDenunciante, int idChat, String motivo) {}
}

