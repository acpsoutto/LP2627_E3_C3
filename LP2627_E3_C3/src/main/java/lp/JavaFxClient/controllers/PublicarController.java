package lp.JavaFxClient.controllers;

import java.time.LocalDate;
import javafx.concurrent.Task;

import javafx.fxml.FXML;
import javafx.stage.Stage;
import javafx.scene.layout.VBox;
import lp.JavaFxClient.service.ApiService;
import javafx.scene.control.*;
import lp.JavaFxClient.dto.*;

public class PublicarController {
    @FXML private Label estadoPedido;
    private ApiService api;


    private boolean publicado;
    private int utilizadorId;
    @FXML private VBox painel;

    void configurar(ApiService api, int utilizadorId) {
        this.api = api;
        this.utilizadorId = utilizadorId;
    }

    @FXML private void fechar() {
        ((Stage) estadoPedido.getScene().getWindow()).close();
    }

    public boolean isPublicado() { return publicado; }

    @FXML private DatePicker data;
    @FXML private TextField local;
    @FXML private TextArea descricao;

    @FXML private ComboBox<TipoAnuncio> tipo;
    @FXML private ComboBox<Categoria> categoria;
    @FXML private TextField titulo, cor;

    @FXML private void initialize() {
        tipo.getItems().setAll(TipoAnuncio.values());
        categoria.getItems().setAll(Categoria.values());
        data.setEditable(false);
        tipo.valueProperty().addListener((o, antes, valor) -> {
            local.setDisable(valor == TipoAnuncio.PERDIDO);
            data.setDisable(valor == TipoAnuncio.ENCONTRADO);
        });
        tipo.setValue(TipoAnuncio.PERDIDO);
    }

    @FXML private void guardar() {
        boolean perdido = tipo.getValue().equals(TipoAnuncio.PERDIDO);
        String t = titulo.getText().strip();
        String d = descricao.getText().strip();
        String l = local.getText().strip();
        String corObjeto = cor.getText().strip();
        if (categoria.getValue() == null || t.isBlank() || t.length() > 100 ||
                corObjeto.isBlank() || corObjeto.length() > 30 || d.isBlank() || d.length() > 500) {
            erro("Indica categoria, título (até 100), cor (até 30) e descrição (até 500).");
            return;
        }
        if (perdido && (data.getValue() == null || data.getValue().isAfter(java.time.LocalDate.now()))) {
            erro("Seleciona a data da perda, até hoje.");
            return;
        }
        if (!perdido && (l.isBlank() || l.length() > 100)) {
            erro("Indica a localização, até 100 caracteres.");
            return;
        }
        var pedido = new NovoAnuncioDTO(utilizadorId, tipo.getValue(), t, categoria.getValue(),
                corObjeto, d, perdido ? null : l, perdido ? data.getValue() : null);
        if (painel.isDisable()) return;
        Task<AnuncioDTO> tarefa = new Task<>() {
            @Override
            protected AnuncioDTO call() throws Exception {
                return api.publicar(pedido);
            }
        };

        tarefa.setOnSucceeded(evento -> {
            painel.setDisable(false);
            informar("");
            publicado = true;
            fechar();
        });
        tarefa.setOnFailed(evento -> {
            painel.setDisable(false);
            erro(tarefa.getException().getMessage());
        });

        painel.setDisable(true);
        informar("A comunicar com a API…");
        Thread worker = new Thread(tarefa, "publicar");
        worker.setDaemon(true);
        worker.start();
    }
    boolean emPedido() {
        return painel.isDisable();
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