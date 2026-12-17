package lp.JavaFxClient.dto;

/**
 * DTO (Data Transfer Object) que transporta as credenciais de autenticação
 * do cliente JavaFX para o endpoint de início de sessão da API REST.
 *
 * @param email    endereço de correio eletrónico do utilizador
 * @param password palavra-passe em texto simples enviada para verificação na API
 */

public record LoginDTO(

    String email,
    String password

) {}
