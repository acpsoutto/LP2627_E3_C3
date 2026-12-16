package lp.JavaFxClient.controllers;

import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import lp.JavaFxClient.dto.UtilizadorDTO;
import lp.JavaFxClient.service.ApiService;

public class UtilizadoresController extends VistaController{
	@FXML private VBox conteudo;
    @FXML private TableView<UtilizadorDTO> tabela;
    @FXML private TableColumn<UtilizadorDTO, Integer> idColuna;
    @FXML private TableColumn<UtilizadorDTO, String> nomeColuna;
    @FXML private TableColumn<UtilizadorDTO, String> emailColuna;
    @FXML private TableColumn<UtilizadorDTO, UtilizadorDTO.Tipo> tipoColuna;
    @FXML private Button banirBotao;
    private int gestorId;
    
    @FXML
    private void initialize() {
        conteudo.disableProperty().bind(ocupadoProperty());
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        coluna(idColuna, UtilizadorDTO::id);
        coluna(nomeColuna, UtilizadorDTO::nome);
        coluna(emailColuna, UtilizadorDTO::email);
        coluna(tipoColuna, UtilizadorDTO::tipo);
        tabela.setPlaceholder(new Label("Sem utilizadores para apresentar."));
        var selecao = tabela.getSelectionModel().selectedItemProperty();
        banirBotao.disableProperty().bind(Bindings.createBooleanBinding(() -> {
            UtilizadorDTO conta = selecao.get();
            return conta == null || conta.tipo() != UtilizadorDTO.Tipo.NORMAL;
        }, selecao));
    }

    void configurar(ApiService api, int gestorId) {
        this.api = api;
        this.gestorId = gestorId;
    }
    @FXML
    void onAtualizar() {
        pedir(api::utilizadores, lista -> {
            tabela.getSelectionModel().clearSelection();
            tabela.getItems().setAll(lista);
        });
    }
    @FXML
    private void onBanir() {
        UtilizadorDTO conta = tabela.getSelectionModel().getSelectedItem();
        if (conta != null && confirmar("Banir " + conta.nome() + "?",
                "A conta perderá o acesso à aplicação e os anúncios deixarão de estar disponíveis.")) {
            pedir(() -> api.banir(conta.id(), gestorId), banido -> {
                tabela.getItems().set(tabela.getItems().indexOf(conta), banido);
                tabela.getSelectionModel().select(banido);
                informar("Utilizador banido.");
            });
        }
    }

}
