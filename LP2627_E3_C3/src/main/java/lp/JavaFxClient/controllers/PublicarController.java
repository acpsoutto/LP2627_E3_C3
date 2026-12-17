package lp.JavaFxClient.controllers;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.stage.Stage;
import javafx.scene.layout.VBox;
import lp.JavaFxClient.service.ApiService;
import javafx.scene.control.*;
import lp.JavaFxClient.dto.*;

/**
 * Controlador JavaFX responsável pelo formulário de publicação de novos anúncios
 * (objetos perdidos ou encontrados). Valida os campos introduzidos e submete o pedido à API.
 */
public class PublicarController {
    @FXML 
    private Label estadoPedido;
    private ApiService api;


    private boolean publicado;
    private int utilizadorId;
    @FXML 
    private VBox painel;
    @FXML 
    private DatePicker data;
    @FXML 
    private TextField local;
    @FXML 
    private TextArea descricao;
    @FXML 
    private ComboBox<TipoAnuncio> tipo;
    @FXML 
    private ComboBox<Categoria> categoria;
    @FXML 
    private TextField titulo, cor;
    
    /**
     * Configura o serviço de API e o identificador do autor do anúncio.
     *
     * @param api instância do {@link ApiService} utilizada para submeter a publicação
     * @param utilizadorId identificador do utilizador que cria o anúncio
     */
    public void configurar(ApiService api, int utilizadorId) {
        this.api = api;
        this.utilizadorId = utilizadorId;
    }

    /**
     * Fecha a janela associada ao formulário.
     */
    @FXML 
    private void fechar() {
        ((Stage) estadoPedido.getScene().getWindow()).close();
    }

    /**
     * Indica se o anúncio foi publicado com sucesso.
     *
     * @return {@code true} se a publicação foi concluída com sucesso, {@code false} caso contrário
     */
    public boolean isPublicado() { 
    	return publicado; 
    }

    
    /**
     * Preenche as opções de tipo e categoria, bloqueia a edição direta da data e adapta
     * a disponibilidade dos campos de localização e data consoante o tipo de anúncio selecionado.
     */
    @FXML 
    private void initialize() {
        tipo.getItems().setAll(TipoAnuncio.values());
        categoria.getItems().setAll(Categoria.values());
        data.setEditable(false);
        tipo.valueProperty().addListener((o, antes, valor) -> {
            local.setDisable(valor == TipoAnuncio.PERDIDO);
            data.setDisable(valor == TipoAnuncio.ENCONTRADO);
        });
        tipo.setValue(TipoAnuncio.PERDIDO);
    }

    /**
     * Valida os dados do formulário e, se válidos, envia o novo anúncio para a API
     * numa tarefa em segundo plano, fechando a janela em caso de sucesso.
     */
    @FXML 
    private void guardar() {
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
    
    /**
     * Verifica se existe neste momento um pedido de publicação em curso.
     *
     * @return {@code true} se o painel estiver desativado por um pedido ativo, {@code false} caso contrário
     */
    public boolean emPedido() {
        return painel.isDisable();
    }

    /**
     * Atualiza a etiqueta de estado removendo o estilo de erro.
     *
     * @param texto mensagem a apresentar (ou cadeia vazia para limpar)
     */
    private void informar(String texto) {
        estadoPedido.getStyleClass().remove("erro");
        estadoPedido.setText(texto);
    }

    /**
     * Apresenta uma mensagem de erro na etiqueta de estado aplicando a classe CSS {@code erro}.
     *
     * @param texto mensagem de erro, ou {@code null} para usar uma mensagem genérica
     */
    private void erro(String texto) {
        informar(texto == null ? "O pedido falhou." : texto);
        estadoPedido.getStyleClass().add("erro");
    }
}