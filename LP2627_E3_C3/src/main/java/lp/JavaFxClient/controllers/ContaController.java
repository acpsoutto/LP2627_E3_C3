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

   public UtilizadorDTO resultado() {
        return resultado;
    }

    public static String validarEmail(String entrada) {
        String valor = textoObrigatorio(entrada, "o email", 100);
        if (!EMAIL.matcher(valor).matches()) {
            throw new IllegalArgumentException("Introduza um endereço de email válido.");
        }
        return valor;
    }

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

    @FXML
    private void onCancelar() {
        ((Stage) estadoPedido.getScene().getWindow()).close();
    }
    public boolean emPedido() {
        return formulario.isDisable();
    }

    private void informar(String texto) {
        estadoPedido.getStyleClass().remove("erro");
        estadoPedido.setText(texto);
    }

    private void erro(String texto) {
        informar(texto == null ? "O pedido falhou." : texto);
        estadoPedido.getStyleClass().add("erro");
    }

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