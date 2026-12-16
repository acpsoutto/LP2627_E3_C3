package lp.JavaFxClient.controllers;

import com.upt.lp.achados.service.ApiService;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Function;

abstract class VistaController {
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");

    @FXML private Label estadoPedido;
    private final ReadOnlyBooleanWrapper ocupado = new ReadOnlyBooleanWrapper();
    protected ApiService api;

    protected ReadOnlyBooleanProperty ocupadoProperty() {
        return ocupado.getReadOnlyProperty();
    }

    protected Window janela() {
        return estadoPedido.getScene().getWindow();
    }

    protected void informar(String texto) {
        estadoPedido.getStyleClass().remove("erro");
        estadoPedido.setText(texto);
    }

    protected void erro(String texto) {
        informar(texto);
        estadoPedido.getStyleClass().add("erro");
    }

    protected void mostrarModal(Stage palco) {
        palco.setOnCloseRequest(evento -> {
            if (ocupado.get()) {
                evento.consume();
            }
        });
        palco.showAndWait();
    }

    protected boolean confirmar(String titulo, String texto) {
        Alert dialogo = new Alert(Alert.AlertType.CONFIRMATION, texto, ButtonType.OK, ButtonType.CANCEL);
        dialogo.initOwner(janela());
        dialogo.setTitle("Achados e Perdidos");
        dialogo.setHeaderText(titulo);
        ((Button) dialogo.getDialogPane().lookupButton(ButtonType.OK)).setText("Confirmar");
        ((Button) dialogo.getDialogPane().lookupButton(ButtonType.CANCEL)).setText("Cancelar");
        return dialogo.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    protected <T> void pedir(Callable<T> operacao, Consumer<T> sucesso) {
        if (ocupado.get()) {
            return;
        }
        Task<T> tarefa = new Task<>() {
            @Override
            protected T call() throws Exception {
                return operacao.call();
            }
        };
        tarefa.setOnSucceeded(evento -> {
            ocupado.set(false);
            informar("");
            sucesso.accept(tarefa.getValue());
        });
        tarefa.setOnFailed(evento -> {
            ocupado.set(false);
            String mensagem = tarefa.getException().getMessage();
            erro(mensagem == null ? "O pedido falhou. Pode tentar novamente." : mensagem);
        });
        ocupado.set(true);
        informar("A comunicar com a API…");
        Thread.ofVirtual().name("pedido-api").start(tarefa);
    }

    protected void validar(Runnable acao) {
        try {
            acao.run();
        } catch (IllegalArgumentException e) {
            erro(e.getMessage());
        }
    }

    protected static String textoObrigatorio(String entrada, String campo, int maximo) {
        String texto = entrada.strip();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("Preencha " + campo + ".");
        }
        if (texto.length() > maximo) {
            throw new IllegalArgumentException("O campo " + campo + " aceita até " + maximo + " caracteres.");
        }
        return texto;
    }

    protected static String data(LocalDate valor) {
        return valor == null ? "—" : DATA.format(valor);
    }

    protected static String dataHora(LocalDateTime valor) {
        return valor == null ? "—" : DATA_HORA.format(valor);
    }

    protected static <T, V> void coluna(TableColumn<T, V> coluna, Function<T, V> valor) {
        coluna.setCellValueFactory(celula -> new ReadOnlyObjectWrapper<>(valor.apply(celula.getValue())));
    }
}
