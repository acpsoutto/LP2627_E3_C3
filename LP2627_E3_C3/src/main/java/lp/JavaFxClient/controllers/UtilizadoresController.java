package lp.JavaFxClient.controllers;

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

/**
 * Controlador JavaFX responsável pela gestão e listagem de utilizadores na interface de administração.
 * Permite atualizar a tabela de utilizadores a partir da API e banir contas normais selecionadas.
 */
public class UtilizadoresController{
	@FXML private Label estadoPedido;
    private ApiService api;
    
	@FXML 
	private VBox conteudo;
    @FXML 
    private TableView<UtilizadorDTO> tabela;
    @FXML 
    private TableColumn<UtilizadorDTO, Integer> idColuna;
    @FXML 
    private TableColumn<UtilizadorDTO, String> nomeColuna;
    @FXML 
    private TableColumn<UtilizadorDTO, String> emailColuna;
    @FXML 
    private TableColumn<UtilizadorDTO, TipoUtilizador> tipoColuna;
    @FXML 
    private Button banirBotao;
    private int gestorId;
    
    /**
     * Inicializa as colunas da tabela, a mensagem de tabela vazia e o estado reativo
     * do botão de banir (ativo apenas quando está selecionado um utilizador do tipo {@link TipoUtilizador#NORMAL}).
     */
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
    /**
     * Configura as dependências do controlador antes da utilização das operações de rede.
     * @param api instância do {@link ApiService} utilizada para comunicar com o servidor
     * @param gestorId identificador do gestor autenticado
     */
    public void configurar(ApiService api, int gestorId) {
        this.api = api;
        this.gestorId = gestorId;
    }
    
    /**
     * Inicia uma tarefa em segundo plano para obter a lista atualizada de utilizadores
     * e preencher a tabela. Ignora o pedido se já existir uma operação em curso.
     */
    @FXML
    public void onAtualizar() {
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
    
    /**
     * Solicita confirmação ao gestor e, em caso afirmativo, executa em segundo plano o banimento
     * do utilizador selecionado na tabela, atualizando a linha correspondente quando concluído.
     */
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
    
    /**
     * Atualiza a etiqueta de estado removendo o estilo de erro.
     * @param texto mensagem a apresentar (ou cadeia vazia para limpar)
     */
    private void informar(String texto) {
        estadoPedido.getStyleClass().remove("erro");
        estadoPedido.setText(texto);
    }

    /**
     * Apresenta uma mensagem de erro na etiqueta de estado aplicando a classe CSS {@code erro}.
     * @param texto mensagem de erro, ou {@code null} para usar uma mensagem genérica
     */
    private void erro(String texto) {
        informar(texto == null ? "O pedido falhou." : texto);
        estadoPedido.getStyleClass().add("erro");
    }

    /**
     * Abre uma janela de confirmação modal associada à janela atual.
     * @param titulo título do diálogo de confirmação
     * @param texto  mensagem da ação a confirmar
     * @return {@code true} se o utilizador carregar em "Confirmar", {@code false} caso contrário
     */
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
