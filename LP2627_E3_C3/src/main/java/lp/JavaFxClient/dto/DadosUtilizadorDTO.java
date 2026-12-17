package lp.JavaFxClient.dto;


/**
 * DTO (Data Transfer Object) que transporta os dados de registo ou atualização
 * de perfil de um utilizador entre o cliente JavaFX e a API REST.
 *
 * @param nome     nome completo ou de exibição do utilizador
 * @param email    endereço de correio eletrónico do utilizador
 * @param password palavra-passe em texto simples enviada para validação e encriptação na API
 */


public record DadosUtilizadorDTO(

    String nome,
    String email,
    String password

) {}
