package lp.JavaFxClient.controllers;

import lp.JavaFxClient.dto.ChatDTO;
import lp.JavaFxClient.dto.MensagemDTO;
import lp.JavaFxClient.dto.DenunciaDTO;
import lp.JavaFxClient.service.ApiService;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.control.ListCell;

public class ConversaController extends VistaController {

    @FXML 
    private ListView<ChatDTO> listaChat;
    @FXML 
    private ListView<MensagemDTO> listaMensagem;

    @FXML 
    private TextField mensagemEspaco;

    @FXML 
    private Label tituloConversa;
    @FXML 
    private Label contexto;

    @FXML 
    private Button btnEnviar;
    @FXML 
    private Button btnDenuncia;

    private int utilizadorId;
    private boolean leitura;

    private ChatDTO chatSelecionado;

    public void configurar(ApiService api, int utilizadorId, boolean leitura) {
        this.api = api;
        this.utilizadorId = utilizadorId;
        this.leitura = leitura;

        if (leitura) {
            btnEnviar.setVisible(false);
            btnEnviar.setManaged(false);
            mensagemEspaco.setVisible(false);
            mensagemEspaco.setManaged(false);
        }

        onAtualizar();
    }

    @FXML
    private void initialize() {
    	
        listaChat.disableProperty().bind(ocupadoProperty());
        listaMensagem.disableProperty().bind(ocupadoProperty());
        btnEnviar.disableProperty().bind(ocupadoProperty());

        // Inicialmente não existe nenhum chat selecionado
        btnEnviar.setDisable(true);
        btnDenuncia.setDisable(true);
        mensagemEspaco.setDisable(true);

        tituloConversa.setText("Seleciona uma conversa");

        listaChat.setPlaceholder(
            new Label("Não existem conversas disponíveis.")
        );

        listaMensagem.setPlaceholder(
            new Label("Seleciona um chat para ver as mensagens.")
        );

        // Quando selecionamos um chat, carregamos as suas mensagens
        listaChat.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, selecionado) -> {

                    if (selecionado != null) {
                        chatSelecionado = selecionado;
                        carregarMensagens(selecionado);
                    } else {
                        chatSelecionado = null;
                        listaMensagem.getItems().clear();
                        tituloConversa.setText("Seleciona uma conversa");
                        contexto.setText("");
                    }
                });

        configurarListaChats();
        configurarListaMensagens();
    }

    // Apresentação dos chats na lista esquerda
    private void configurarListaChats() {

        listaChat.setCellFactory(lista -> new ListCell<>() {

            @Override
            protected void updateItem(ChatDTO chat, boolean vazio) {
                super.updateItem(chat, vazio);

                if (vazio || chat == null) {
                    setText(null);
                } else {
                    setText("Conversa #" + chat.id()
                            + " - Anúncio #" + chat.anuncioId());
                }
            }
        });
    }

    // Apresentação das mensagens na lista direita
    private void configurarListaMensagens() {

        listaMensagem.setCellFactory(lista -> new ListCell<>() {

            private final Label autor = new Label();
            private final Label texto = new Label();
            private final VBox cartao = new VBox(4, autor, texto);

            {
                autor.getStyleClass().add("legenda");
                texto.setWrapText(true);
                texto.maxWidthProperty()
                     .bind(lista.widthProperty().subtract(60));

                cartao.getStyleClass().add("mensagem");
            }

            @Override
            protected void updateItem(MensagemDTO item, boolean vazio) {
                super.updateItem(item, vazio);

                if (vazio || item == null) {
                    setGraphic(null);
                    return;
                }

                boolean propria = item.emissorId() == utilizadorId;

                String remetente = propria
                        ? "Eu"
                        : "Participante #" + item.emissorId();

                autor.setText(remetente + " · " + dataHora(item.hora()));
                texto.setText(item.texto());

                setGraphic(cartao);
            }
        });
    }

    // Atualizar a lista de chats
    @FXML
    private void onAtualizar() {

        Integer idSelecionado = chatSelecionado == null
                ? null : chatSelecionado.id();

        pedir(
            () -> leitura
                    ? api.chatsParaAnalise(utilizadorId)
                    : api.meusChats(utilizadorId),

            chats -> {

                listaChat.getItems().setAll(chats);

                // Tentar manter o chat anteriormente selecionado
                if (idSelecionado != null) {

                    chats.stream()
                        .filter(c -> c.id() == idSelecionado)
                        .findFirst()
                        .ifPresentOrElse(
                            chat -> listaChat.getSelectionModel()
                                    .select(chat),
                            () -> listaChat.getSelectionModel().clearSelection()
                        );

                } else if (!chats.isEmpty()) {

                    listaChat.getSelectionModel().selectFirst();
                }
            }
        );
    }

    // Carregar mensagens do chat selecionado
    private void carregarMensagens(ChatDTO chat) {

        tituloConversa.setText("Conversa #" + chat.id());

        contexto.setText("Anúncio #" + chat.anuncioId());

        btnEnviar.setDisable(leitura);
        mensagemEspaco.setDisable(leitura);
        btnDenuncia.setDisable(leitura);

        int id = chat.id();

        pedir(
            () -> api.mensagens(id, utilizadorId),

            mensagens -> {

                // Evita apresentar mensagens de um chat que já não está selecionado
                if (chatSelecionado == null ||
                    chatSelecionado.id() != id) {
                    return;
                }

                listaMensagem.getItems().setAll(mensagens);

                if (!mensagens.isEmpty()) {
                    listaMensagem.scrollTo(mensagens.size() - 1);
                }
            }
        );
    }

    // Enviar mensagem
    @FXML
    private void onEnviar() {

        if (chatSelecionado == null || leitura) {
            return;
        }

        validar(() -> {

            String texto = textoObrigatorio(
                    mensagemEspaco.getText(),
                    "a mensagem",
                    500
            );

            int id = chatSelecionado.id();

            pedir(
                () -> api.enviar(
                    id,
                    new MensagemDTO.Nova(utilizadorId, texto)
                ),

                enviada -> {

                    if (chatSelecionado == null ||
                        chatSelecionado.id() != id) {
                        return;
                    }

                    listaMensagem.getItems().add(enviada);

                    listaMensagem.scrollTo(
                        listaMensagem.getItems().size() - 1
                    );

                    mensagemEspaco.clear();
                }
            );
        });
    }

    // Abrir denúncia
    @FXML
    private void onAbrirDenuncia() {

        if (chatSelecionado == null || leitura) {
            return;
        }

        TextInputDialog dialog = new TextInputDialog();

        dialog.setTitle("Denunciar participante");
        dialog.setHeaderText("Denunciar participante da conversa");
        dialog.setContentText("Motivo da denúncia:");

        dialog.showAndWait().ifPresent(motivo -> {

            validar(() -> {

                String justificacao = textoObrigatorio(
                    motivo,
                    "o motivo",
                    255
                );

                int id = chatSelecionado.id();

                pedir(
                    () -> api.denunciar(
                        new DenunciaDTO.Nova(
                            utilizadorId,
                            id,
                            justificacao
                        )
                    ),

                    enviada -> informar("Denúncia enviada com sucesso.")
                );
            });
        });
    }
}