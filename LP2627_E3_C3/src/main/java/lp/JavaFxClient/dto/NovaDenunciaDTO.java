package lp.JavaFxClient.dto;


/**
 * DTO (Data Transfer Object) que transporta os dados necessários para submeter
 * uma nova denúncia a partir do cliente JavaFX para a API REST.
 *
 * @param idDenunciante identificador do utilizador que submete a denúncia
 * @param idChat        identificador do chat onde ocorreu a situação a denunciar
 * @param motivo        descrição ou motivo da denúncia
 */


public record NovaDenunciaDTO (
	
	int idDenunciante,
	int idChat,
	String motivo
){}
