package lp.JavaFxClient.controllers;

import java.util.Objects;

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
import lp.JavaFxClient.dto.AnuncioDTO;
import lp.JavaFxClient.dto.ChatDTO;
import lp.JavaFxClient.dto.DenunciaDTO;
import lp.JavaFxClient.dto.EstadoDTO;
import lp.JavaFxClient.dto.MensagemDTO;
import lp.JavaFxClient.service.ApiService;

import java.util.List;
import java.util.Objects;

public class ConversaController extends VistaController {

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

    public void configurar(ApiService api, int utilizadorId, boolean leitura) {
        this.api = api;
        this.utilizadorId = utilizadorId;
        this.leitura = leitura;
        
        tituloLista.setText(leitura ? "Conversas sinalizadas" : "Os meus chats");
        compositor.setVisible(!leitura);
        btnDenuncia.setVisible(!leitura);
        btnResolver.setVisible(!leitura);
    }

    @FXML
    private void initialize() {
    	painelPrincipal.disableProperty().bind(ocupadoProperty());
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

    public void selecionarAoAtualizar(int chatId) {
        chatPorAbrir = chatId;
    }
    
    @FXML
    private void onAtualizar() {
    	Integer pedido = chatPorAbrir;
    	Integer anterior = chatSelecionado == null ? null : chatSelecionado.id();
    	Integer id = pedido == null ? anterior : pedido;

        pedir(() -> leitura ? api.chatsParaAnalise(utilizadorId) :
        	api.meusChats(utilizadorId), chats -> {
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
        }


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

    private void carregarMensagens(ChatDTO chat) {
        pedir(() -> new Historico(leitura ? null : api.anuncio(chat.anuncioId()),
                api.mensagens(chat.id(), utilizadorId)), resultado -> {
            if (resultado.anuncio() != null) {
                AnuncioDTO anuncio = resultado.anuncio();
                tituloConversa.setText(anuncio.titulo());
                contexto.setText("Anúncio #" + chat.anuncioId() + " · " + anuncio.estado());
                boolean pendente = anuncio.estado() == EstadoDTO.PENDENTE;
                podeEscrever.set(pendente);
                podeResolver.set(pendente && anuncio.publicadorId() == utilizadorId);
            }
            listaMensagem.setPlaceholder(new Label("Ainda não há mensagens."));
            listaMensagem.getItems().setAll(resultado.mensagens());
            irParaUltimaMensagem();
        });
    }

    @FXML
    private void onEnviar() {
            if (podeEscrever.get()) {
                validar(() -> enviar(textoObrigatorio(mensagemEspaco.getText(), "a mensagem", 500)));
            }
    }

    @FXML
    private void onResolver() {
        if (podeResolver.get() && confirmar("Marcar como resolvido?",
                "O anúncio e as suas conversas deixarão de aparecer nas listas de itens ativos.")) {
            enviar(COMANDO_RESOLUCAO);
        }
    }

    private void enviar(String texto) {
        ChatDTO chat = chatSelecionado;
        boolean resolve = podeResolver.get() && COMANDO_RESOLUCAO.equalsIgnoreCase(texto);
        MensagemDTO.Nova nova = new MensagemDTO.Nova(utilizadorId, texto);
        pedir(() -> api.enviar(chat.id(), nova), enviada -> {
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
    }

    @FXML
    private void onAbrirDenuncia() {
        if (!podeEscrever.get()) {
            return;
        }
        int chatId = chatSelecionado.id();
        TextInputDialog dialogo = new TextInputDialog(motivoRascunho);
        dialogo.initOwner(janela());
        dialogo.setTitle("Denunciar participante");
        dialogo.setHeaderText("Denunciar participante da conversa");
        dialogo.setContentText("Motivo da denúncia:");
        ((Button) dialogo.getDialogPane().lookupButton(ButtonType.OK)).setText("Denunciar");
        ((Button) dialogo.getDialogPane().lookupButton(ButtonType.CANCEL)).setText("Cancelar");
        dialogo.showAndWait().ifPresent(motivo -> {motivoRascunho = motivo;
            validar(() -> {

                String justificacao = textoObrigatorio(motivo,"o motivo",255);
                DenunciaDTO.Nova dados = new DenunciaDTO.Nova(utilizadorId, chatId, justificacao);
                
                pedir(() -> api.denunciar(dados), enviada -> {
                	motivoRascunho = "";
                	informar("Denúncia enviada.");
                });
            });
        });
    }

    private void irParaUltimaMensagem() {
        if (!listaMensagem.getItems().isEmpty()) {
            listaMensagem.scrollTo(listaMensagem.getItems().size() - 1);
        }
    }
}