package lp.JavaFxClient.service;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.StringJoiner;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import lp.JavaFxClient.dto.AnuncioDTO;
import lp.JavaFxClient.dto.ChatDTO;
import lp.JavaFxClient.dto.DadosUtilizadorDTO;
import lp.JavaFxClient.dto.DenunciaDTO;
import lp.JavaFxClient.dto.Estado;
import lp.JavaFxClient.dto.EstatisticaDTO;
import lp.JavaFxClient.dto.LoginDTO;
import lp.JavaFxClient.dto.MensagemDTO;
import lp.JavaFxClient.dto.NovaDenunciaDTO;
import lp.JavaFxClient.dto.NovaMensagemDTO;
import lp.JavaFxClient.dto.NovoAnuncioDTO;
import lp.JavaFxClient.dto.UtilizadorDTO;

public final class ApiService {
    private static final String UTILIZADORES = "/api/utilizadores";
    private static final String ANUNCIOS = "/api/anuncios";
    private static final String CHATS = "/api/chats";
    private static final String DENUNCIAS = "/api/denuncias";
    private static final Duration TEMPO_LIMITE = Duration.ofSeconds(8);

    private final String baseUrl;
    private final HttpClient cliente = HttpClient.newBuilder().connectTimeout(TEMPO_LIMITE).build();
    private final ObjectMapper json = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    public ApiService(String baseUrl) {
        URI uri = URI.create(baseUrl.strip());
        if ((!"http".equalsIgnoreCase(uri.getScheme()) && !"https".equalsIgnoreCase(uri.getScheme()))
                || uri.getHost() == null || uri.getRawQuery() != null
                || uri.getRawFragment() != null || uri.getRawUserInfo() != null) {
            throw new IllegalArgumentException("Indique uma URL HTTP ou HTTPS válida para a API.");
        }
        this.baseUrl = uri.toString().replaceAll("/+$", "");
    }

    public UtilizadorDTO entrar(LoginDTO dados) throws IOException, InterruptedException {
        return ler(pedir("POST", UTILIZADORES + "/login", dados, 200), UtilizadorDTO.class);
    }

    public UtilizadorDTO registar(DadosUtilizadorDTO dados) throws IOException, InterruptedException {
        return ler(pedir("POST", UTILIZADORES, dados, 201), UtilizadorDTO.class);
    }

    public UtilizadorDTO utilizador(int id) throws IOException, InterruptedException {
        return obter(UTILIZADORES + "/" + id, UtilizadorDTO.class);
    }

    public UtilizadorDTO editarPerfil(int id, DadosUtilizadorDTO dados) throws IOException, InterruptedException {
        return ler(pedir("PUT", UTILIZADORES + "/" + id, dados, 200), UtilizadorDTO.class);
    }

    public List<UtilizadorDTO> utilizadores() throws IOException, InterruptedException {
        return listar(UTILIZADORES, UtilizadorDTO.class);
    }

    public List<AnuncioDTO> anuncios(String tipo, String categoria, String cor, String titulo)
            throws IOException, InterruptedException {
        return listar(ANUNCIOS + query("tipo", tipo, "categoria", categoria,
                "cor", cor, "titulo", titulo), AnuncioDTO.class);
    }

    public List<AnuncioDTO> meusAnuncios(int id) throws IOException, InterruptedException {
        return listar(ANUNCIOS + "/utilizador/" + id, AnuncioDTO.class);
    }

    public AnuncioDTO anuncio(int id) throws IOException, InterruptedException {
        return obter(ANUNCIOS + "/" + id, AnuncioDTO.class);
    }

    public AnuncioDTO publicar(NovoAnuncioDTO dados) throws IOException, InterruptedException {
        return ler(pedir("POST", ANUNCIOS, dados, 201), AnuncioDTO.class);
    }

    public void apagarAnuncio(int id, int utilizadorId) throws IOException, InterruptedException {
        pedir("DELETE", ANUNCIOS + "/" + id + query("utilizadorId", utilizadorId), null, 204);
    }

    public ChatDTO reivindicar(int anuncioId, int interessadoId) throws IOException, InterruptedException {
        return ler(pedir("POST", CHATS + "/anuncio/" + anuncioId + "/interessado/" + interessadoId,
                null, 201), ChatDTO.class);
    }

    public List<ChatDTO> meusChats(int id) throws IOException, InterruptedException {
        return listar(CHATS + "/utilizador/" + id, ChatDTO.class);
    }

    public ChatDTO chat(int id) throws IOException, InterruptedException {
        return obter(CHATS + "/" + id, ChatDTO.class);
    }

    public List<MensagemDTO> mensagens(int chatId, int utilizadorId) throws IOException, InterruptedException {
        return listar(CHATS + "/" + chatId + "/mensagens" + query("utilizadorId", utilizadorId), MensagemDTO.class);
    }

    public MensagemDTO enviar(int chatId, NovaMensagemDTO mensagem) throws IOException, InterruptedException {
        return ler(pedir("POST", CHATS + "/" + chatId + "/mensagens", mensagem, 201), MensagemDTO.class);
    }

    public DenunciaDTO denunciar(NovaDenunciaDTO dados) throws IOException, InterruptedException {
        return ler(pedir("POST", DENUNCIAS, dados, 201), DenunciaDTO.class);
    }

    public List<DenunciaDTO> denuncias(int gestorId, boolean pendentes) throws IOException, InterruptedException {
        String caminho = pendentes ? DENUNCIAS + "/pendentes" : DENUNCIAS;
        return listar(caminho + query("gestorId", gestorId), DenunciaDTO.class);
    }

    public DenunciaDTO denuncia(int id, int gestorId) throws IOException, InterruptedException {
        return obter(DENUNCIAS + "/" + id + query("gestorId", gestorId), DenunciaDTO.class);
    }

    public List<ChatDTO> chatsParaAnalise(int gestorId) throws IOException, InterruptedException {
        return listar(DENUNCIAS + "/chats-pendentes" + query("gestorId", gestorId), ChatDTO.class);
    }

    public DenunciaDTO resolverDenuncia(int id, int gestorId, Estado estado) throws IOException, InterruptedException {
        return ler(pedir("PATCH", DENUNCIAS + "/" + id + "/resolver"
                + query("gestorId", gestorId, "estado", nome(estado)), null, 200), DenunciaDTO.class);
    }

    public UtilizadorDTO banir(int id, int gestorId) throws IOException, InterruptedException {
        return ler(pedir("PATCH", DENUNCIAS + "/utilizadores/" + id + "/banir"
                + query("gestorId", gestorId), null, 200), UtilizadorDTO.class);
    }

    public EstatisticaDTO estatisticas(int gestorId, LocalDate inicio, LocalDate fim)
            throws IOException, InterruptedException {
        return obter("/api/estatisticas" + query("gestorId", gestorId, "inicio", inicio, "fim", fim),
                EstatisticaDTO.class);
    }

    private <T> T obter(String caminho, Class<T> tipo) throws IOException, InterruptedException {
        return ler(pedir("GET", caminho, null, 200), tipo);
    }

    private <T> List<T> listar(String caminho, Class<T> tipo) throws IOException, InterruptedException {
        String corpo = pedir("GET", caminho, null, 200);
        try {
            List<T> lista = json.readValue(corpo, json.getTypeFactory().constructCollectionType(List.class, tipo));
            if (lista == null || lista.contains(null)) {
                throw new IOException("A API devolveu uma lista inválida.");
            }
            return lista;
        } catch (JsonProcessingException e) {
            throw new IOException("A API devolveu uma lista num formato inesperado.", e);
        }
    }

    private <T> T ler(String corpo, Class<T> tipo) throws IOException {
        try {
            T valor = json.readValue(corpo, tipo);
            if (valor == null) {
                throw new IOException("A API não devolveu os dados esperados.");
            }
            return valor;
        } catch (JsonProcessingException e) {
            throw new IOException("A API devolveu dados num formato inesperado.", e);
        }
    }

    private String pedir(String metodo, String caminho, Object dados, int esperado)
            throws IOException, InterruptedException {
        HttpRequest.Builder pedido = HttpRequest.newBuilder(URI.create(baseUrl + caminho))
                .timeout(TEMPO_LIMITE).header("Accept", "application/json, application/problem+json");
        HttpRequest.BodyPublisher corpo = HttpRequest.BodyPublishers.noBody();
        if (dados != null) {
            pedido.header("Content-Type", "application/json");
            corpo = HttpRequest.BodyPublishers.ofString(json.writeValueAsString(dados));
        }

        HttpResponse<String> resposta;
        try {
            resposta = cliente.send(pedido.method(metodo, corpo).build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (HttpTimeoutException e) {
            throw new IOException("A API demorou demasiado a responder. Atualize os dados antes de repetir.", e);
        } catch (ConnectException e) {
            throw new IOException("Não foi possível ligar à API em " + baseUrl + ". Verifique se a Componente 2 está em execução.", e);
        } catch (IOException e) {
            throw new IOException("Falha na comunicação com a API. Verifique a ligação e atualize os dados.", e);
        }

        if (resposta.statusCode() != esperado) {
            throw erro(resposta.statusCode(), resposta.body());
        }
        return resposta.body();
    }

    private IOException erro(int estado, String corpo) {
        String mensagem = switch (estado) {
            case 400 -> "Verifique os dados introduzidos.";
            case 401 -> "As credenciais não foram aceites.";
            case 403 -> "A API recusou o acesso a esta operação.";
            case 404 -> "O registo já não está disponível ou a URL da API está incorreta.";
            case 409 -> "A operação entrou em conflito com os dados do servidor. Atualize e verifique o registo.";
            default -> "A API não conseguiu concluir a operação.";
        };
        if (estado >= 400 && estado < 500) {
            try {
                JsonNode erro = json.readTree(corpo);
                if (erro != null) {
                    for (String campo : List.of("detail", "message")) {
                        String detalhe = erro.path(campo).asText();
                        if (!detalhe.isBlank()) {
                            mensagem = detalhe;
                            break;
                        }
                    }
                }
            } catch (JsonProcessingException ignored) {
            }
        }
        return new IOException("HTTP " + estado + " · " + mensagem);
    }

    private static String nome(Enum<?> valor) {
        return valor == null ? null : valor.name();
    }

    private static String query(Object... pares) {
        StringJoiner parametros = new StringJoiner("&", "?", "").setEmptyValue("");
        for (int i = 0; i < pares.length; i += 2) {
            Object valor = pares[i + 1];
            if (valor != null && !valor.toString().isBlank()) {
                parametros.add(pares[i] + "=" + URLEncoder.encode(valor.toString(), StandardCharsets.UTF_8));
            }
        }
        return parametros.toString();
    }
}