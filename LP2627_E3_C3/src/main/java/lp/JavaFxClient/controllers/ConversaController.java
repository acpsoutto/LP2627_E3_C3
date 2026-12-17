package lp.JavaFxClient.controllers;

import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import javafx.scene.control.Alert;
import javafx.concurrent.Task;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import lp.JavaFxClient.dto.*;
import lp.JavaFxClient.service.ApiService;

import java.util.List;
import java.util.Objects;

/**
 * Controlador da vista de conversas (chats) entre utilizadores e de consulta de conversas
 * sinalizadas em modo de leitura.
 *
 * <p>Permite listar conversas, carregar o histórico de mensagens, enviar mensagens,
 * marcar anúncios pendentes como resolvidos e submeter denúncias associadas a um chat.</p>
 */
public class ConversaController {
	 @FXML 
	 private Label estadoPedido;
	 private ApiService api;

	private static final String COMANDO_RESOLUCAO = "Este anuncio ficou resolvido";
	 
	@FXML
	private SplitPane painelPrincipal;
    @FXML 
    private ListView<ChatDTO> listaChat;
    @FXML 
    private ListView<MensagemDTO> listaMensagem;

    @FXML 
    private TextField mensagemEspaco;

    @FXML 
    private Label tituloConversa;
    @FXML 
    private Label tituloLista;
    @FXML 
    private Label contexto;
    @FXML 
    private HBox compositor;
    @FXML 
    private Button btnEnviar;
    @FXML 
    private Button btnDenuncia;
    @FXML 
    private Button btnResolver;

    private final SimpleBooleanProperty podeEscrever = new SimpleBooleanProperty();
    private final SimpleBooleanProperty podeResolver = new SimpleBooleanProperty();
    private int utilizadorId;
    private boolean leitura;
    private boolean aAtualizarLista;
    private Integer chatPorAbrir;
    private ChatDTO chatSelecionado;
    private String motivoRascunho = "";

    private record Historico(AnuncioDTO anuncio, List<MensagemDTO> mensagens) {}

    /**
     * Configura o serviço da API, o utilizador atual e o modo de operação da vista.
     *
     * @param api serviço HTTP utilizado para comunicar com a API REST
     * @param utilizadorId identificador do utilizador autenticado
     * @param leitura {@code true} para abrir em modo de leitura de conversas sinalizadas,
     *                {@code false} para o modo interativo de chat do utilizador
     */
    public void configurar(ApiService api, int utilizadorId, boolean leitura) {
        this.api = api;
        this.utilizadorId = utilizadorId;
        this.leitura = leitura;
        
        tituloLista.setText(leitura ? "Conversas sinalizadas" : "Os meus chats");
        compositor.setVisible(!leitura);
        btnDenuncia.setVisible(!leitura);
        btnResolver.setVisible(!leitura);
    }

    /**
     * Inicializa os bindings de estado, placeholders, ouvintes de seleção e células das listas.
     */
    @FXML
    private void initialize() {
        compositor.disableProperty().bind(podeEscrever.not());
        btnDenuncia.disableProperty().bind(podeEscrever.not());
        btnResolver.disableProperty().bind(podeResolver.not());
        compositor.managedProperty().bind(compositor.visibleProperty());
        btnDenuncia.managedProperty().bind(btnDenuncia.visibleProperty());
        btnResolver.managedProperty().bind(btnResolver.visibleProperty());
        
        listaChat.setPlaceholder(new Label("Sem conversas disponíveis."));
        listaMensagem.setPlaceholder(new Label("Selecione uma conversa para ver as mensagens."));
        listaChat.getSelectionModel().selectedItemProperty().addListener((obs, anterior, selecionado) -> {
            if (!aAtualizarLista) {
                selecionarChat(selecionado);
            }
        });
        configurarListaChats();
        configurarListaMensagens();
    }

    /**
     * Configura a apresentação visual de cada item na lista de conversas.
     */
    private void configurarListaChats() {
        listaChat.setCellFactory(lista -> new ListCell<>() {
            @Override
            protected void updateItem(ChatDTO chat, boolean vazio) {
                super.updateItem(chat, vazio);

                super.updateItem(chat, vazio);
                setText(vazio || chat == null ? null : "Conversa #" + chat.id() + " · Anúncio #" + chat.anuncioId());
                }
            });
        }

    /**
     * Configura a apresentação visual de cada mensagem na lista da conversa selecionada.
     */
    private void configurarListaMensagens() {
        listaMensagem.setCellFactory(lista -> new ListCell<>() {

            private final Label autor = new Label();
            private final Label texto = new Label();
            private final VBox cartao = new VBox(4, autor, texto);

            {
                autor.getStyleClass().add("legenda");
                texto.setWrapText(true);
                texto.maxWidthProperty()
                     .bind(lista.widthProperty().subtract(48));

                cartao.getStyleClass().add("mensagem");
            }

            @Override
            protected void updateItem(MensagemDTO item, boolean vazia) {
                super.updateItem(item, vazia);

                if (vazia || item == null) {
                    setGraphic(null);
                    return;
                }

                boolean propria = Objects.equals(item.emissorId(), utilizadorId);

                String remetente = propria
                        ? "Eu"
                        : "Participante #" + item.emissorId();

                autor.setText(remetente + " · " + dataHora(item.hora()));
                texto.setText(item.texto());

                setGraphic(cartao);
            }
        });
    }
    
    /**
     * Define o identificador de uma conversa que deve ser selecionada automaticamente
     * na próxima atualização da lista.
     *
     * @param chatId identificador da conversa a abrir após atualizar
     */
    public void selecionarAoAtualizar(int chatId) {
        chatPorAbrir = chatId;
    }
    
    /**
     * Carrega de forma assíncrona a lista de conversas do utilizador ou as conversas
     * sinalizadas e reposiciona a seleção na conversa pretendida.
     */
    @FXML 
    public void onAtualizar() {
    	Integer pedido = chatPorAbrir;
    	Integer anterior = chatSelecionado == null ? null : chatSelecionado.id();
    	Integer id = pedido == null ? anterior : pedido;

        if (painelPrincipal.isDisable()) return;
        Task<List<ChatDTO>> tarefa = new Task<>() {
            @Override
            protected List<ChatDTO> call() throws Exception {
                return leitura ? api.chatsParaAnalise(utilizadorId) : api.meusChats(utilizadorId);
            }
        };
        tarefa.setOnSucceeded(evento -> {
        painelPrincipal.setDisable(false);
        informar("");
        List<ChatDTO> chats = tarefa.getValue();
        ChatDTO escolhido = id == null
                		? chats.stream().findFirst().orElse(null)
                		: chats.stream().filter(chat -> Objects.equals(chat.id(), id)).findFirst().orElse(null);
        aAtualizarLista = true;
        listaChat.getItems().setAll(chats);
        if (escolhido == null) {
        	listaChat.getSelectionModel().clearSelection();
        } else {
        	listaChat.getSelectionModel().select(escolhido);
        }
        aAtualizarLista = false;
        chatPorAbrir = null;
        selecionarChat(escolhido);
        if (pedido != null && escolhido == null) {
        	informar("A conversa criada já não está na lista de conversas ativas.");
        }
        });
        tarefa.setOnFailed(evento -> {
            painelPrincipal.setDisable(false);
            erro(tarefa.getException().getMessage());
        });

        painelPrincipal.setDisable(true);
        informar("A comunicar com a API…");
        Thread worker = new Thread(tarefa, "chatsParaAnalise");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * Atualiza o estado da interface para a conversa selecionada e inicia o carregamento
     * do respetivo histórico de mensagens.
     *
     * @param chat conversa selecionada, ou {@code null} quando nenhuma conversa está ativa
     */
    private void selecionarChat(ChatDTO chat) {
        boolean mesmaConversa = chatSelecionado != null && chat != null
                && Objects.equals(chatSelecionado.id(), chat.id());
        chatSelecionado = chat;
        if (!mesmaConversa) {
            listaMensagem.getItems().clear();
            mensagemEspaco.clear();
            motivoRascunho = "";
            podeEscrever.set(false);
            podeResolver.set(false);
        }
        if (chat == null) {
            tituloConversa.setText("Selecione uma conversa");
            contexto.setText("");
            listaMensagem.setPlaceholder(new Label("Selecione uma conversa para ver as mensagens."));
            return;
        }

        if (!mesmaConversa) {
            tituloConversa.setText("Conversa #" + chat.id());
            contexto.setText("Anúncio #" + chat.anuncioId());
            listaMensagem.setPlaceholder(new Label("Histórico indisponível. Atualize a conversa para tentar novamente."));
        }
        carregarMensagens(chat);
    }
    
    /**
     * Carrega de forma assíncrona as mensagens de uma conversa (e os dados do anúncio associado
     * quando não está em modo de leitura).
     *
     * @param chat conversa cujas mensagens serão carregadas
     */
    private void carregarMensagens(ChatDTO chat) {
    	if (painelPrincipal.isDisable()) return;
        Task<Historico> tarefa = new Task<>() {
            @Override
            protected Historico call() throws Exception {
                return new Historico(leitura ? null : api.anuncio(chat.anuncioId()), api.mensagens(chat.id(), utilizadorId));
            }
        };

        tarefa.setOnSucceeded(evento -> {
            painelPrincipal.setDisable(false);
            informar("");
            Historico resultado = tarefa.getValue();
            if (resultado.anuncio() != null) {
                AnuncioDTO anuncio = resultado.anuncio();
                tituloConversa.setText(anuncio.titulo());
                contexto.setText("Anúncio #" + chat.anuncioId() + " · " + anuncio.estado());
                boolean pendente = anuncio.estado() == Estado.PENDENTE;
                podeEscrever.set(pendente);
                podeResolver.set(pendente && anuncio.publicadorId() == utilizadorId);
            }
            listaMensagem.setPlaceholder(new Label("Ainda não há mensagens."));
            listaMensagem.getItems().setAll(resultado.mensagens());
            irParaUltimaMensagem();
        });
        tarefa.setOnFailed(evento -> {
            painelPrincipal.setDisable(false);
            erro(tarefa.getException().getMessage());
        });

        painelPrincipal.setDisable(true);
        informar("A comunicar com a API…");
        Thread worker = new Thread(tarefa, "anuncio");
        worker.setDaemon(true);
        worker.start();
    }
    
    /**
     * Valida o texto introduzido no compositor e envia a mensagem na conversa ativa.
     */
    @FXML
    private void onEnviar() {
            if (podeEscrever.get()) {
            	try {
                    enviar(textoObrigatorio(mensagemEspaco.getText(), "a mensagem", 500));
                } catch (IllegalArgumentException e) {
                    erro(e.getMessage());
                }
            }
    }

    /**
     * Solicita confirmação ao utilizador e envia o comando de resolução do anúncio associado.
     */
    @FXML
    private void onResolver() {
        if (podeResolver.get() && confirmar("Marcar como resolvido?",
                "O anúncio e as suas conversas deixarão de aparecer nas listas de itens ativos.")) {
            enviar(COMANDO_RESOLUCAO);
        }
    }
    
    /**
     * Envia de forma assíncrona uma mensagem na conversa ativa, tratando também o comando
     * de resolução do anúncio quando aplicável.
     *
     * @param texto conteúdo da mensagem a enviar
     */
    private void enviar(String texto) {
        ChatDTO chat = chatSelecionado;
        boolean resolve = podeResolver.get() && COMANDO_RESOLUCAO.equalsIgnoreCase(texto);
        NovaMensagemDTO nova = new NovaMensagemDTO(utilizadorId, texto);
        if (painelPrincipal.isDisable()) return;
        Task<MensagemDTO> tarefa = new Task<>() {
            @Override
            protected MensagemDTO call() throws Exception {
                return api.enviar(chat.id(), nova);
            }
        };

        tarefa.setOnSucceeded(evento -> {
            painelPrincipal.setDisable(false);
            informar("");
            MensagemDTO enviada = tarefa.getValue();
            listaMensagem.getItems().add(enviada);
            mensagemEspaco.clear();
            irParaUltimaMensagem();
            if (resolve) {
                podeEscrever.set(false);
                podeResolver.set(false);
                contexto.setText("Anúncio #" + chat.anuncioId() + " · Resolvido");
                informar("Anúncio marcado como resolvido.");
            }
        });
        tarefa.setOnFailed(evento -> {
            painelPrincipal.setDisable(false);
            erro(tarefa.getException().getMessage());
        });

        painelPrincipal.setDisable(true);
        informar("A comunicar com a API…");
        Thread worker = new Thread(tarefa, "enviar");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * Abre um diálogo para introduzir o motivo e submete de forma assíncrona uma denúncia
     * sobre a conversa ativa.
     */
    @FXML
    private void onAbrirDenuncia() {
        if (!podeEscrever.get()) {
            return;
        }
        int chatId = chatSelecionado.id();
        TextInputDialog dialogo = new TextInputDialog(motivoRascunho);
        dialogo.initOwner(estadoPedido.getScene().getWindow());
        dialogo.setTitle("Denunciar participante");
        dialogo.setHeaderText("Denunciar participante da conversa");
        dialogo.setContentText("Motivo da denúncia:");
        ((Button) dialogo.getDialogPane().lookupButton(ButtonType.OK)).setText("Denunciar");
        ((Button) dialogo.getDialogPane().lookupButton(ButtonType.CANCEL)).setText("Cancelar");
        dialogo.showAndWait().ifPresent(motivo -> {motivoRascunho = motivo;
        try {
            String justificacao = textoObrigatorio(motivo,"o motivo",255);
            NovaDenunciaDTO dados = new NovaDenunciaDTO(utilizadorId, chatId, justificacao);

            if (painelPrincipal.isDisable()) return;
            Task<DenunciaDTO> tarefa = new Task<>() {
                @Override
                protected DenunciaDTO call() throws Exception {
                    return api.denunciar(dados);
                }
            };

            tarefa.setOnSucceeded(evento -> {
                painelPrincipal.setDisable(false);
                informar("");
                DenunciaDTO enviada = tarefa.getValue();
                motivoRascunho = "";
                informar("Denúncia enviada.");
            });
            tarefa.setOnFailed(evento -> {
                painelPrincipal.setDisable(false);
                erro(tarefa.getException().getMessage());
            });

            painelPrincipal.setDisable(true);
            informar("A comunicar com a API…");
            Thread worker = new Thread(tarefa, "denunciar");
            worker.setDaemon(true);
            worker.start();
        } catch (IllegalArgumentException e) {
            erro(e.getMessage());
        }
    });
}
    
    /**
     * Desloca a lista de mensagens automaticamente para a última mensagem disponível.
     */
    private void irParaUltimaMensagem() {
        if (!listaMensagem.getItems().isEmpty()) {
            listaMensagem.scrollTo(listaMensagem.getItems().size() - 1);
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
     * Valida que um campo de texto obrigatório não fica vazio após {@code strip()} e não
     * ultrapassa o limite de caracteres especificado.
     *
     * @param entrada texto introduzido
     * @param campo nome do campo para composição da mensagem de erro
     * @param maximo comprimento máximo permitido
     * @return texto válido sem espaços nas extremidades
     * @throws IllegalArgumentException se estiver vazio ou exceder o comprimento máximo
     */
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