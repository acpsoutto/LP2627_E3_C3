package lp.JavaFxClient.controllers;

import java.io.IOException;
import java.util.function.Consumer;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lp.JavaFxClient.dto.LoginDTO;
import lp.JavaFxClient.dto.UtilizadorDTO;
import lp.JavaFxClient.service.ApiService;
import lp.JavaFxClient.controller.ContaController;

public class LoginController extends VistaController {
	@FXML private Label estadoPedido;
    private ApiService api;
    
    @FXML private VBox formulario;
    @FXML private TextField email;
    @FXML private PasswordField password;
    private Consumer<UtilizadorDTO> abrirSessao;

    public void configurar(ApiService api, Consumer<UtilizadorDTO> abrirSessao) {
        this.api = api;
        this.abrirSessao = abrirSessao;
    }

    @FXML
    private void onEntrar() {
        try {
            String endereco = ContaController.validarEmail(email.getText());
            String pass = password.getText();
            if (pass.isBlank()) {
                throw new IllegalArgumentException("Introduza a palavra-passe.");
            }
            LoginDTO credenciais = new LoginDTO(endereco, pass);
            if (formulario.isDisable()) return;
            Task<UtilizadorDTO> tarefa = new Task<>() {
                @Override
                protected UtilizadorDTO call() throws Exception {
                    return api.entrar(credenciais);
                }
            };

            tarefa.setOnSucceeded(evento -> {
                formulario.setDisable(false);
                informar("");
                abrirSessao.accept(tarefa.getValue());
            });
            tarefa.setOnFailed(evento -> {
                formulario.setDisable(false);
                erro(tarefa.getException().getMessage());
            });

            formulario.setDisable(true);
            informar("A comunicar com a API…");
            Thread worker = new Thread(tarefa, "entrar");
            worker.setDaemon(true);
            worker.start();
        } catch (IllegalArgumentException e) {
            erro(e.getMessage());
        }
    }

    @FXML
    private void onRegistar() {
        UtilizadorDTO criado;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/conta.fxml"));
            Stage palco = new Stage();
            palco.initOwner(estadoPedido.getScene().getWindow());
            palco.initModality(Modality.WINDOW_MODAL);
            palco.setTitle("Criar conta");
            palco.setScene(new Scene(loader.load(), 500, 485));
            ContaController controller = loader.getController();
            controller.configurar(api, null);
            palco.setOnCloseRequest(evento -> {
                if (controller.emPedido()) evento.consume();
            });
            palco.showAndWait();
            criado = controller.resultado();
        } catch (IOException e) {
            erro("Não foi possível abrir o formulário da conta.");
            return;
        }
        if (criado != null) {
            email.setText(criado.email());
            password.clear();
            informar("Conta criada. Introduza a palavra-passe para entrar.");
            password.requestFocus();
        }
    }

    private void informar(String texto) {
        estadoPedido.getStyleClass().remove("erro");
        estadoPedido.setText(texto);
    }

    private void erro(String texto) {
        informar(texto == null ? "O pedido falhou." : texto);
        estadoPedido.getStyleClass().add("erro");
    }
}
