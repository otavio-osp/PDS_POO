package br.ufv.ccf313.projeto.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Modelo de Dados para representacao de Partida Salva (Save Game).
 * Armazena as informacoes do estado do jogador e do progresso da wave.
 *
 * @author Pedro Mendes Gonzaga
 */
public class DadosPartida {

    private static final DateTimeFormatter FORMATADOR_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private String nomeSlot;
    private String nomeJogador;
    private int vida;
    private int dinheiro;
    private int score;
    private int waveAtual;
    private String dataSalvamento;
    private java.util.List<DadosTorre> torres = new java.util.ArrayList<>();

    /**
     * Representa os dados essenciais de uma tartaruga posicionada no tabuleiro.
     */
    public static class DadosTorre {
        private String tipo;
        private int linha;
        private int coluna;
        private int nivel;

        public DadosTorre(String tipo, int linha, int coluna, int nivel) {
            this.tipo = tipo;
            this.linha = linha;
            this.coluna = coluna;
            this.nivel = Math.max(1, nivel);
        }

        public String toLinha() {
            return "TORRE;" + tipo + ";" + linha + ";" + coluna + ";" + nivel;
        }

        public static DadosTorre fromLinha(String linhaStr) {
            if (linhaStr == null || !linhaStr.startsWith("TORRE;")) {
                throw new IllegalArgumentException("Linha de torre invalida: " + linhaStr);
            }
            String[] partes = linhaStr.split(";");
            if (partes.length < 5) {
                throw new IllegalArgumentException("Formato de torre incompleto: " + linhaStr);
            }
            return new DadosTorre(partes[1].trim(),
                    Integer.parseInt(partes[2].trim()),
                    Integer.parseInt(partes[3].trim()),
                    Integer.parseInt(partes[4].trim()));
        }

        public br.ufv.ccf313.projeto.model.tartaruga.TorreTartaruga instanciar() {
            br.ufv.ccf313.projeto.model.tartaruga.TorreTartaruga t;
            if ("TartarugaDePente".equalsIgnoreCase(tipo)) {
                t = new br.ufv.ccf313.projeto.model.tartaruga.TartarugaDePente(coluna, linha);
            } else if ("TartarugaDeCouro".equalsIgnoreCase(tipo)) {
                t = new br.ufv.ccf313.projeto.model.tartaruga.TartarugaDeCouro(coluna, linha);
            } else {
                t = new br.ufv.ccf313.projeto.model.tartaruga.TartarugaVerde(coluna, linha);
            }

            for (int i = 1; i < nivel && t.podeEvoluir(); i++) {
                t.evoluir();
            }
            return t;
        }

        public String getTipo() { return tipo; }
        public int getLinha() { return linha; }
        public int getColuna() { return coluna; }
        public int getNivel() { return nivel; }
    }

    /**
     * Construtor a partir do identificador do slot e da instancia atual de Jogador.
     *
     * @param nomeSlot Nome ou identificador do slot de save.
     * @param jogador Instancia do jogador contendo o estado atual da partida.
     */
    public DadosPartida(String nomeSlot, Jogador jogador) {
        if (nomeSlot == null || nomeSlot.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do slot de salvamento nao pode ser nulo ou vazio.");
        }
        if (jogador == null) {
            throw new IllegalArgumentException("O jogador nao pode ser nulo para gerar o save.");
        }

        this.nomeSlot = nomeSlot.trim();
        this.nomeJogador = jogador.getNome();
        this.vida = jogador.getVida();
        this.dinheiro = jogador.getDinheiro();
        this.score = jogador.getScore();
        this.waveAtual = jogador.getWaveAtual();
        this.dataSalvamento = LocalDateTime.now().format(FORMATADOR_DATA);
    }

    /**
     * Construtor completo com data explicita (usado ao ler arquivo salvo).
     */
    public DadosPartida(String nomeSlot, String nomeJogador, int vida, int dinheiro,
                        int score, int waveAtual, String dataSalvamento) {
        if (nomeSlot == null || nomeSlot.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do slot nao pode ser nulo ou vazio.");
        }
        if (nomeJogador == null || nomeJogador.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do jogador nao pode ser nulo ou vazio.");
        }
        if (vida < 0) {
            throw new IllegalArgumentException("A vida nao pode ser negativa.");
        }
        if (dinheiro < 0) {
            throw new IllegalArgumentException("O dinheiro nao pode ser negativo.");
        }
        if (score < 0) {
            throw new IllegalArgumentException("O score nao pode ser negativo.");
        }
        if (waveAtual < 1) {
            throw new IllegalArgumentException("A wave atual nao pode ser menor que 1.");
        }

        this.nomeSlot = nomeSlot.trim();
        this.nomeJogador = nomeJogador.trim();
        this.vida = vida;
        this.dinheiro = dinheiro;
        this.score = score;
        this.waveAtual = waveAtual;
        this.dataSalvamento = (dataSalvamento != null && !dataSalvamento.trim().isEmpty())
                ? dataSalvamento.trim()
                : LocalDateTime.now().format(FORMATADOR_DATA);
    }

    /**
     * Construtor de conveniencia que gera a data de salvamento automaticamente.
     */
    public DadosPartida(String nomeSlot, String nomeJogador, int vida, int dinheiro, int score, int waveAtual) {
        this(nomeSlot, nomeJogador, vida, dinheiro, score, waveAtual, null);
    }

    /**
     * Restaura uma instancia valida de Jogador contendo os dados salvos.
     *
     * @return Instancia reconstituida de Jogador.
     */
    public Jogador restaurarJogador() {
        return new Jogador(this.nomeJogador, this.vida, this.dinheiro, this.score, this.waveAtual);
    }

    /**
     * Serializa o objeto para uma linha de texto separada por ponto e virgula.
     * Formato: nomeSlot;nomeJogador;vida;dinheiro;score;waveAtual;dataSalvamento
     *
     * @return Linha formatada para persistencia.
     */
    public String toLinhaArquivo() {
        return nomeSlot + ";"
                + nomeJogador + ";"
                + vida + ";"
                + dinheiro + ";"
                + score + ";"
                + waveAtual + ";"
                + dataSalvamento;
    }

    /**
     * Deserializa uma linha de texto em uma instancia de DadosPartida.
     *
     * @param linha Linha lida do arquivo de save.
     * @return Instancia preenchida de DadosPartida.
     */
    public static DadosPartida fromLinhaArquivo(String linha) {
        if (linha == null || linha.trim().isEmpty()) {
            throw new IllegalArgumentException("Linha de save nao pode ser nula ou vazia.");
        }

        String[] partes = linha.split(";");
        if (partes.length < 7) {
            throw new IllegalArgumentException(
                    "Formato invalido de save. Esperado: nomeSlot;nomeJogador;vida;dinheiro;score;waveAtual;dataSalvamento");
        }

        String slot = partes[0].trim();
        String jogador = partes[1].trim();
        int vidaSalva = Integer.parseInt(partes[2].trim());
        int dinheiroSalvo = Integer.parseInt(partes[3].trim());
        int scoreSalvo = Integer.parseInt(partes[4].trim());
        int waveSalva = Integer.parseInt(partes[5].trim());
        String data = partes[6].trim();

        return new DadosPartida(slot, jogador, vidaSalva, dinheiroSalvo, scoreSalvo, waveSalva, data);
    }

    // Getters
    public String getNomeSlot() { return nomeSlot; }
    public String getNomeJogador() { return nomeJogador; }
    public int getVida() { return vida; }
    public int getDinheiro() { return dinheiro; }
    public int getScore() { return score; }
    public int getWaveAtual() { return waveAtual; }
    public String getDataSalvamento() { return dataSalvamento; }

    // Setters
    public void setNomeSlot(String nomeSlot) {
        if (nomeSlot == null || nomeSlot.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do slot nao pode ser nulo ou vazio.");
        }
        this.nomeSlot = nomeSlot.trim();
    }

    public void setNomeJogador(String nomeJogador) {
        if (nomeJogador == null || nomeJogador.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do jogador nao pode ser nulo ou vazio.");
        }
        this.nomeJogador = nomeJogador.trim();
    }

    public void setVida(int vida) {
        if (vida < 0) {
            throw new IllegalArgumentException("A vida nao pode ser negativa.");
        }
        this.vida = vida;
    }

    public void setDinheiro(int dinheiro) {
        if (dinheiro < 0) {
            throw new IllegalArgumentException("O dinheiro nao pode ser negativo.");
        }
        this.dinheiro = dinheiro;
    }

    public void setScore(int score) {
        if (score < 0) {
            throw new IllegalArgumentException("O score nao pode ser negativo.");
        }
        this.score = score;
    }

    public void setWaveAtual(int waveAtual) {
        if (waveAtual < 1) {
            throw new IllegalArgumentException("A wave atual nao pode ser menor que 1.");
        }
        this.waveAtual = waveAtual;
    }

    public void setDataSalvamento(String dataSalvamento) {
        this.dataSalvamento = dataSalvamento;
    }

    public java.util.List<DadosTorre> getTorres() {
        return torres;
    }

    public void adicionarTorre(DadosTorre torre) {
        if (torre != null) {
            this.torres.add(torre);
        }
    }

    /**
     * Mapeia todas as tartarugas atualmente no tabuleiro para o save game.
     */
    public void extrairTorresDoMapa(br.ufv.ccf313.projeto.model.mapa.Mapa mapa) {
        this.torres.clear();
        if (mapa == null) return;

        for (br.ufv.ccf313.projeto.model.mapa.Celula c : mapa.getCelulasComTartaruga()) {
            br.ufv.ccf313.projeto.model.tartaruga.TorreTartaruga t = c.getTartaruga();
            if (t != null) {
                this.torres.add(new DadosTorre(t.getClass().getSimpleName(), c.getLinha(), c.getColuna(), t.getNivel()));
            }
        }
    }

    /**
     * Recria e posiciona todas as tartarugas salvas dentro da instancia do Mapa.
     */
    public void restaurarTorresNoMapa(br.ufv.ccf313.projeto.model.mapa.Mapa mapa) {
        if (mapa == null || this.torres == null) return;

        for (DadosTorre dt : this.torres) {
            br.ufv.ccf313.projeto.model.tartaruga.TorreTartaruga t = dt.instanciar();
            mapa.colocarTartaruga(dt.getLinha(), dt.getColuna(), t);
        }
    }

    @Override
    public String toString() {
        return "[" + nomeSlot + "] " + nomeJogador + " | Wave: " + waveAtual
                + " | Vidas: " + vida + " | Conchas: " + dinheiro
                + " | Score: " + score + " (" + dataSalvamento + ")";
    }
}
