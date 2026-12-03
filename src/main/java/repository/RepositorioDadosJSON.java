package repository;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.EmpresaContratante;
import model.Operador;
import model.PostoTrabalho;

public class RepositorioDadosJSON {
    private static final String[] ENTIDADES = {
        "operadores", "empresas", "postos", "colaboradores", "alocacoes", "ocorrencias"
    };

    private final Path diretorioDados;
    private final Path arquivoLock;
    private final Gson gson;
    private List<Operador> operadores;
    private List<EmpresaContratante> empresas;
    private List<PostoTrabalho> postos;
    private boolean lockAdquirido;

    public RepositorioDadosJSON() {
        this(Paths.get("dados"));
    }

    public RepositorioDadosJSON(Path diretorioDados) {
        this.diretorioDados = diretorioDados;
        this.arquivoLock = diretorioDados.resolve(".lock");
        this.operadores = new ArrayList<>();
        this.empresas = new ArrayList<>();
        this.postos = new ArrayList<>();
        this.lockAdquirido = false;
        this.gson = criarGson();
        garantirDiretorioDados();
    }

    private Gson criarGson() {
        return new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class, new TypeAdapter<LocalDate>() {
                    @Override
                    public void write(JsonWriter out, LocalDate value) throws IOException {
                        if (value == null) out.nullValue();
                        else out.value(value.toString());
                    }

                    @Override
                    public LocalDate read(JsonReader in) throws IOException {
                        if (in.peek() == JsonToken.NULL) {
                            in.nextNull();
                            return null;
                        }
                        return LocalDate.parse(in.nextString());
                    }
                })
                .registerTypeAdapter(LocalDateTime.class, new TypeAdapter<LocalDateTime>() {
                    @Override
                    public void write(JsonWriter out, LocalDateTime value) throws IOException {
                        if (value == null) out.nullValue();
                        else out.value(value.toString());
                    }

                    @Override
                    public LocalDateTime read(JsonReader in) throws IOException {
                        if (in.peek() == JsonToken.NULL) {
                            in.nextNull();
                            return null;
                        }
                        return LocalDateTime.parse(in.nextString());
                    }
                })
                .create();
    }

    private void garantirDiretorioDados() {
        try {
            Files.createDirectories(diretorioDados);
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível criar o diretório de dados: " + diretorioDados, e);
        }
    }

    public boolean adquirirLockInstancia() {
        garantirDiretorioDados();
        try {
            String info = "PID=" + ManagementFactory.getRuntimeMXBean().getName()
                    + " | INICIO=" + LocalDateTime.now();
            Files.writeString(arquivoLock, info, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
            lockAdquirido = true;
            Runtime.getRuntime().addShutdownHook(new Thread(this::liberarLockInstancia));
            return true;
        } catch (FileAlreadyExistsException e) {
            return false;
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao criar arquivo de bloqueio da instância.", e);
        }
    }

    public void forcarLiberacaoLock() {
        try {
            Files.deleteIfExists(arquivoLock);
            lockAdquirido = false;
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível remover o arquivo de bloqueio.", e);
        }
    }

    public void liberarLockInstancia() {
        if (lockAdquirido) {
            try {
                Files.deleteIfExists(arquivoLock);
                lockAdquirido = false;
            } catch (IOException ignored) {
            }
        }
    }

    public boolean restaurarBackupSeCorrompido() {
        garantirDiretorioDados();
        boolean algumRestaurado = false;
        for (String entidade : ENTIDADES) {
            Path principal = diretorioDados.resolve(entidade + ".json");
            Path backup = diretorioDados.resolve(entidade + ".json.bak");

            boolean principalOk = isArquivoJsonValido(principal);
            if (!principalOk && isArquivoJsonValido(backup)) {
                try {
                    Files.copy(backup, principal, StandardCopyOption.REPLACE_EXISTING);
                    algumRestaurado = true;
                } catch (IOException e) {
                    throw new IllegalStateException("Falha ao restaurar backup de " + entidade, e);
                }
            }
        }
        return algumRestaurado;
    }

    private boolean isArquivoJsonValido(Path arquivo) {
        if (!Files.exists(arquivo)) {
            return false;
        }
        try {
            String conteudo = Files.readString(arquivo, StandardCharsets.UTF_8);
            if (conteudo == null || conteudo.trim().isEmpty()) {
                return false;
            }
            JsonParser.parseString(conteudo);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void carregarTodosDados() {
        garantirDiretorioDados();
        this.operadores = carregarLista("operadores", new TypeToken<ArrayList<Operador>>() {}.getType());
        this.empresas = carregarLista("empresas", new TypeToken<ArrayList<EmpresaContratante>>() {}.getType());
        this.postos = carregarLista("postos", new TypeToken<ArrayList<PostoTrabalho>>() {}.getType());
    }

    private <T> List<T> carregarLista(String entidade, Type tipoLista) {
        Path arquivo = diretorioDados.resolve(entidade + ".json");
        if (Files.exists(arquivo)) {
            try {
                String json = Files.readString(arquivo, StandardCharsets.UTF_8);
                List<T> carregados = gson.fromJson(json, tipoLista);
                return (carregados != null) ? carregados : new ArrayList<>();
            } catch (Exception e) {
                return new ArrayList<>();
            }
        }
        return new ArrayList<>();
    }

    public void criarBackup() {
        for (String entidade : ENTIDADES) {
            criarBackup(entidade);
        }
    }

    public void criarBackup(String entidade) {
        Path principal = diretorioDados.resolve(entidade + ".json");
        Path backup = diretorioDados.resolve(entidade + ".json.bak");
        if (isArquivoJsonValido(principal)) {
            try {
                Files.copy(principal, backup, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                throw new IllegalStateException("Erro ao criar cópia de segurança para " + entidade, e);
            }
        }
    }

    public void salvarAtomicamente(String entidade, Object dados) {
        garantirDiretorioDados();
        Path principal = diretorioDados.resolve(entidade + ".json");
        Path temporario = diretorioDados.resolve(entidade + ".json.tmp");

        try {
            criarBackup(entidade);

            String json = gson.toJson(dados);
            Files.writeString(temporario, json, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            if (!isArquivoJsonValido(temporario)) {
                Files.deleteIfExists(temporario);
                throw new IllegalStateException("Falha na validação do arquivo temporário de " + entidade);
            }

            try {
                Files.move(temporario, principal,
                        StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException ex) {
                Files.move(temporario, principal, StandardCopyOption.REPLACE_EXISTING);
            }

            if (!Files.exists(diretorioDados.resolve(entidade + ".json.bak"))) {
                criarBackup(entidade);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao persistir dados de " + entidade, e);
        }
    }

    // --- Operadores ---
    public int contarOperadores() {
        return operadores.size();
    }

    public List<Operador> listarOperadores() {
        return new ArrayList<>(operadores);
    }

    public Operador buscarOperadorPorLogin(String login) {
        if (login == null) return null;
        String loginBuscado = login.trim();
        for (Operador op : operadores) {
            if (op.getLogin().equalsIgnoreCase(loginBuscado)) {
                return op;
            }
        }
        return null;
    }

    public void salvarListaOperadores(List<Operador> novaLista) {
        this.operadores = new ArrayList<>(novaLista);
        salvarAtomicamente("operadores", this.operadores);
    }

    // --- Empresas ---
    public List<EmpresaContratante> listarEmpresas() {
        return new ArrayList<>(empresas);
    }

    public void salvarListaEmpresas(List<EmpresaContratante> novaLista) {
        this.empresas = new ArrayList<>(novaLista);
        salvarAtomicamente("empresas", this.empresas);
    }

    // --- Postos de Trabalho ---
    public List<PostoTrabalho> listarTodosPostos() {
        return new ArrayList<>(postos);
    }

    public PostoTrabalho buscarPostoPorId(int id) {
        for (PostoTrabalho p : postos) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    public void salvarListaPostos(List<PostoTrabalho> novaLista) {
        this.postos = new ArrayList<>(novaLista);
        salvarAtomicamente("postos", this.postos);
    }

    public boolean possuiAlocacaoAtivaNoPosto(int idPosto) {
        PostoTrabalho posto = buscarPostoPorId(idPosto);
        if (posto != null && posto.calcularVagasOcupadas() > 0) {
            return true;
        }
        Path arqAlocacoes = diretorioDados.resolve("alocacoes.json");
        if (!isArquivoJsonValido(arqAlocacoes)) {
            return false;
        }
        try {
            JsonArray array = JsonParser.parseString(Files.readString(arqAlocacoes, StandardCharsets.UTF_8)).getAsJsonArray();
            for (JsonElement elem : array) {
                JsonObject obj = elem.getAsJsonObject();
                String situacao = obj.has("situacao") ? obj.get("situacao").getAsString() : "";
                int postoId = -1;
                if (obj.has("idPosto")) {
                    postoId = obj.get("idPosto").getAsInt();
                } else if (obj.has("posto") && obj.get("posto").isJsonObject()) {
                    postoId = obj.getAsJsonObject("posto").get("id").getAsInt();
                }
                if (postoId == idPosto && "ATIVA".equalsIgnoreCase(situacao)) {
                    return true;
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    public boolean possuiOcorrenciaAbertaNoPosto(int idPosto) {
        Path arqOcorrencias = diretorioDados.resolve("ocorrencias.json");
        if (!isArquivoJsonValido(arqOcorrencias)) {
            return false;
        }
        try {
            JsonArray array = JsonParser.parseString(Files.readString(arqOcorrencias, StandardCharsets.UTF_8)).getAsJsonArray();
            for (JsonElement elem : array) {
                JsonObject obj = elem.getAsJsonObject();
                String situacao = obj.has("situacao") ? obj.get("situacao").getAsString() : "";
                int postoId = -1;
                if (obj.has("idPosto")) {
                    postoId = obj.get("idPosto").getAsInt();
                } else if (obj.has("posto") && obj.get("posto").isJsonObject()) {
                    postoId = obj.getAsJsonObject("posto").get("id").getAsInt();
                }
                if (postoId == idPosto && "ABERTA".equalsIgnoreCase(situacao)) {
                    return true;
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    public Path getDiretorioDados() {
        return diretorioDados;
    }
}