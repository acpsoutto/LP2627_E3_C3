package lp.JavaFxClient.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import lp.JavaFxClient.Vistas;
import lp.JavaFxClient.dto.UtilizadorDTO;
import lp.JavaFxClient.service.ApiService;

public class PerfilController {
	@FXML private VBox conteudo;
    @FXML private Label nome;
    @FXML private Label email;
    @FXML private Label tipo;
    
    private UtilizadorDTO conta;
    private Consumer<UtilizadorDTO> atualizarIdentidade;

    @FXML
    private void initialize() {
        conteudo.disableProperty().bind(ocupadoProperty());
    }

    void configurar(ApiService api, UtilizadorDTO conta, Consumer<UtilizadorDTO> atualizarIdentidade) {
        this.api = api;
        this.atualizarIdentidade = atualizarIdentidade;
        mostrar(conta);
    }

    @FXML
    void onAtualizar() {
        int id = conta.id();
        pedir(() -> api.utilizador(id), this::mostrar);
    }
    @FXML
    private void onEditar() {
        Vistas.Janela<ContaController> edicao = Vistas.modal(janela(), "Editar perfil", "conta.fxml", 500, 485);
        edicao.controller().configurar(api, conta);
        edicao.controller().mostrarModal(edicao.palco());
        UtilizadorDTO guardado = edicao.controller().resultado();
        if (guardado != null) {
            mostrar(guardado);
            informar("Perfil atualizado.");
        }
    }

    private void mostrar(UtilizadorDTO utilizador) {
        conta = utilizador;
        nome.setText(utilizador.nome());
        email.setText(utilizador.email());
        tipo.setText(utilizador.tipo().toString());
        atualizarIdentidade.accept(utilizador);
    }

}
