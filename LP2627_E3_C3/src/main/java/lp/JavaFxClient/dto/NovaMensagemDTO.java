package lp.JavaFxClient.dto;

/**
 * DTO (Data Transfer Object) que transporta os dados necessários para enviar
 * uma nova mensagem num chat a partir do cliente JavaFX para a API REST.
 *
 * @param emissorId identificador do utilizador que envia a mensagem
 * @param texto     conteúdo textual da mensagem a enviar
 */

public record NovaMensagemDTO(

    int emissorId,
    String texto

) {}
