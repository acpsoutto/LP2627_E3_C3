package lp.JavaFxClient;

import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import lp.JavaFxClient.controllers.LoginController;
import lp.JavaFxClient.controllers.PrincipalController;
import lp.JavaFxClient.dto.UtilizadorDTO;
import lp.JavaFxClient.service.ApiService;

public class App extends Application { 
	private Stage palco;
    private ApiService api;

	  
    @Override 
    public void start(Stage stage) throws Exception { 
    	palco = stage;
        palco.setTitle("Achados e Perdidos");
        try {
            api = new ApiService(System.getProperty("api.baseUrl", "http://localhost:8080"));
        } catch (IllegalArgumentException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR,
                    "Indique um endereço HTTP ou HTTPS válido na propriedade api.baseUrl.");
            alerta.setHeaderText("Endereço da API inválido");
            alerta.showAndWait();
            return;
        }
        mostrarLogin();
        palco.show();
    }
    
    private void mostrarLogin() {
        Vistas.Vista<LoginController> vista = Vistas.carregar("login.fxml");
        vista.controller().configurar(api, this::abrirSessao);
        mostrar(vista, 880, 570, 740, 500);
    }
    private void abrirSessao(UtilizadorDTO utilizador) {
        Vistas.Vista<PrincipalController> vista = Vistas.carregar("principal.fxml");
        vista.controller().configurar(api, utilizador, this::mostrarLogin);
        mostrar(vista, 1160, 750, 940, 650);
    }
    private void mostrar(Vistas.Vista<?> vista, double largura, double altura, double minLargura, double minAltura) {
        palco.setMinWidth(minLargura);
        palco.setMinHeight(minAltura);
        palco.setScene(Vistas.cena(vista, largura, altura));
        palco.sizeToScene();
        palco.centerOnScreen();
    }
 
    public static void main(String[] args) { 
        launch(args); 
    } 
} 