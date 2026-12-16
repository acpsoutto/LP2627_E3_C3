package lp.JavaFxClient.controllers;

import lp.JavaFxClient.dto.UtilizadorDTO;
import lp.JavaFxClient.service.ApiService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.regex.Pattern;

public class ContaController extends VistaController {
    private static final Pattern EMAIL = Pattern.compile("[^\\s@]+@[^\\s@]+\\.[^\\s@]+");

    @FXML private VBox formulario;
    @FXML private Label titulo;
    @FXML private Label dicaPassword;
    @FXML private TextField nome;
    @FXML private TextField email;
    @FXML private PasswordField password;

    private UtilizadorDTO conta;
    private UtilizadorDTO resultado;

    @FXML
    private void initialize() {
        formulario.disableProperty().bind(ocupadoProperty());
    }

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
        validar(() -> {
            String nomeValidado = textoObrigatorio(nome.getText(), "o nome", 100);
            String emailValidado = validarEmail(email.getText());
            String segredo = password.getText();
            if (conta != null && segredo.isEmpty()) {
                segredo = null;
            } else if (!segredo.matches("(?s).*[A-Z].*") || !segredo.matches("(?s).*[!-/:-@\\[-`{-~].*")) {
                throw new IllegalArgumentException("Use uma letra maiúscula e um carácter especial na palavra-passe.");
            }
            UtilizadorDTO.Dados dados = new UtilizadorDTO.Dados(nomeValidado, emailValidado, segredo);
            pedir(() -> conta == null ? api.registar(dados) : api.editarPerfil(conta.id(), dados), guardado -> {
                resultado = guardado;
                onCancelar();
            });
        });
    }

    @FXML
    private void onCancelar() {
        ((Stage) janela()).close();
    }
}
