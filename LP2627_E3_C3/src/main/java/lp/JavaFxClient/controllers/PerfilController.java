package lp.JavaFxClient.controllers;

import javafx.concurrent.Task;

import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Modality;
import java.io.IOException;
import lp.JavaFxClient.dto.UtilizadorDTO;
import lp.JavaFxClient.service.ApiService;

/**
 * Controlador JavaFX responsável pela visualização e edição do perfil do utilizador autenticado.
 * Permite atualizar os dados da conta a partir da API e abrir uma janela modal para editar o perfil.
 */
public class PerfilController {
    @FXML 
    private Label estadoPedido;
    private ApiService api;
	@FXML 
	private VBox conteudo;
    @FXML 
    private Label nome;
    @FXML 
    private Label email;
    @FXML 
    private Label tipo;
    
    private UtilizadorDTO conta;
    private Consumer<UtilizadorDTO> atualizarIdentidade;

    /**
     * Configura as dependências do controlador e apresenta inicialmente os dados da conta.
     * @param api instância do {@link ApiService} utilizada para comunicar com a API
     * @param conta dados iniciais do utilizador autenticado
     * @param atualizarIdentidade ação executada sempre que os dados do utilizador são atualizados
     */
    public void configurar(ApiService api, UtilizadorDTO conta, Consumer<UtilizadorDTO> atualizarIdentidade) {
        this.api = api;
        this.atualizarIdentidade = atualizarIdentidade;
        mostrar(conta);
    }

    /**
     * Inicia uma tarefa em segundo plano para recarregar os dados do utilizador atual a partir da API.
     * Ignora o pedido caso já exista uma operação em curso no contentor.
     */
    @FXML
    public void onAtualizar() {
        int id = conta.id();
        if (conteudo.isDisable()) return;
        Task<UtilizadorDTO> tarefa = new Task<>() {
            @Override
            protected UtilizadorDTO call() throws Exception {
                return api.utilizador(id);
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
        Thread worker = new Thread(tarefa, "utilizador");
        worker.setDaemon(true);
        worker.start();
    }
  
    /**
     * Abre uma janela modal com o formulário de edição de conta ({@code /conta.fxml}) e,
     * caso sejam guardadas alterações, atualiza a vista e notifica o utilizador.
     */
    @FXML
    private void onEditar() {
        UtilizadorDTO guardado;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/conta.fxml"));
            Stage palco = new Stage();
            palco.initOwner(estadoPedido.getScene().getWindow());
            palco.initModality(Modality.WINDOW_MODAL);
            palco.setTitle("Editar perfil");
            palco.setScene(new Scene(loader.load(), 500, 485));
            ContaController controller = loader.getController();
            controller.configurar(api, conta);
            palco.setOnCloseRequest(evento -> {
                if (controller.emPedido()) evento.consume();
            });
            palco.showAndWait();
            guardado = controller.resultado();
        } catch (IOException e) {
            erro("Não foi possível abrir o formulário da conta.");
            return;
        }
        if (guardado != null) {
            mostrar(guardado);
            informar("Perfil atualizado.");
        }
    }

    /**
     * Atualiza o estado interno da conta, preenche as etiquetas da interface e propaga
     * os novos dados através de {@link #atualizarIdentidade}.
     * @param utilizador dados do utilizador a apresentar
     */
    private void mostrar(UtilizadorDTO utilizador) {
        conta = utilizador;
        nome.setText(utilizador.nome());
        email.setText(utilizador.email());
        tipo.setText(utilizador.tipo().toString());
        atualizarIdentidade.accept(utilizador);
    }
    
    /**
     * Atualiza a etiqueta de estado removendo o estilo de erro.
     * @param texto mensagem a apresentar (ou cadeia vazia para limpar)
     */
    private void informar(String texto) {
        estadoPedido.getStyleClass().remove("erro");
        estadoPedido.setText(texto);
    }

    /**
     * Apresenta uma mensagem de erro na etiqueta de estado aplicando a classe CSS {@code erro}.
     * @param texto mensagem de erro, ou {@code null} para usar uma mensagem genérica
     */
    private void erro(String texto) {
        informar(texto == null ? "O pedido falhou." : texto);
        estadoPedido.getStyleClass().add("erro");
    }

}
