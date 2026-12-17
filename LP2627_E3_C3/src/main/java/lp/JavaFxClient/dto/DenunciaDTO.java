package lp.JavaFxClient.dto;

import java.time.LocalDateTime;


/**
 * DTO (Data Transfer Object) que representa uma denúncia submetida no sistema
 * e apresentada no cliente JavaFX.
 *
 * @param idDenuncia       identificador único da denúncia
 * @param idDenunciante    identificador do utilizador que submeteu a denúncia
 * @param nomeDenunciante  nome do utilizador denunciante
 * @param idDenunciado     identificador do utilizador alvo da denúncia
 * @param nomeDenunciado   nome do utilizador denunciado
 * @param idChat           identificador do chat associado ao contexto da denúncia
 * @param motivo           justificação ou motivo indicado para a denúncia
 * @param estado           estado atual da denúncia (ex.: pendente, aceite ou rejeitada)
 * @param dataHora         data e hora em que a denúncia foi registada
 */


public record DenunciaDTO(int idDenuncia, 
						int idDenunciante, 
						String nomeDenunciante,
                        int idDenunciado, 
                        String nomeDenunciado, 
                        int idChat,                  
                        String motivo, 
                        Estado estado, 
                        LocalDateTime dataHora
) {}

