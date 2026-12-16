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

    void configurar(ApiService api, int id, Consumer<ChatDTO> abrirChat) {
        this.api = api;
        utilizadorId = id;
        this.abrirChat = abrirChat;
    }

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

    private void mostrar(AnuncioDTO a) {
        ver.setDisable(a == null);
        remover.setDisable(a == null || a.publicadorId() != utilizadorId);
        contactar.setDisable(a == null || a.publicadorId() == utilizadorId || a.estado() != Estado.PENDENTE);
        resumo.setText(a == null ? "" : a.titulo() + " · " + a.estado() + " · " + a.publicadorNome()
                + (a.dataPerda() == null ? " · " + a.localizacao() : " · Perda em " + data(a.dataPerda()))
                + "\n" + a.descricao());
    }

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

    @FXML private void limpar() {
        meus.setSelected(false);
        tipo.setValue(null);
        categoria.setValue(null);
        titulo.clear();
        cor.clear();
        onAtualizar();
    }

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

    private static String data(LocalDate valor) {
        return valor == null ? "—" : DateTimeFormatter.ofPattern("dd/MM/uuuu").format(valor);
    }
}