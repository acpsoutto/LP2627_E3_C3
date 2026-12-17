package lp.JavaFxClient.controllers;

import java.util.List;
import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.concurrent.Task;

import java.io.IOException;
import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lp.JavaFxClient.dto.*;
import lp.JavaFxClient.service.ApiService;

/**
 * Controlador da vista de listagem e gestão de anúncios no cliente JavaFX
 * 
 * <p>Permite pesquisar e filtrar anuncios, consultar detalhes, iniciar uma conversa para reivindicar um item,
 * apagar anuncios proprios e abrir o formulario de criação de novos anuncios.</p>
 */
public class AnunciosController {
    @FXML private Label estadoPedido;
    private ApiService api;

    @FXML private VBox painel;
    @FXML private TableView<AnuncioDTO> tabela;
    @FXML private TableColumn<AnuncioDTO,Integer> colId;
    @FXML private TableColumn<AnuncioDTO,TipoAnuncio> colTipo;
    @FXML private TableColumn<AnuncioDTO,Categoria> colCategoria;
    @FXML private TableColumn<AnuncioDTO,String> colTitulo, colCor, colPublicadorNome, colDataPublicacao;
    @FXML private ComboBox<TipoAnuncio> tipo;
    @FXML private ComboBox<Categoria> categoria;
    @FXML private CheckBox meus;
    @FXML private TextField titulo, cor;
    @FXML private TextArea resumo;
    @FXML private Button ver, contactar, remover;
    private int utilizadorId;
    private Consumer<ChatDTO> abrirChat;

    /**
     * Configura as dependencias e o contexto do utilizador autenticado para este controlador
     * @param api servico HTTP utilizado para comunicar com a API REST
     * @param id identificador do utilizador atual
     * @param abrirChat callback invocado quando é aberto ou criado um chat apos reivindicar um anuncio
     */
    
    void configurar(ApiService api, int id, Consumer<ChatDTO> abrirChat) {
        this.api = api;
        utilizadorId = id;
        this.abrirChat = abrirChat;
    }
    

    /**
     * Inicializa os filtros, as colunas da tabela e os ouvintes de seleção da interface.
     */
    @FXML private void initialize() {
        tipo.getItems().setAll(TipoAnuncio.values());
        categoria.getItems().setAll(Categoria.values());
        for (Control filtro : new Control[]{tipo, categoria, cor, titulo}) {
            filtro.disableProperty().bind(meus.selectedProperty());
        }
        colId.setCellValueFactory(celula -> new ReadOnlyObjectWrapper<>(celula.getValue().id()));
        colTitulo.setCellValueFactory(celula -> new ReadOnlyObjectWrapper<>(celula.getValue().titulo()));
        colTipo.setCellValueFactory(celula -> new ReadOnlyObjectWrapper<>(celula.getValue().tipo()));
        colCategoria.setCellValueFactory(celula -> new ReadOnlyObjectWrapper<>(celula.getValue().categoria()));
        colCor.setCellValueFactory(celula -> new ReadOnlyObjectWrapper<>(celula.getValue().cor()));
        colPublicadorNome.setCellValueFactory(celula -> new ReadOnlyObjectWrapper<>(celula.getValue().publicadorNome()));
        colDataPublicacao.setCellValueFactory(celula -> new ReadOnlyObjectWrapper<>(data(celula.getValue().dataPublicacao())));
        tabela.getSelectionModel().selectedItemProperty().addListener((o, antes, atual) -> mostrar(atual));
        mostrar(null);
    }
    
    /**
     * Atualiza o painel de resumo e o estado dos botoes de ação consoante o anuncio selecionado.
     * 
     * @param a anuncio selecionado na tabela, ou {@code null} quando não há seleção
     */
    private void mostrar(AnuncioDTO a) {
        ver.setDisable(a == null);
        remover.setDisable(a == null || a.publicadorId() != utilizadorId);
        contactar.setDisable(a == null || a.publicadorId() == utilizadorId || a.estado() != Estado.PENDENTE);
        resumo.setText(a == null ? "" : a.titulo() + " · " + a.estado() + " · " + a.publicadorNome()
                + (a.dataPerda() == null ? " · " + a.localizacao() : " · Perda em " + data(a.dataPerda()))
                + "\n" + a.descricao());
    }
    

    /**
     * Carrega a lista de anúncios de forma assíncrona de acordo com os filtros ou com a opção
     * de mostrar apenas os anúncios do utilizador atual.
     */
    @FXML void onAtualizar() {
        boolean proprios = meus.isSelected();
        String texto = titulo.getText().strip();
        String tonalidade = cor.getText().strip();
        String t = tipo.getValue() == null ? null : tipo.getValue().name();
        String c = categoria.getValue() == null ? null : categoria.getValue().name();
        if (!proprios && !texto.isEmpty() && texto.length() < 3) {
            erro("Introduza pelo menos três caracteres no título.");
            return;
        }
        if (painel.isDisable()) return;
        Task<List<AnuncioDTO>> tarefa = new Task<>() {
            @Override
            protected List<AnuncioDTO> call() throws Exception {
                return proprios ? api.meusAnuncios(utilizadorId) : api.anuncios(t, c, tonalidade, texto);
            }
        };

        tarefa.setOnSucceeded(evento -> {
            painel.setDisable(false);
            informar("");
            List<AnuncioDTO> lista = tarefa.getValue();
            tabela.getSelectionModel().clearSelection();
            tabela.getItems().setAll(lista);
            informar("Anúncios encontrados: " + lista.size());
        });
        tarefa.setOnFailed(evento -> {
            painel.setDisable(false);
            erro(tarefa.getException().getMessage());
        });

        painel.setDisable(true);
        informar("A comunicar com a API…");
        Thread worker = new Thread(tarefa, "meusAnuncios");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * Limpa os critérios de pesquisa e atualiza a listagem de anúncios.
     */
    @FXML private void limpar() {
        meus.setSelected(false);
        tipo.setValue(null);
        categoria.setValue(null);
        titulo.clear();
        cor.clear();
        onAtualizar();
    }


    /**
     * Obtém os dados atualizados do anúncio selecionado na API e apresenta o respetivo resumo.
     */
    @FXML private void detalhes() {
        int id = tabela.getSelectionModel().getSelectedItem().id();
        if (painel.isDisable()) return;
        Task<AnuncioDTO> tarefa = new Task<>() {
            @Override
            protected AnuncioDTO call() throws Exception {
                return api.anuncio(id);
            }
        };

        tarefa.setOnSucceeded(evento -> {
            painel.setDisable(false);
            informar("");
            mostrar(tarefa.getValue());
        });
        tarefa.setOnFailed(evento -> {
            painel.setDisable(false);
            erro(tarefa.getException().getMessage());
        });

        painel.setDisable(true);
        informar("A comunicar com a API…");
        Thread worker = new Thread(tarefa, "anuncio");
        worker.setDaemon(true);
        worker.start();
    }
    
    /**
     * Reivindica o anúncio selecionado para o utilizador atual e abre a conversa associada.
     */
    @FXML private void reivindicar() {
        int id = tabela.getSelectionModel().getSelectedItem().id();
        if (painel.isDisable()) return;
        Task<ChatDTO> tarefa = new Task<>() {
            @Override
            protected ChatDTO call() throws Exception {
                return api.reivindicar(id, utilizadorId);
            }
        };

        tarefa.setOnSucceeded(evento -> {
            painel.setDisable(false);
            informar("");
            abrirChat.accept(tarefa.getValue());
        });
        tarefa.setOnFailed(evento -> {
            painel.setDisable(false);
            erro(tarefa.getException().getMessage());
        });

        painel.setDisable(true);
        informar("A comunicar com a API…");
        Thread worker = new Thread(tarefa, "reivindicar");
        worker.setDaemon(true);
        worker.start();
    }
    

    /**
     * Solicita confirmação e remove de forma assíncrona o anúncio selecionado pertencente
     * ao utilizador atual.
     */
    @FXML private void apagar() {
        AnuncioDTO a = tabela.getSelectionModel().getSelectedItem();
        if (!confirmar("Apagar anúncio?", a.titulo())) return;
        if (painel.isDisable()) return;
        Task<Void> tarefa = new Task<>() {
            @Override
            protected Void call() throws Exception {
                api.apagarAnuncio(a.id(), utilizadorId);
                return null;
            }
        };

        tarefa.setOnSucceeded(evento -> {
            painel.setDisable(false);
            informar("");
            tabela.getItems().remove(a);
        });
        tarefa.setOnFailed(evento -> {
            painel.setDisable(false);
            erro(tarefa.getException().getMessage());
        });

        painel.setDisable(true);
        informar("A comunicar com a API…");
        Thread worker = new Thread(tarefa, "apagarAnuncio");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * Abre uma janela modal para publicar um novo anúncio e atualiza a lista se for criado.
     */
    @FXML private void novo() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/publicar.fxml"));
            Stage palco = new Stage();
            palco.initOwner(estadoPedido.getScene().getWindow());
            palco.initModality(Modality.WINDOW_MODAL);
            palco.setTitle("Novo anúncio");
            palco.setScene(new Scene(loader.load()));
            PublicarController controller = loader.getController();
            controller.configurar(api, utilizadorId);
            palco.setOnCloseRequest(evento -> {
                if (controller.emPedido()) evento.consume();
            });
            palco.showAndWait();
            if (controller.isPublicado()) limpar();
        } catch (IOException e) {
            erro("Não foi possível abrir o formulário do anúncio.");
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
     * @param texto mensagem de erro a apresentar, ou {@code null} para usar uma mensagem genérica.
     */
    private void erro(String texto) {
        informar(texto == null ? "O pedido falhou." : texto);
        estadoPedido.getStyleClass().add("erro");
    }

    /**
     * Exibe uma caixa de diálogo modal de confirmação associada à janela atual.
     * 
     * @param titulo cabeçalho do dialogo de confirmação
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
     * Formata uma data no padrap {@code dd/MM/aaaa}, devolvendo {@code "-"} se for {@code null}
     * @param valor data a formatar
     * @return formatada ou {@code "-"}
     */
    private static String data(LocalDate valor) {
        return valor == null ? "—" : DateTimeFormatter.ofPattern("dd/MM/uuuu").format(valor);
    }
}