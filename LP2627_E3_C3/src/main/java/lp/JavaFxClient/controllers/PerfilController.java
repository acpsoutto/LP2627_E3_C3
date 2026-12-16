package lp.JavaFxClient.controllers;

import javafx.concurrent.Task;

import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Modality;
import java.io.IOException;
import lp.JavaFxClient.dto.UtilizadorDTO;
import lp.JavaFxClient.service.ApiService;

public class PerfilController {
    @FXML private Label estadoPedido;
    private ApiService api;
    
	@FXML private VBox conteudo;
    @FXML private Label nome;
    @FXML private Label email;
    @FXML private Label tipo;
    
    private UtilizadorDTO conta;
    private Consumer<UtilizadorDTO> atualizarIdentidade;

    void configurar(ApiService api, UtilizadorDTO conta, Consumer<UtilizadorDTO> atualizarIdentidade) {
        this.api = api;
        this.atualizarIdentidade = atualizarIdentidade;
        mostrar(conta);
    }

    @FXML
    void onAtualizar() {
        int id = conta.id();
        if (conteudo.isDisable()) return;
        Task<UtilizadorDTO> tarefa = new Task<>() {
            @Override
            protected UtilizadorDTO call() throws Exception {
                return api.utilizador(id);
            }
        };

        tarefa.setOnSucceeded(evento -> {
            conteudo.setDisable(false);
            informar("");
            mostrar(tarefa.getValue());
        });
        tarefa.setOnFailed(evento -> {
            conteudo.setDisable(false);
            erro(tarefa.getException().getMessage());
        });

        conteudo.setDisable(true);
        informar("A comunicar com a API…");
        Thread worker = new Thread(tarefa, "utilizador");
        worker.setDaemon(true);
        worker.start();
    }
    @FXML
    private void onEditar() {
        UtilizadorDTO guardado;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/conta.fxml"));
            Stage palco = new Stage();
            palco.initOwner(estadoPedido.getScene().getWindow());
            palco.initModality(Modality.WINDOW_MODAL);
            palco.setTitle("Editar perfil");
            palco.setScene(new Scene(loader.load(), 500, 485));
            ContaController controller = loader.getController();
            controller.configurar(api, conta);
            palco.setOnCloseRequest(evento -> {
                if (controller.emPedido()) evento.consume();
            });
            palco.showAndWait();
            guardado = controller.resultado();
        } catch (IOException e) {
            erro("Não foi possível abrir o formulário da conta.");
            return;
        }
        if (guardado != null) {
            mostrar(guardado);
            informar("Perfil atualizado.");
        }
    }

    private void mostrar(UtilizadorDTO utilizador) {
        conta = utilizador;
        nome.setText(utilizador.nome());
        email.setText(utilizador.email());
        tipo.setText(utilizador.tipo().toString());
        atualizarIdentidade.accept(utilizador);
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
