package lp.JavaFxClient;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import java.io.IOException;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import lp.JavaFxClient.controllers.LoginController;
import lp.JavaFxClient.controllers.PrincipalController;
import lp.JavaFxClient.dto.*;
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
        } 
        catch (IllegalArgumentException e) {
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
    	try {
    		FXMLLoader loader = new FXMLLoader(
                    App.class.getResource("/login.fxml")
                );

                Scene cena = new Scene(loader.load(), 880, 570);
                cena.getStylesheets().add(App.class.getResource("/estilos.css").toExternalForm());

                LoginController controller = loader.getController();

                controller.configurar(api, this::abrirSessao);

                palco.setMinWidth(740);
                palco.setMinHeight(500);
                palco.setScene(cena);

                palco.sizeToScene();
                palco.centerOnScreen();

            } catch (IOException e) {

                new Alert(
                    Alert.AlertType.ERROR,
                    "Erro ao abrir o login. " + e.getMessage()
                ).showAndWait();
            }
    	}

    private void abrirSessao(UtilizadorDTO utilizador) {
    	try {
            FXMLLoader loader = new FXMLLoader(
                App.class.getResource("/principal.fxml"));

            Scene cena = new Scene(
                loader.load(), 1160, 750);

            PrincipalController controller =
                loader.getController();

            controller.configurar(
                api,
                utilizador,
                this::mostrarLogin);

            palco.setMinWidth(980);
            palco.setMinHeight(650);
            palco.setScene(cena);

            palco.sizeToScene();
            palco.centerOnScreen();

        } catch (IOException e) {

            new Alert(Alert.AlertType.ERROR,"Erro ao abrir a aplicação. "
                + e.getMessage()).showAndWait();
        }
    }
 
    public static void main(String[] args) { 
        launch(args); 
    } 
} 