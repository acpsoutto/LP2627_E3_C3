package lp.JavaFxClient.controllers;

import java.util.List;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.concurrent.Task;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import lp.JavaFxClient.dto.*;
import lp.JavaFxClient.service.ApiService;

/**
 * Controlador da vista de moderação e gestão de denúncias para o gestor.
 *
 * <p>Permite listar denúncias (todas ou apenas pendentes), inspecionar os respetivos
 * detalhes e aceitar ou descartar denúncias pendentes de forma assíncrona.</p>
 */
public class DenunciaController {

	
	    @FXML 
	    private Label estadoPedido;
	    
	    private ApiService api;

	    @FXML 
	    private VBox pagina;
	    @FXML 
	    private CheckBox apenasPendentes;
	    @FXML 
	    private TableView<DenunciaDTO> tabela;
	    @FXML 
	    private TableColumn<DenunciaDTO,Integer> idColuna;
	    @FXML 
	    private TableColumn<DenunciaDTO,String> autorColuna, visadoColuna, dataColuna;
	    @FXML 
	    private TableColumn<DenunciaDTO,Estado> estadoColuna;
	    @FXML 
	    private Label detalheTitulo, detalheChat;
	    @FXML 
	    private TextArea detalheTexto;
	    @FXML 
	    private Button descartarBotao, aceitarBotao;
	    
	    private int gestorId;

	    /**
	     * Configura o serviço da API e o identificador do gestor autenticado.
	     *
	     * @param api serviço HTTP utilizado para comunicar com a API REST
	     * @param gestorId identificador do gestor que analisa as denúncias
	     */
	    public void configurar(ApiService api, int gestorId) {
	        this.api = api;
	        this.gestorId = gestorId;
	    }

	    /**
	     * Configura as colunas da tabela, o texto de lista vazia e o ouvinte de seleção de linha.
	     */
	    @FXML 
	    private void initialize() {
	        idColuna.setCellValueFactory(celula -> new ReadOnlyObjectWrapper<>(celula.getValue().idDenuncia()));
	        autorColuna.setCellValueFactory(celula -> new ReadOnlyObjectWrapper<>(celula.getValue().nomeDenunciante()));
	        visadoColuna.setCellValueFactory(celula -> new ReadOnlyObjectWrapper<>(celula.getValue().nomeDenunciado()));
	        estadoColuna.setCellValueFactory(celula -> new ReadOnlyObjectWrapper<>(celula.getValue().estado()));
	        dataColuna.setCellValueFactory(celula -> new ReadOnlyObjectWrapper<>(dataHora(celula.getValue().dataHora())));
	        tabela.setPlaceholder(new Label("Sem denúncias."));
	        tabela.getSelectionModel().selectedItemProperty().addListener((o, antes, atual) -> mostrar(atual));
	        mostrar(null);
	    }

	    /**
	     * Atualiza os campos de detalhe e o estado dos botões de decisão consoante a denúncia
	     * selecionada.
	     *
	     * @param d denúncia selecionada na tabela, ou {@code null} quando não há seleção
	     */
	    private void mostrar(DenunciaDTO d) {
	        boolean bloqueada = d == null || d.estado() != Estado.PENDENTE;
	        aceitarBotao.setDisable(bloqueada);
	        descartarBotao.setDisable(bloqueada);
	        detalheTitulo.setText(d == null ? "Selecione uma denúncia" : "Denúncia #" + d.idDenuncia());
	        detalheChat.setText(d == null ? "" : "Conversa #" + d.idChat() + " · " + d.estado());
	        detalheTexto.setText(d == null ? "" : d.motivo());
	    }

	    /**
	     * Carrega de forma assíncrona a lista de denúncias de acordo com o filtro de pendentes.
	     */
	    @FXML 
	    public void onAtualizar() {
	        boolean pendentes = apenasPendentes.isSelected();
	        if (pagina.isDisable()) return;
	        Task<List<DenunciaDTO>> tarefa = new Task<>() {
	            @Override
	            protected List<DenunciaDTO> call() throws Exception {
	                return api.denuncias(gestorId, pendentes);
	            }
	        };

	        tarefa.setOnSucceeded(evento -> {
	            pagina.setDisable(false);
	            informar("");
	            List<DenunciaDTO> lista = tarefa.getValue();
	            tabela.getSelectionModel().clearSelection();
	            tabela.getItems().setAll(lista);
	        });
	        tarefa.setOnFailed(evento -> {
	            pagina.setDisable(false);
	            erro(tarefa.getException().getMessage());
	        });

	        pagina.setDisable(true);
	        informar("A comunicar com a API…");
	        Thread worker = new Thread(tarefa, "denuncias");
	        worker.setDaemon(true);
	        worker.start();
	    }

	    /**
	     * Inicia a aprovação da denúncia selecionada, marcando-a como {@link Estado#ACEITE}.
	     */
	    @FXML 
	    private void onAceitar() { 
	    	resolver(Estado.ACEITE); 
	    }
	    
	    /**
	     * Inicia a rejeição da denúncia selecionada, marcando-a como {@link Estado#DESCARTADO}.
	     */
	    @FXML 
	    private void onDescartar() { 
	    	resolver(Estado.DESCARTADO); 
	    }

	    /**
	     * Pede confirmação e submete de forma assíncrona a resolução da denúncia selecionada
	     * para o estado indicado.
	     *
	     * @param estado novo estado a atribuir à denúncia ({@code ACEITE} ou {@code DESCARTADO})
	     */
	    private void resolver(Estado estado) {
	        DenunciaDTO d = tabela.getSelectionModel().getSelectedItem();
	        if (d == null || d.estado() != Estado.PENDENTE) return;
	        String aviso = estado == Estado.ACEITE ? "A aprovação pode levar ao banimento da conta." :
	                "A denúncia será descartada.";
	        if (confirmar("Denúncia #" + d.idDenuncia() + " · " + estado, aviso)) {
	            if (pagina.isDisable()) return;
	            Task<DenunciaDTO> tarefa = new Task<>() {
	                @Override
	                protected DenunciaDTO call() throws Exception {
	                    return api.resolverDenuncia(d.idDenuncia(), gestorId, estado);
	                }
	            };

	            tarefa.setOnSucceeded(evento -> {
	                pagina.setDisable(false);
	                informar("");
	                onAtualizar();
	            });
	            tarefa.setOnFailed(evento -> {
	                pagina.setDisable(false);
	                erro(tarefa.getException().getMessage());
	            });

	            pagina.setDisable(true);
	            informar("A comunicar com a API…");
	            Thread worker = new Thread(tarefa, "resolverDenuncia");
	            worker.setDaemon(true);
	            worker.start();
	        }
	    }

	    /**
	     * Apresenta uma mensagem informativa na barra de estado removendo o estilo de erro.
	     *
	     * @param texto mensagem a apresentar
	     */
	    private void informar(String texto) {
	        estadoPedido.getStyleClass().remove("erro");
	        estadoPedido.setText(texto);
	    }

	    /**
	     * Apresenta uma mensagem de erro na barra de estado aplicando o estilo {@code erro}.
	     *
	     * @param texto mensagem de erro a apresentar, ou {@code null} para usar uma mensagem genérica
	     */
	    private void erro(String texto) {
	        informar(texto == null ? "O pedido falhou." : texto);
	        estadoPedido.getStyleClass().add("erro");
	    }

	    /**
	     * Exibe uma caixa de diálogo modal de confirmação associada à janela atual.
	     *
	     * @param titulo cabeçalho do diálogo de confirmação
	     * @param texto mensagem descritiva apresentada ao utilizador
	     * @return {@code true} se o utilizador confirmar, {@code false} caso contrário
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
	    
	    /**
	     * Formata uma data e hora no padrão {@code dd/MM/uuuu HH:mm}, devolvendo {@code "—"} se for {@code null}.
	     *
	     * @param valor instante a formatar
	     * @return data e hora formatadas ou {@code "—"}
	     */
	    private static String dataHora(LocalDateTime valor) {
	        return valor == null ? "—" : DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").format(valor);
	    }
	}
