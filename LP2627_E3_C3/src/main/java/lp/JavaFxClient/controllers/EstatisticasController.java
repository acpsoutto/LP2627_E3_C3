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

/**
 * Controlador reponsavel pela vista de estatisticas do gestor.
 * Permite consultar e apresentar os indicadores de anuncios, denuncias e utilizadores
 * num determinado intervalo de datas, comuncando de forma assincrona com a API.
 */
public class EstatisticasController {
	@FXML private Label estadoPedido;
	/** Serviço utilizado para realizar os pedidos HTTP a API. */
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
    
    /** Identificador do gestor com sessão iniciada. */
    private int gestorId;
    /**
     * Configura as dependencias necessarias para o funcionamento do controlador.
     * 
     * @param api insantcia do serviço de comunicação com a API
     * @param gestorId identificador do gestor autenticado
     */
    void configurar(ApiService api, int gestorId) {
        this.api = api;
        this.gestorId = gestorId;
    }
    
    /**
     * Valida o inervalo de datas selecionado e solicita as estatisticas atualizadas a API
     * numa tarefa em segundo plano, desativando o conteudo enquanto aguarda a resposta.
     */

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
    /**
     * Limpa os filtros de data (inicio e fim) e recarrega as estatisticas por omissão.
     */
    @FXML
    private void onLimpar() {
        inicio.setValue(null);
        fim.setValue(null);
        onAtualizar();
    }
    /**
     * Atualiza as etiquetas da interface grafica com os valores recebidos da API.
     * 
     * @param dados objeto DTO contendo as estatisticas calculadas pelo servidor
     */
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
    /**
     * Formata o texto de um categoria estatistica, substituindo o nome tecnico do enumerado
     * pela sua representação legivel ou devolvendo um travessãi caso não existam registos.
     * 
     * @param valor texto bruto da categoria devolvido pela API
     * @return texto formatado para apresentação na interface ou {@code "-"} se invalido/zero
     */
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
    /**
     * Apresenta uma mensagem informativa na etiqueta de estado, removendo o estilo de erro.
     * 
     * @param texto Mensagem a apresentar ao utilizador
     */
    private void informar(String texto) {
        estadoPedido.getStyleClass().remove("erro");
        estadoPedido.setText(texto);
    }
    /**
     * Apresenta uma mensagem de erro na etiqueta de estado, aplicando o estilo visual de erro.
     *
     * @param texto descrição do erro; se for {@code null}, mostra uma mensagem genérica
     */
    private void erro(String texto) {
        informar(texto == null ? "O pedido falhou." : texto);
        estadoPedido.getStyleClass().add("erro");
    }
    
    /**
     * Formata uma data no padrão {@code dd/MM/uuu}.
     * 
     * @param valor Data a formatar
     * @return Data formatada ou {@code "-"} caso o valor seja {@code null}
     */
    private static String data(LocalDate valor) {
        return valor == null ? "—" : DateTimeFormatter.ofPattern("dd/MM/uuuu").format(valor);
    }
}
