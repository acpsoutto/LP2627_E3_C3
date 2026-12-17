package lp.JavaFxClient.controllers;

import java.util.regex.Pattern;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import lp.JavaFxClient.dto.DadosUtilizadorDTO;
import lp.JavaFxClient.dto.UtilizadorDTO;
import lp.JavaFxClient.service.ApiService;

/**
 * Controlador da vista de registo de conta e edição de perfil do utilizador
 * 
 * <p> valida os campos de nome, email e palavra-passe e comunica com a API de forma
 * assíncrona para criar uma nova conta ou atualizar uma existente. </p>
 */
public class ContaController {
    @FXML private Label estadoPedido;
    private ApiService api;

    private static final Pattern EMAIL = Pattern.compile("[^\\s@]+@[^\\s@]+\\.[^\\s@]+");

    @FXML private VBox formulario;
    @FXML private Label titulo;
    @FXML private Label dicaPassword;
    @FXML private TextField nome;
    @FXML private TextField email;
    @FXML private PasswordField password;

    private UtilizadorDTO conta;
    private UtilizadorDTO resultado;

    /**
     * Configura o serviço da API e preenche os campos do formulário quando em modo de edição.
     *
     * @param api serviço HTTP utilizado para comunicar com a API REST
     * @param conta dados da conta a editar, ou {@code null} para criar uma nova conta
     */
    public void configurar(ApiService api, UtilizadorDTO conta) {
        this.api = api;
        this.conta = conta;
        if (conta != null) {
            titulo.setText("Editar perfil");
            nome.setText(conta.nome());
            email.setText(conta.email());
            dicaPassword.setText("Deixe em branco para manter a palavra-passe atual.");
        }
    }
    
    /**
     * Devolve o utilizador obtido após guardar com sucesso a conta ou o perfil.
     *
     * @return dados do utilizador guardados, ou {@code null} se a operação não foi concluída
     */
   public UtilizadorDTO resultado() {
        return resultado;
    }
   
   /**
    * Valida e devolve um endereço de email não vazio, com no máximo 100 caracteres.
    *
    * @param entrada texto introduzido no campo de email
    * @return endereço de email limpo e válido
    * @throws IllegalArgumentException se o email estiver vazio, exceder o limite ou tiver formato inválido
    */
    public static String validarEmail(String entrada) {
        String valor = textoObrigatorio(entrada, "o email", 100);
        if (!EMAIL.matcher(valor).matches()) {
            throw new IllegalArgumentException("Introduza um endereço de email válido.");
        }
        return valor;
    }

    /**
     * Valida os dados do formulário e submete de forma assíncrona o registo ou a edição de perfil.
     */
    @FXML
    private void onGuardar() {
        try {
            String nomeValidado = textoObrigatorio(nome.getText(), "o nome", 100);
            String emailValidado = validarEmail(email.getText());
            String segredo = password.getText();
            if (conta != null && segredo.isEmpty()) {
                segredo = null;
            } else if (!segredo.matches("(?s).*[A-Z].*") || !segredo.matches("(?s).*[!-/:-@\\[-`{-~].*")) {
                throw new IllegalArgumentException("Use uma letra maiúscula e um carácter especial na palavra-passe.");
            }
            DadosUtilizadorDTO dados = new DadosUtilizadorDTO(nomeValidado, emailValidado, segredo);
            if (formulario.isDisable()) return;
            Task<UtilizadorDTO> tarefa = new Task<>() {
                @Override
                protected UtilizadorDTO call() throws Exception {
                    return conta == null ? api.registar(dados) : api.editarPerfil(conta.id(), dados);
                }
            };

            tarefa.setOnSucceeded(evento -> {
                formulario.setDisable(false);
                informar("");
                UtilizadorDTO guardado = tarefa.getValue();
                resultado = guardado;
                onCancelar();
            });
            tarefa.setOnFailed(evento -> {
                formulario.setDisable(false);
                erro(tarefa.getException().getMessage());
            });

            formulario.setDisable(true);
            informar("A comunicar com a API…");
            Thread worker = new Thread(tarefa, "registar");
            worker.setDaemon(true);
            worker.start();
        } catch (IllegalArgumentException e) {
            erro(e.getMessage());
        }
    }

    /**
     * Fecha a janela associada ao formulário de conta.
     */
    @FXML
    private void onCancelar() {
        ((Stage) estadoPedido.getScene().getWindow()).close();
    }
    
    /**
     * Indica se existe atualmente um pedido em curso no formulário.
     *
     * @return {@code true} se o formulário estiver desativado por um pedido ativo, {@code false} caso contrário
     */
    public boolean emPedido() {
        return formulario.isDisable();
    }

    /**
     * Atualiza a mensagem de estado removendo a classe visual de erro.
     *
     * @param texto mensagem a apresentar
     */
    private void informar(String texto) {
        estadoPedido.getStyleClass().remove("erro");
        estadoPedido.setText(texto);
    }

    /**
     * Atualiza a mensagem de estado aplicando a classe visual de erro.
     *
     * @param texto mensagem de erro a apresentar, ou {@code null} para usar uma mensagem padrão
     */
    private void erro(String texto) {
        informar(texto == null ? "O pedido falhou." : texto);
        estadoPedido.getStyleClass().add("erro");
    }

    /**
     * Garante que um campo de texto obrigatório não está vazio após remover espaços nas extremidades
     * e respeita o comprimento máximo permitido.
     *
     * @param entrada valor original do campo
     * @param campo designação do campo usada nas mensagens de validação
     * @param maximo número máximo de caracteres permitido
     * @return texto sem espaços nas extremidades e válido
     * @throws IllegalArgumentException se o texto estiver vazio ou ultrapassar o limite definido
     */
    private static String textoObrigatorio(String entrada, String campo, int maximo) {
        String texto = entrada.strip();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("Preencha " + campo + ".");
        }
        if (texto.length() > maximo) {
            throw new IllegalArgumentException("O campo " + campo + " aceita até " + maximo + " caracteres.");
        }
        return texto;
    }
}