package lp.JavaFxClient.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import lp.JavaFxClient.dto.AnuncioDTO.Categoria;
import lp.JavaFxClient.dto.EstatisticaDTO;
import lp.JavaFxClient.service.ApiService;

import java.time.LocalDate;
import java.util.Objects;

public class EstatisticasController extends VistaController {
	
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

    @FXML
    private void initialize() {
        conteudo.disableProperty().bind(ocupadoProperty());
    }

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
        pedir(() -> api.estatisticas(gestorId, desde, ate), this::mostrar);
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

}
