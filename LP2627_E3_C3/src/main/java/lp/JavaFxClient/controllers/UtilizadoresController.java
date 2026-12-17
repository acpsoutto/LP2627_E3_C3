package lp.JavaFxClient.controllers;
// test
import java.util.List;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Alert;
import javafx.concurrent.Task;

import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import lp.JavaFxClient.dto.TipoUtilizador;
import lp.JavaFxClient.dto.UtilizadorDTO;
import lp.JavaFxClient.service.ApiService;

public class UtilizadoresController{
	@FXML private Label estadoPedido;
    private ApiService api;
    
	@FXML private VBox conteudo;
    @FXML private TableView<UtilizadorDTO> tabela;
    @FXML private TableColumn<UtilizadorDTO, Integer> idColuna;
    @FXML private TableColumn<UtilizadorDTO, String> nomeColuna;
    @FXML private TableColumn<UtilizadorDTO, String> emailColuna;
    @FXML private TableColumn<UtilizadorDTO, TipoUtilizador> tipoColuna;
    @FXML private Button banirBotao;
    private int gestorId;
    
    @FXML
    private void initialize() {
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        idColuna.setCellValueFactory(celula -> new ReadOnlyObjectWrapper<>(celula.getValue().id()));
        nomeColuna.setCellValueFactory(celula -> new ReadOnlyObjectWrapper<>(celula.getValue().nome()));
        emailColuna.setCellValueFactory(celula -> new ReadOnlyObjectWrapper<>(celula.getValue().email()));
        tipoColuna.setCellValueFactory(celula -> new ReadOnlyObjectWrapper<>(celula.getValue().tipo()));
        tabela.setPlaceholder(new Label("Sem utilizadores para apresentar."));
        var selecao = tabela.getSelectionModel().selectedItemProperty();
        banirBotao.disableProperty().bind(Bindings.createBooleanBinding(() -> {
            UtilizadorDTO conta = selecao.get();
            return conta == null || conta.tipo() != TipoUtilizador.NORMAL;
        }, selecao));
    }

    void configurar(ApiService api, int gestorId) {
        this.api = api;
        this.gestorId = gestorId;
    }
    @FXML
    void onAtualizar() {
        if (conteudo.isDisable()) return;
        Task<List<UtilizadorDTO>> tarefa = new Task<>() {
            @Override
            protected List<UtilizadorDTO> call() throws Exception {
                return api.utilizadores();
            }
        };

        tarefa.setOnSucceeded(evento -> {
            conteudo.setDisable(false);
            informar("");
            List<UtilizadorDTO> lista = tarefa.getValue();
            tabela.getSelectionModel().clearSelection();
            tabela.getItems().setAll(lista);
        });
        tarefa.setOnFailed(evento -> {
            conteudo.setDisable(false);
            erro(tarefa.getException().getMessage());
        });

        conteudo.setDisable(true);
        informar("A comunicar com a API…");
        Thread worker = new Thread(tarefa, "utilizadores");
        worker.setDaemon(true);
        worker.start();
    }
    
    @FXML
    private void onBanir() {
        UtilizadorDTO conta = tabela.getSelectionModel().getSelectedItem();
        if (conta != null && confirmar("Banir " + conta.nome() + "?",
                "A conta perderá o acesso à aplicação e os anúncios deixarão de estar disponíveis.")) {
            if (conteudo.isDisable()) return;
            Task<UtilizadorDTO> tarefa = new Task<>() {
                @Override
                protected UtilizadorDTO call() throws Exception {
                    return api.banir(conta.id(), gestorId);
                }
            };

            tarefa.setOnSucceeded(evento -> {
                conteudo.setDisable(false);
                informar("");
                UtilizadorDTO banido = tarefa.getValue();
                tabela.getItems().set(tabela.getItems().indexOf(conta), banido);
                tabela.getSelectionModel().select(banido);
                informar("Utilizador banido.");
            });
            tarefa.setOnFailed(evento -> {
                conteudo.setDisable(false);
                erro(tarefa.getException().getMessage());
            });

            conteudo.setDisable(true);
            informar("A comunicar com a API…");
            Thread worker = new Thread(tarefa, "banir");
            worker.setDaemon(true);
            worker.start();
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

    private boolean confirmar(String titulo, String texto) {
        Alert dialogo = new Alert(Alert.AlertType.CONFIRMATION, texto, ButtonType.OK, ButtonType.CANCEL);
        dialogo.initOwner(estadoPedido.getScene().getWindow());
        dialogo.setTitle("Achados e Perdidos");
        dialogo.setHeaderText(titulo);
        ((Button) dialogo.getDialogPane().lookupButton(ButtonType.OK)).setText("Confirmar");
        ((Button) dialogo.getDialogPane().lookupButton(ButtonType.CANCEL)).setText("Cancelar");
        return dialogo.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

}
