package lp.JavaFxClient.controllers;

import java.time.LocalDate;
import java.util.Objects;

import java.time.format.DateTimeFormatter;
import javafx.concurrent.Task;

import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import lp.JavaFxClient.dto.Categoria;
import lp.JavaFxClient.dto.EstatisticaDTO;
import lp.JavaFxClient.service.ApiService;

public class EstatisticasController extends VistaController {
	@FXML private Label estadoPedido;
    private ApiService api;
	@FXML 
	private VBox conteudo;
    @FXML 
    private DatePicker inicio;
    @FXML 
    private DatePicker fim;
    @FXML 
    private Label intervalo;
    @FXML 
    private Label perdidos;
    @FXML 
    private Label encontrados;
    @FXML 
    private Label resolvidos;
    @FXML 
    private Label categoriaPerdida;
    @FXML 
    private Label categoriaEncontrada;
    @FXML 
    private Label denuncias;
    @FXML 
    private Label aceites;
    @FXML 
    private Label banidos;
    
    private int gestorId;

    void configurar(ApiService api, int gestorId) {
        this.api = api;
        this.gestorId = gestorId;
    }

    @FXML
    public void onAtualizar() {
        LocalDate desde = inicio.getValue();
        LocalDate ate = fim.getValue();
        LocalDate hoje = LocalDate.now();
        if (Objects.requireNonNullElse(desde, hoje.minusDays(30)).isAfter(Objects.requireNonNullElse(ate, hoje))) {
            erro("A data de início deve ser igual ou anterior à data de fim.");
            return;
        }
        if (conteudo.isDisable()) return;
        Task<EstatisticaDTO> tarefa = new Task<>() {
            @Override
            protected EstatisticaDTO call() throws Exception {
                return api.estatisticas(gestorId, desde, ate);
            }
        };

        tarefa.setOnSucceeded(evento -> {
            conteudo.setDisable(false);
            informar("");
            mostrar(tarefa.getValue());
        });
        tarefa.setOnFailed(evento -> {
            conteudo.setDisable(false);
            erro(tarefa.getException().getMessage());
        });

        conteudo.setDisable(true);
        informar("A comunicar com a API…");
        Thread worker = new Thread(tarefa, "estatisticas");
        worker.setDaemon(true);
        worker.start();
    }

    @FXML
    private void onLimpar() {
        inicio.setValue(null);
        fim.setValue(null);
        onAtualizar();
    }

    private void mostrar(EstatisticaDTO dados) {
        intervalo.setText("Período de " + data(dados.dataInicio()) + " a " + data(dados.dataFim()));
        perdidos.setText(Integer.toString(dados.objetosPerdidos()));
        encontrados.setText(Integer.toString(dados.objetosEncontrados()));
        resolvidos.setText(Integer.toString(dados.objetosPerdidosResolvidos()));
        categoriaPerdida.setText(categoria(dados.categoriaMaisPerdida()));
        categoriaEncontrada.setText(categoria(dados.categoriaMaisEncontrada()));
        denuncias.setText(Integer.toString(dados.totalDenuncias()));
        aceites.setText(Integer.toString(dados.denunciasAceites()));
        banidos.setText(Integer.toString(dados.utilizadoresBanidos()));
    }

    private String categoria(String valor) {
        if (valor == null || valor.equals("0")) {
            return "—";
        }
        for (Categoria categoria : Categoria.values()) {
            if (valor.startsWith(categoria.name() + " ")) {
                return categoria + valor.substring(categoria.name().length());
            }
        }
        return valor;
    }

    private void informar(String texto) {
        estadoPedido.getStyleClass().remove("erro");
        estadoPedido.setText(texto);
    }

    private void erro(String texto) {
        informar(texto == null ? "O pedido falhou." : texto);
        estadoPedido.getStyleClass().add("erro");
    }

    private static String data(LocalDate valor) {
        return valor == null ? "—" : DateTimeFormatter.ofPattern("dd/MM/uuuu").format(valor);
    }
}
