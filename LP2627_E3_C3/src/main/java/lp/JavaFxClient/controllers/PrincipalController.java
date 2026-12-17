package lp.JavaFxClient.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import lp.JavaFxClient.dto.*;
import lp.JavaFxClient.service.ApiService;

public class PrincipalController {

	
	    @FXML 
	    private Label identidade;
	    @FXML 
	    private Label tipoConta;
	    @FXML 
	    private TabPane separadores;
	    @FXML 
	    private Tab anunciosTab, conversasTab, denunciasTab, analiseTab, utilizadoresTab, estatisticasTab;
	    @FXML 
	    private AnunciosController anunciosController;
	    @FXML 
	    private ConversaController conversasController, analiseController;
	    @FXML 
	    private PerfilController perfilController;
	    @FXML 
	    private DenunciaController denunciasController;
	    @FXML 
	    private UtilizadoresController utilizadoresController;
	    @FXML 
	    private EstatisticasController estatisticasController;
	    private Runnable terminar;

	    public void configurar(ApiService api, UtilizadorDTO conta, Runnable terminar) {
	        this.terminar = terminar;
	        int id = conta.id();
	        perfilController.configurar(api, conta, u -> identidade.setText(u.nome() + " · " + u.tipo()));
	        conversasController.configurar(api, id, false);
	        anunciosController.configurar(api, id, chat -> {
	        	conversasController.selecionarAoAtualizar(chat.id());
	            separadores.getSelectionModel().select(conversasTab);
	        });
	        if (conta.tipo() == TipoUtilizador.GESTOR) {
	        	denunciasController.configurar(api, id);
	        	analiseController.configurar(api, id, true);
	        	utilizadoresController.configurar(api, id);
	        	estatisticasController.configurar(api, id);
	        } else {
	            separadores.getTabs().removeAll(denunciasTab, analiseTab, utilizadoresTab, estatisticasTab);
	        }
	        separadores.getSelectionModel().selectedItemProperty().addListener((o, anterior, atual) -> {
	        	  if (atual == anunciosTab) anunciosController.onAtualizar();
	              if (atual == conversasTab) conversasController.onAtualizar();
	              if (atual == denunciasTab) denunciasController.onAtualizar();
	              if (atual == analiseTab) analiseController.onAtualizar();
	              if (atual == utilizadoresTab) utilizadoresController.onAtualizar();
	              if (atual == estatisticasTab) estatisticasController.onAtualizar();
	        });
	        anunciosController.onAtualizar();
	    }
	    
	    public void atualizarIdentidade(UtilizadorDTO conta) {
	        identidade.setText(conta.nome());
	        tipoConta.setText(conta.tipo().toString());
	    }

	    @FXML 
	    private void onSair() {
	        terminar.run();
	    }
	}

