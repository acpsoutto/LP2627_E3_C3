package lp.JavaFxClient.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import lp.JavaFxClient.dto.*;
import lp.JavaFxClient.service.ApiService;

public class PrincipalController {

	
	    @FXML 
	    private Label identidade;
	    @FXML 
	    private TabPane separadores;
	    @FXML 
	    private Tab anuncios, conversas, denuncias, analise, utilizadores, estatisticas;
	    @FXML 
	    private AnunciosController listaController;
	    @FXML 
	    private ConversaController chatsController, sinalizadosController;
	    @FXML 
	    private PerfilController perfilController;
	    @FXML 
	    private DenunciaController reportesController;
	    @FXML 
	    private UtilizadoresController contasController;
	    @FXML 
	    private EstatisticasController dadosController;
	    private Runnable terminar;

	    public void configurar(ApiService api, UtilizadorDTO conta, Runnable terminar) {
	        this.terminar = terminar;
	        int id = conta.id();
	        perfilController.configurar(api, conta, u -> identidade.setText(u.nome() + " · " + u.tipo()));
	        chatsController.configurar(api, id, false);
	        listaController.configurar(api, id, chat -> {
	            chatsController.selecionarAoAtualizar(chat.id());
	            separadores.getSelectionModel().select(conversas);
	        });
	        if (conta.tipo() == TipoUtilizador.GESTOR) {
	            reportesController.configurar(api, id);
	            sinalizadosController.configurar(api, id, true);
	            contasController.configurar(api, id);
	            dadosController.configurar(api, id);
	        } else {
	            separadores.getTabs().removeAll(denuncias, analise, utilizadores, estatisticas);
	        }
	        separadores.getSelectionModel().selectedItemProperty().addListener((o, anterior, atual) -> {
	            if (atual == anuncios) listaController.onAtualizar();
	            if (atual == conversas) chatsController.onAtualizar();
	            if (atual == denuncias) reportesController.onAtualizar();
	            if (atual == analise) sinalizadosController.onAtualizar();
	            if (atual == utilizadores) contasController.onAtualizar();
	            if (atual == estatisticas) dadosController.onAtualizar();
	        });
	        listaController.onAtualizar();
	    }

	    @FXML 
	    private void onSair() {
	        terminar.run();
	    }
	}

