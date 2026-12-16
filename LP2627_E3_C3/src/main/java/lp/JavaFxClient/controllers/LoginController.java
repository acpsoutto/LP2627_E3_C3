package lp.JavaFxClient.controllers;

import lp.JavaFxClient.Vistas;
import lp.JavaFxClient.dto.UtilizadorDTO;
import lp.JavaFxClient.service.ApiService;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

public class LoginController extends VistaController {
    @FXML private VBox formulario;
    @FXML private TextField email;
    @FXML private PasswordField password;
    private Consumer<UtilizadorDTO> abrirSessao;

    @FXML
    private void initialize() {
        formulario.disableProperty().bind(ocupadoProperty());
    }

    public void configurar(ApiService api, Consumer<UtilizadorDTO> abrirSessao) {
        this.api = api;
        this.abrirSessao = abrirSessao;
    }

    @FXML
    private void onEntrar() {
        validar(() -> {
            String endereco = ContaController.validarEmail(email.getText());
            String pass = password.getText();
            if (pass.isBlank()) {
                throw new IllegalArgumentException("Introduza a palavra-passe.");
            }
            UtilizadorDTO.Login credenciais = new UtilizadorDTO.Login(endereco, pass);
            pedir(() -> api.entrar(credenciais), abrirSessao);
        });
    }

    @FXML
    private void onRegistar() {
        Vistas.Janela<ContaController> registo = Vistas.modal(janela(), "Criar conta", "conta.fxml", 500, 485);
        registo.controller().configurar(api, null);
        registo.controller().mostrarModal(registo.palco());
        UtilizadorDTO criado = registo.controller().resultado();
        if (criado != null) {
            email.setText(criado.email());
            password.clear();
            informar("Conta criada. Introduza a palavra-passe para entrar.");
            password.requestFocus();
        }
    }
}
