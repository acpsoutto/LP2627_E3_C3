package lp.JavaFxClient;

import java.io.IOException;
import java.net.URL;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

public final class Vistas {
    private Vistas() {}

    public record Vista<C>(Parent raiz, C controller) {}
    public record Janela<C>(Stage palco, C controller) {}

    public static <C> Vista<C> carregar(String ficheiro) {
    	URL recurso = Vistas.class.getResource("/" + ficheiro);
    	if(recurso==null) {
    		throw new IllegalStateException("Vista FXML em falta: " + ficheiro);
    	}
        FXMLLoader loader = new FXMLLoader(Vistas.class.getResource(ficheiro));
        try {
            Parent raiz = loader.load();
            return new Vista<>(raiz, loader.getController());
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível carregar " + ficheiro, e);
        }
    }

    public static Scene cena(Vista<?> vista, double largura, double altura) {
        Scene cena = new Scene(vista.raiz(), largura, altura);
        cena.getStylesheets().add(Vistas.class.getResource("estilos.css").toExternalForm());
        return cena;
    }

    public static <C> Janela<C> modal(Window dono, String titulo, String ficheiro, double largura, double altura) {
        Vista<C> vista = carregar(ficheiro);
        Stage palco = new Stage();
        palco.initOwner(dono);
        palco.initModality(Modality.WINDOW_MODAL);
        palco.setTitle(titulo);
        palco.setScene(cena(vista, largura, altura));
        palco.setMinWidth(largura);
        palco.setMinHeight(altura);
        return new Janela<>(palco, vista.controller());
    }
}

