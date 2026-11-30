package br.ufv.ccf313.projeto.model;

// RESPONSABILIDADE: Otavio
// Esta classe representa o estado do jogador durante uma partida.
// Ela deve ser instanciada no inicio de cada partida e descartada ao fim.
// Ao Game Over, os dados desta classe sao passados para GerenciadorRanking.salvarPartida().
public class Jogador {

    public static final int VIDA_PADRAO = 15;
    public static final int DINHEIRO_PADRAO = 150;

    // Dados de perfil (persistidos em arquivo)
    private String nome;
    private int totalVitorias;
    private int totalDerrotas;
    private int conchasAcumuladas;
    private String tituloPerfil;

    // Quantidade de inimigos que podem chegar ao fim do mapa antes do jogador perder.
    // Cada inimigo que passa desconta 1 de vida (ou o valor do atributo dano do inimigo).
    // Quando vida chegar a 0, o jogo termina com derrota.
    private int vida;

    // Quantidade de dinheiro disponivel para comprar tartarugas ou upgrades.
    // Aumenta quando um inimigo e destruido (valor = recompensa do inimigo).
    // Diminui quando o jogador compra uma tartaruga ou upgrade.
    private int dinheiro;

    // Soma total de XP acumulado durante a partida.
    // Aumenta sempre que um inimigo e destruido (valor = recompensa do inimigo).
    // Este valor e salvo no ranking ao fim da partida.
    private int score;

    // Numero da wave atual em que o jogador se encontra.
    // Comeca em 1 e e incrementado pela logica de ondas (Helena).
    // Este valor e salvo no ranking ao fim da partida.
    private int waveAtual;

    // Construtor simples para nova partida
    public Jogador(String nome) {
        this(nome, VIDA_PADRAO, DINHEIRO_PADRAO);
    }

    // Construtor com vida e dinheiro customizados
    public Jogador(String nome, int vidaInicial, int dinheiroInicial) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do jogador nao pode ser nulo ou vazio.");
        }
        if (vidaInicial < 0) {
            throw new IllegalArgumentException("Vida inicial nao pode ser negativa.");
        }
        if (dinheiroInicial < 0) {
            throw new IllegalArgumentException("Dinheiro inicial nao pode ser negativo.");
        }
        this.nome = nome.trim();
        this.vida = vidaInicial;
        this.dinheiro = dinheiroInicial;
        this.score = 0;
        this.waveAtual = 1;
        this.totalVitorias = 0;
        this.totalDerrotas = 0;
        this.conchasAcumuladas = 0;
        this.tituloPerfil = "Novato";
    }

    // Construtor completo para restaurar estado de partida salva
    public Jogador(String nome, int vidaInicial, int dinheiroInicial, int scoreInicial, int waveAtualInicial) {
        this(nome, vidaInicial, dinheiroInicial);
        if (scoreInicial < 0) {
            throw new IllegalArgumentException("Score nao pode ser negativo.");
        }
        if (waveAtualInicial < 1) {
            throw new IllegalArgumentException("Wave atual nao pode ser menor que 1.");
        }
        this.score = scoreInicial;
        this.waveAtual = waveAtualInicial;
    }

    // Construtor completo usado ao carregar do arquivo
    public Jogador(String nome, int totalVitorias, int totalDerrotas,
                   int conchasAcumuladas, String tituloPerfil) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do jogador nao pode ser nulo ou vazio.");
        }
        this.nome = nome.trim();
        this.totalVitorias = totalVitorias;
        this.totalDerrotas = totalDerrotas;
        this.conchasAcumuladas = conchasAcumuladas;
        this.tituloPerfil = (tituloPerfil != null && !tituloPerfil.trim().isEmpty())
                ? tituloPerfil.trim() : "Novato";
        this.vida = VIDA_PADRAO;
        this.dinheiro = DINHEIRO_PADRAO;
        this.score = 0;
        this.waveAtual = 1;
    }

    // Registra inimigo destruido e adiciona recompensa
    public void registrarInimigoDestruido(int recompensa) {
        if (recompensa > 0) {
            this.score += recompensa;
            this.dinheiro += recompensa;
        }
    }

    // Restaura a vida do jogador para um valor especifico (ex: reinicio de wave ou carregamento)
    public void restaurarVida(int novaVida) {
        if (novaVida < 0) {
            throw new IllegalArgumentException("Vida nao pode ser negativa.");
        }
        this.vida = novaVida;
    }

    // Aplica dano ao jogador
    public void receberDano(int dano) {
        if (dano > 0) {
            this.vida -= dano;
            if (this.vida < 0) {
                this.vida = 0;
            }
        }
    }

    // Gasta dinheiro se tiver saldo suficiente
    public boolean gastarDinheiro(int custo) {
        if (custo < 0) {
            return false;
        }
        if (this.dinheiro >= custo) {
            this.dinheiro -= custo;
            return true;
        }
        return false;
    }

    // Adiciona dinheiro ao jogador
    public void adicionarDinheiro(int quantia) {
        if (quantia > 0) {
            this.dinheiro += quantia;
        }
    }

    // Avanca para a proxima wave
    public void avancarWave() {
        this.waveAtual++;
    }

    // Verifica se o jogador ainda esta vivo
    public boolean estaVivo() {
        return this.vida > 0;
    }

    // Registra vitoria e conchas ganhas no perfil
    public void registrarVitoria(int conchasGanhas) {
        this.totalVitorias++;
        if (conchasGanhas > 0) {
            this.conchasAcumuladas += conchasGanhas;
        }
    }

    // Registra derrota e conchas ganhas no perfil
    public void registrarDerrota(int conchasGanhas) {
        this.totalDerrotas++;
        if (conchasGanhas > 0) {
            this.conchasAcumuladas += conchasGanhas;
        }
    }

    // Reseta dados de partida para novo jogo
    public void iniciarPartida() {
        this.vida = VIDA_PADRAO;
        this.dinheiro = DINHEIRO_PADRAO;
        this.score = 0;
        this.waveAtual = 1;
    }

    // Retorna total de partidas jogadas
    public int getTotalPartidas() {
        return totalVitorias + totalDerrotas;
    }

    // Getters
    public String getNome() { return nome; }
    public int getVida() { return vida; }
    public int getDinheiro() { return dinheiro; }
    public int getScore() { return score; }
    public int getWaveAtual() { return waveAtual; }
    public int getTotalVitorias() { return totalVitorias; }
    public int getTotalDerrotas() { return totalDerrotas; }
    public int getConchasAcumuladas() { return conchasAcumuladas; }
    public String getTituloPerfil() { return tituloPerfil; }

    // Setters (usados pelo UPDATE do CRUD)
    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do jogador nao pode ser nulo ou vazio.");
        }
        this.nome = nome.trim();
    }

    public void setTituloPerfil(String tituloPerfil) {
        this.tituloPerfil = (tituloPerfil != null && !tituloPerfil.trim().isEmpty())
                ? tituloPerfil.trim() : "Novato";
    }

    public void setVida(int vida) {
        if (vida < 0) {
            throw new IllegalArgumentException("Vida nao pode ser negativa.");
        }
        this.vida = vida;
    }

    public void setDinheiro(int dinheiro) {
        if (dinheiro < 0) {
            throw new IllegalArgumentException("Dinheiro nao pode ser negativo.");
        }
        this.dinheiro = dinheiro;
    }

    public void setScore(int score) {
        if (score < 0) {
            throw new IllegalArgumentException("Score nao pode ser negativo.");
        }
        this.score = score;
    }

    public void setWaveAtual(int waveAtual) {
        if (waveAtual < 1) {
            throw new IllegalArgumentException("Wave atual nao pode ser menor que 1.");
        }
        this.waveAtual = waveAtual;
    }

    // Converte para formato de arquivo (nome;vitorias;derrotas;conchas;titulo)
    public String toArquivo() {
        return nome + ";" + totalVitorias + ";" + totalDerrotas + ";"
                + conchasAcumuladas + ";" + tituloPerfil;
    }

    // Cria Jogador a partir de uma linha do arquivo
    public static Jogador fromArquivo(String linha) {
        if (linha == null || linha.trim().isEmpty()) {
            throw new IllegalArgumentException("Linha do arquivo nao pode ser nula ou vazia.");
        }
        String[] partes = linha.split(";");
        if (partes.length < 5) {
            throw new IllegalArgumentException("Formato invalido. Esperado: nome;vitorias;derrotas;conchas;titulo");
        }
        String nome = partes[0];
        int vitorias = Integer.parseInt(partes[1]);
        int derrotas = Integer.parseInt(partes[2]);
        int conchas = Integer.parseInt(partes[3]);
        String titulo = partes[4];
        return new Jogador(nome, vitorias, derrotas, conchas, titulo);
    }

    @Override
    public String toString() {
        return "Jogador: " + nome + " | Vidas: " + vida + " | Conchas: " + dinheiro
                + " | Score: " + score + " | Wave: " + waveAtual
                + " | Titulo: " + tituloPerfil
                + " | Vitorias: " + totalVitorias + " | Derrotas: " + totalDerrotas;
    }
}
