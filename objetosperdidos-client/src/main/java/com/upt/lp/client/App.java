package com.upt.lp.client;

import javafx.application.Application; //classe base de qualquer app JavaFX, é a que arranca tudo
import javafx.scene.Scene;//A CENA: o conteudo que vai dentro da janela
import javafx.scene.control.Label;// um texto simples para mostrar no ecra
import javafx.scene.layout.StackPane;// um CONTENTOR (layout) que poe o que tem la dentro ao centro
import javafx.stage.Stage;// a janela em si

public class App extends Application {
/**
 * O JavaFX chama este método sozinho quando a aplicação arranca e entrega-lhe a janela principal (stage). 
 * Tudo o que quer mostrar monta-se aqui. O @Override indica que está a substituir o start da classe Application.
 */
    @Override
    public void start(Stage stage) {
        StackPane root = new StackPane(new Label("Cliente Objetos Perdidos a funcionar!"));
        stage.setTitle("Objetos Perdidos");//Define o título que aparece na barra da janela.
        stage.setScene(new Scene(root, 500, 300));//Cria uma cena com o root lá dentro, com 500 
        //de largura por 300 de altura, e coloca-a na janela.
        stage.show();//Mostra a janela. Sem esta linha ela existe, mas fica invisível.
    }

    public static void main(String[] args) {
        launch(args);//O launch(args) pede ao JavaFX que prepare tudo e depois chame o método start.
    }
    /**
     * main() → launch() → JavaFX cria a janela → chama start(stage)
       → monta Label + StackPane + Scene → show() → janela visível
     */
}
