	package lp.JavaFxClient.controllers;
	
	import javafx.fxml.FXML;
	import javafx.scene.control.*;
	import lp.JavaFxClient.dto.*;
	import lp.JavaFxClient.service.ApiService;
	
	/**
	 * Controlador principal da aplicação JavaFX. Coordena os subcontroladores das várias secções,
	 * gere os separadores visíveis conforme o perfil do utilizador ({@link TipoUtilizador#GESTOR} ou utilizador normal),
	 * atualiza automaticamente os dados ao trocar de separador e trata a saída da sessão.
	 */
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
	
		    /**
		     * Configura os subcontroladores com a API e a conta ativa, ajusta os separadores disponíveis
		     * consoante o tipo de conta, regista a atualização automática ao mudar de separador e inicia
		     * o carregamento dos anúncios.
		     * @param api serviço de comunicação com a API remota
		     * @param conta dados da conta do utilizador autenticado
		     * @param terminar ação a invocar quando o utilizador sai da aplicação/sessão
		     */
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
		    
		    /**
		     * Atualiza as etiquetas de identificação e de tipo de conta com os dados fornecidos.
		     * @param conta dados atualizados do utilizador
		     */
		    public void atualizarIdentidade(UtilizadorDTO conta) {
		        identidade.setText(conta.nome());
		        tipoConta.setText(conta.tipo().toString());
		    }
	
		    /**
		     * Trata a ação de saída executando a callback {@link #terminar} configurada.
		     */
		    @FXML 
		    private void onSair() {
		        terminar.run();
		    }
		}

