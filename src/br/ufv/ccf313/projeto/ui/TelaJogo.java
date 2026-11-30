package br.ufv.ccf313.projeto.ui;

import br.ufv.ccf313.projeto.exception.PosicaoInvalidaException;
import br.ufv.ccf313.projeto.exception.WaveInvalidaException;
import br.ufv.ccf313.projeto.model.DadosPartida;
import br.ufv.ccf313.projeto.model.Jogador;
import br.ufv.ccf313.projeto.model.inimigo.InimigoLixo;
import br.ufv.ccf313.projeto.model.inimigo.LixoGarrafa;
import br.ufv.ccf313.projeto.model.inimigo.LixoPlastico;
import br.ufv.ccf313.projeto.model.inimigo.LixoRede;
import br.ufv.ccf313.projeto.model.mapa.Celula;
import br.ufv.ccf313.projeto.model.mapa.Mapa;
import br.ufv.ccf313.projeto.model.tartaruga.TartarugaDeCouro;
import br.ufv.ccf313.projeto.model.tartaruga.TartarugaDePente;
import br.ufv.ccf313.projeto.model.tartaruga.TartarugaVerde;
import br.ufv.ccf313.projeto.model.tartaruga.TorreTartaruga;
import br.ufv.ccf313.projeto.service.GerenciadorRanking;
import br.ufv.ccf313.projeto.service.GerenciadorOndas;
import br.ufv.ccf313.projeto.service.GerenciadorCombate;
import br.ufv.ccf313.projeto.service.GerenciadorSaveGame;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;

public class TelaJogo extends JFrame {

    private static final int TAM_CELULA = 64;
    private static final int DURACAO_TURNO_MS = 1000;

    private Mapa mapa;
    private Jogador jogador;
    private JLabel labelVida;
    private JLabel labelDinheiro;
    private JLabel labelWave;
    private PainelTabuleiro painelTabuleiro;

    // Servicos oficiais do grupo
    private GerenciadorOndas gerenciadorOndas;
    private GerenciadorCombate gerenciadorCombate;
    private int vidaAntesDaWave;

    // Estruturas da partida
    private Queue<InimigoLixo> filaSpawn;
    private List<InimigoLixo> inimigosAtivos;
    private Map<InimigoLixo, Double> progressoCaminhoAnterior; // Indice exato no caminho antes do turno
    private Map<InimigoLixo, Double> progressoCaminhoAtual;    // Indice exato no caminho ao fim do turno
    private Map<InimigoLixo, Integer> contadorPassosRede;      // Controla meio-passo continuo do LixoRede
    private Map<Celula, String> direcaoTartaruga;
    private Map<Celula, Double> inclinacaoAtaque;

    private Timer timerLogica;
    private Timer timerAnimacao;
    private long inicioTurnoMs;
    private long tempoPausadoMs = 0;
    private int contadorTicks = 0;
    private boolean rankingRegistrado = false;

    // Imagens do mapa e telas auxiliares
    private Image imgFundoMapa;
    private Image imgAvisoConchas;
    private Image imgConstruirDefesa;
    private Image imgUpgradeTartaruga;
    private Image imgDerrota;
    private Image imgVitoriaOnda;
    private Image imgVitoriaTodas;

    // Sprites dos lixos (normal e vermelho)
    private Image imgPlastico, imgPlasticoVermelha;
    private Image imgGarrafa, imgGarrafaVermelha;
    private Image imgRede, imgRedeVermelha;

    // Sprites direcionais das tartarugas
    private Map<String, Image> spritesTartarugas;

    public TelaJogo(Mapa mapa, Jogador jogador) {
        this.mapa = mapa;
        this.jogador = jogador;
        this.gerenciadorOndas = new GerenciadorOndas();
        if (jogador.getWaveAtual() > 1) {
            try {
                this.gerenciadorOndas.setWaveAtual(jogador.getWaveAtual());
            } catch (WaveInvalidaException e) {
                System.err.println("Aviso ao definir wave salva: " + e.getMessage());
            }
        }
        this.gerenciadorCombate = new GerenciadorCombate();
        this.filaSpawn = new LinkedList<>();
        this.inimigosAtivos = new ArrayList<>();
        this.progressoCaminhoAnterior = new HashMap<>();
        this.progressoCaminhoAtual = new HashMap<>();
        this.contadorPassosRede = new HashMap<>();
        this.direcaoTartaruga = new HashMap<>();
        this.inclinacaoAtaque = new HashMap<>();
        this.spritesTartarugas = new HashMap<>();

        carregarSprites();
        configurarJanela();
        criarHUD();
        criarTabuleiro();

        // Inicializa a orientacao de qualquer tartaruga ja posicionada no tabuleiro (ex: vinda de save)
        for (Celula c : mapa.getCelulasComTartaruga()) {
            direcaoTartaruga.put(c, "south");
        }

        carregarWaveAtual();
        iniciarLoops();
    }

    private void carregarSprites() {
        String base = "/br/ufv/ccf313/projeto/resource/imagens/";

        imgFundoMapa = carregarImagem(base + "mapa/mapa_fundo_ofc.png");
        if (imgFundoMapa == null) {
            imgFundoMapa = carregarImagem(base + "mapa/mapa_fundo_ofc.jpg");
        }

        imgAvisoConchas = carregarImagem(base + "telas_auxiliares/tela_conchas_insuficientes.png");
        imgConstruirDefesa = carregarImagem(base + "telas_auxiliares/tela_construir_defesa.png");
        imgUpgradeTartaruga = carregarImagem(base + "telas_auxiliares/tela_upgrade_tartaruga.png");
        imgDerrota = carregarImagem(base + "telas_auxiliares/tela_derrota.png");
        imgVitoriaOnda = carregarImagem(base + "telas_auxiliares/tela_vitoria.png");
        imgVitoriaTodas = carregarImagem(base + "telas_auxiliares/tela_vitoria_todas_waves.png");

        imgPlastico = carregarImagem(base + "lixos/lixo_sacola_plastica_24x24.png");
        imgPlasticoVermelha = carregarImagem(base + "lixos/lixo_sacola_plastica_24x24_vermelha.png");

        imgGarrafa = carregarImagem(base + "lixos/lixo_garrafa_plastica_24x24.png");
        imgGarrafaVermelha = carregarImagem(base + "lixos/lixo_garrafa_plastica_24x24_vermelha.png");

        imgRede = carregarImagem(base + "lixos/lixo_rede_pesca_24x24.png");
        imgRedeVermelha = carregarImagem(base + "lixos/lixo_rede_pesca_24x24_vermelha.png");

        String[] dirs = {"north", "south", "east", "west"};
        for (String d : dirs) {
            spritesTartarugas.put("TartarugaVerde_" + d,
                    carregarImagem(base + "tartarugas/tartaruga_verde/tartaruga_verde_" + d + ".png"));
            spritesTartarugas.put("TartarugaDePente_" + d,
                    carregarImagem(base + "tartarugas/tartaruga_de_pente/tartaruga_de_pente_" + d + ".png"));
            spritesTartarugas.put("TartarugaDeCouro_" + d,
                    carregarImagem(base + "tartarugas/tartaruga_de_couro/tartaruga_de_couro_" + d + ".png"));
        }
    }

    private Image carregarImagem(String caminho) {
        URL url = getClass().getResource(caminho);
        return (url != null) ? new ImageIcon(url).getImage() : null;
    }

    private void configurarJanela() {
        setTitle("Turtle Defence - Partida");
        setSize(Mapa.COLUNAS_PADRAO * TAM_CELULA + 20, Mapa.LINHAS_PADRAO * TAM_CELULA + 95);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    private void criarHUD() {
        JPanel hud = new JPanel();
        hud.setBackground(new Color(31, 61, 46));

        Font fonteHud = new Font("SansSerif", Font.BOLD, 16);
        labelVida = new JLabel("Vida: " + jogador.getVida() + "   |   ");
        labelDinheiro = new JLabel("Conchas: " + jogador.getDinheiro() + "   |   ");
        labelWave = new JLabel("Wave: " + jogador.getWaveAtual());

        labelVida.setForeground(Color.WHITE);
        labelDinheiro.setForeground(new Color(220, 200, 163));
        labelWave.setForeground(new Color(162, 181, 160));

        labelVida.setFont(fonteHud);
        labelDinheiro.setFont(fonteHud);
        labelWave.setFont(fonteHud);

        hud.add(labelVida);
        hud.add(labelDinheiro);
        hud.add(labelWave);

        JButton btnSalvar = new JButton("Salvar Jogo");
        btnSalvar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnSalvar.setBackground(new Color(45, 90, 60));
        btnSalvar.setForeground(Color.WHITE);
        btnSalvar.setFocusPainted(false);
        btnSalvar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSalvar.addActionListener(e -> salvarJogo());
        hud.add(btnSalvar);

        JButton btnInterromper = new JButton("Interromper");
        btnInterromper.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnInterromper.setBackground(new Color(140, 45, 45));
        btnInterromper.setForeground(Color.WHITE);
        btnInterromper.setFocusPainted(false);
        btnInterromper.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnInterromper.addActionListener(e -> interromperPartida());
        hud.add(btnInterromper);

        add(hud, BorderLayout.NORTH);
    }

    private void criarTabuleiro() {
        painelTabuleiro = new PainelTabuleiro();
        painelTabuleiro.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int coluna = e.getX() / TAM_CELULA;
                int linha = e.getY() / TAM_CELULA;
                Celula celula = mapa.getCelula(linha, coluna);

                if (celula == null) {
                    return;
                }

                if (celula.estaLivre()) {
                    abrirModalCompra(celula);
                } else if (celula.estaOcupada()) {
                    abrirModalUpgrade(celula);
                }
            }
        });
        add(painelTabuleiro, BorderLayout.CENTER);
    }

    private void carregarWaveAtual() {
        this.vidaAntesDaWave = jogador.getVida();
        List<int[]> caminho = mapa.getCaminho();
        int posInicialX = (!caminho.isEmpty()) ? caminho.get(0)[1] : 0;
        int posInicialY = (!caminho.isEmpty()) ? caminho.get(0)[0] : 0;

        try {
            List<InimigoLixo> inimigosDaWave = gerenciadorOndas.gerarInimigos(posInicialX, posInicialY);
            for (InimigoLixo lixo : inimigosDaWave) {
                lixo.definirCaminho(caminho);
                filaSpawn.add(lixo);
            }
        } catch (WaveInvalidaException | PosicaoInvalidaException e) {
            System.err.println("Erro ao gerar inimigos da wave: " + e.getMessage());
            mostrarMensagemThemed("ERRO AO INICIAR ONDA", e.getMessage());
        }
}
    

    private void iniciarLoops() {
        inicioTurnoMs = System.currentTimeMillis();

        timerLogica = new Timer(DURACAO_TURNO_MS, e -> executarTurno());
        timerLogica.setInitialDelay(3000);
        timerLogica.start();

        timerAnimacao = new Timer(16, e -> painelTabuleiro.repaint());
        timerAnimacao.start();
    }

    private void pararLoops() {
        if (timerLogica != null) {
            timerLogica.stop();
        }
        if (timerAnimacao != null) {
            timerAnimacao.stop();
        }
    }

    private void pausarJogo() {
        if (timerLogica != null && timerLogica.isRunning()) {
            tempoPausadoMs = Math.min(DURACAO_TURNO_MS, System.currentTimeMillis() - inicioTurnoMs);
            timerLogica.stop();
        }
    }

    private void retomarJogo() {
        if (timerLogica != null && !timerLogica.isRunning()) {
            long tempoRestante = Math.max(0, DURACAO_TURNO_MS - tempoPausadoMs);
            inicioTurnoMs = System.currentTimeMillis() - tempoPausadoMs;
            timerLogica.setInitialDelay((int) tempoRestante);
            timerLogica.start();
        }
    }

    private void executarTurno() {
        contadorTicks++;
        inicioTurnoMs = System.currentTimeMillis();
        inclinacaoAtaque.clear();

        // 1. Atualiza o indice anterior de cada lixo ativo antes de mover
        for (InimigoLixo lixo : inimigosAtivos) {
            double atual = progressoCaminhoAtual.getOrDefault(lixo, 0.0);
            progressoCaminhoAnterior.put(lixo, atual);
        }

        // 2. Solta um novo lixo a cada 3 turnos (espacamento equilibrado)
        if (contadorTicks % 2 == 1 && !filaSpawn.isEmpty()) {
            InimigoLixo novo = filaSpawn.poll();
            progressoCaminhoAnterior.put(novo, -1.0); // Entra deslizando pela margem esquerda
            progressoCaminhoAtual.put(novo, 0.0);
            contadorPassosRede.put(novo, 0);
            inimigosAtivos.add(novo);
        }

        // 3. Move os lixos ativos na grade e calcula o progresso continuo no caminho
        int maxIndice = mapa.getCaminho().size() - 1;
        for (InimigoLixo lixo : inimigosAtivos) {
            double indAnt = progressoCaminhoAtual.getOrDefault(lixo, 0.0);

            // Executa a logica oficial do InimigoLixo
            lixo.atualizar();

            if (lixo.getVelocidade() == 0) {
                // LixoRede: desliza 0.5 celula no 1o turno e 0.5 celula no 2o turno (nunca para!)
                int ticksRede = contadorPassosRede.getOrDefault(lixo, 0) + 1;
                contadorPassosRede.put(lixo, ticksRede);
                double novoIndice = Math.min(maxIndice, ticksRede * 0.5);
                progressoCaminhoAtual.put(lixo, novoIndice);
            } else {
                // LixoPlastico (1 celula/turno) e LixoGarrafa (2 celulas/turno)
                double novoIndice = Math.min(maxIndice, indAnt + lixo.getVelocidade());
                progressoCaminhoAtual.put(lixo, novoIndice);
            }
        }

        // 4. Visual: tartarugas viram e inclinam na direcao do alvo mais avancado
        for (Celula celula : mapa.getCelulasComTartaruga()) {
            TorreTartaruga torre = celula.getTartaruga();
            if (torre != null && torre.isAtiva()) {
                List<InimigoLixo> candidatos = gerenciadorCombate.inimigosNoAlcance(torre, celula, inimigosAtivos, mapa);
                InimigoLixo alvo = gerenciadorCombate.inimigoMaisAvancado(candidatos, mapa);

                if (alvo != null) {
                    int dx = alvo.getPosX() - celula.getColuna();
                    int dy = alvo.getPosY() - celula.getLinha();

                    if (Math.abs(dx) >= Math.abs(dy)) {
                        direcaoTartaruga.put(celula, (dx >= 0) ? "east" : "west");
                    } else {
                        direcaoTartaruga.put(celula, (dy >= 0) ? "south" : "north");
                    }

                    double anguloInclinacao = (dx >= 0) ? Math.toRadians(18) : Math.toRadians(-18);
                    inclinacaoAtaque.put(celula, anguloInclinacao);
                }
            }
        }

        // 5. Combate oficial: aplica dano, da conchas, tira vida na praia e limpa mortos
        gerenciadorCombate.executarFaseCombateEResolucao(mapa, inimigosAtivos, jogador);
        progressoCaminhoAnterior.keySet().retainAll(inimigosAtivos);
        progressoCaminhoAtual.keySet().retainAll(inimigosAtivos);
        contadorPassosRede.keySet().retainAll(inimigosAtivos);

        atualizarHUD();

        // 6. Fim de jogo ou avanco de wave
        if (jogador.getVida() <= 0) {
            pararLoops();
            exibirModalDerrotaWave(); 
        } else if (filaSpawn.isEmpty() && gerenciadorOndas.waveCompleta(inimigosAtivos)) {
            if (gerenciadorOndas.jogoCompleto(inimigosAtivos)) {
                pararLoops();
                mostrarVitoria();
            } else {
                try {
                    int waveConcluida = gerenciadorOndas.getWaveAtual();

                    exibirModalVitoriaWave(waveConcluida);

                    gerenciadorOndas.avancarWave();
                    contadorTicks = 0;
                    carregarWaveAtual();
                    atualizarHUD();

                    iniciarLoops();
                } catch (WaveInvalidaException e) {
                    pararLoops();
                    mostrarMensagemThemed("ERRO AO AVANÇAR WAVE", e.getMessage());
                }
            }
        }
    }

    private void limparDadosInimigo(InimigoLixo lixo) {
        progressoCaminhoAnterior.remove(lixo);
        progressoCaminhoAtual.remove(lixo);
        contadorPassosRede.remove(lixo);
    }

    public void atualizarHUD() {
        labelVida.setText("Vida: " + jogador.getVida() + "   |   ");
        labelDinheiro.setText("Conchas: " + jogador.getDinheiro() + "   |   ");
        labelWave.setText("Wave: " + gerenciadorOndas.getWaveAtual() + "/" + gerenciadorOndas.getTotalWaves());    
    }

    public void abrirModalCompra(Celula celula) {
        pausarJogo();

        if (imgConstruirDefesa == null) {
            String[] opcoes = {
                "Tartaruga Verde (50 conchas)",
                "Tartaruga de Pente (100 conchas)",
                "Tartaruga de Couro (200 conchas)"
            };
            int escolha = JOptionPane.showOptionDialog(this, "Escolha a tartaruga:", "Construir Defesa",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[0]);
            processarCompra(celula, escolha);
            retomarJogo();
            return;
        }

        JDialog dialogo = new JDialog(this, true);
        dialogo.setUndecorated(true);
        dialogo.setBackground(new Color(0, 0, 0, 0));

        JPanel painel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(imgConstruirDefesa, 0, 0, getWidth(), getHeight(), this);
            }
        };
        painel.setOpaque(false);
        painel.setLayout(null);

        // Coordenadas exatas da imagem tela_construir_defesa (720x405)
        JButton btnFechar = criarBotaoModal(566, 62, 34, 34);
        btnFechar.addActionListener(e -> dialogo.dispose());

        JButton btnVerde = criarBotaoModal(140, 128, 138, 178);
        btnVerde.addActionListener(e -> {
            dialogo.dispose();
            processarCompra(celula, 0);
        });

        JButton btnPente = criarBotaoModal(291, 128, 138, 178);
        btnPente.addActionListener(e -> {
            dialogo.dispose();
            processarCompra(celula, 1);
        });

        JButton btnCouro = criarBotaoModal(442, 128, 138, 178);
        btnCouro.addActionListener(e -> {
            dialogo.dispose();
            processarCompra(celula, 2);
        });

        painel.add(btnFechar);
        painel.add(btnVerde);
        painel.add(btnPente);
        painel.add(btnCouro);

        dialogo.setContentPane(painel);
        dialogo.setSize(720, 405);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);

        retomarJogo();
    }

    public void abrirModalUpgrade(Celula celula) {
        TorreTartaruga torre = celula.getTartaruga();
        if (torre == null) {
            return;
        }

        pausarJogo();

        JDialog dialogo = new JDialog(this, true);
        dialogo.setUndecorated(true);
        dialogo.setBackground(new Color(0, 0, 0, 0));

        boolean podeEvoluir = torre.podeEvoluir();
        int custoUpgrade = torre.getCustoUpgrade();
        int valorVenda = torre.getValorVenda();

        JPanel painel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (imgUpgradeTartaruga != null) {
                    g2.drawImage(imgUpgradeTartaruga, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g2.setColor(new Color(24, 48, 36, 245));
                    g2.fillRoundRect(20, 20, getWidth() - 40, getHeight() - 40, 24, 24);
                    g2.setColor(new Color(220, 200, 163));
                    g2.drawRoundRect(20, 20, getWidth() - 40, getHeight() - 40, 24, 24);
                }

                // Placa interna temática que cobre perfeitamente o texto estático/mock da arte de fundo
                int px = 142, py = 140, pw = 436, ph = 100;
                g2.setColor(new Color(24, 48, 36, 240));
                g2.fillRoundRect(px, py, pw, ph, 12, 12);
                g2.setColor(new Color(220, 200, 163));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(px, py, pw, ph, 12, 12);

                // Título da tartaruga e nível atual (dentro da placa)
                g2.setFont(new Font("Monospaced", Font.BOLD, 16));
                g2.setColor(new Color(255, 245, 210));
                String titulo = torre.getNome().toUpperCase() + "  -  NÍVEL " + torre.getNivel() + "/" + torre.getNivelMaximo();
                FontMetrics fm = g2.getFontMetrics();
                int tx = px + (pw - fm.stringWidth(titulo)) / 2;
                g2.drawString(titulo, tx, py + 24);

                // Atributos atuais (Dano, Alcance, Velocidade)
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2.setColor(new Color(230, 220, 190));
                String stats = String.format("Dano: %d   |   Alcance: %d   |   Velocidade: %d",
                        torre.getDano(), torre.getAlcance(), torre.getVelocidade());
                int sx = px + (pw - g2.getFontMetrics().stringWidth(stats)) / 2;
                g2.drawString(stats, sx, py + 48);

                // Informações sobre evolução
                g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                g2.setColor(new Color(245, 235, 210));
                String infoEvolucao = podeEvoluir
                        ? "Próximo Nível -> Custo de Evolução: " + custoUpgrade + " conchas"
                        : "Nível Máximo Atingido!";
                int ex = px + (pw - g2.getFontMetrics().stringWidth(infoEvolucao)) / 2;
                g2.drawString(infoEvolucao, ex, py + 70);

                // Informação sobre venda
                g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
                g2.setColor(new Color(220, 210, 180));
                String infoVenda = "Reembolso ao Vender: +" + valorVenda + " conchas";
                int vx = px + (pw - g2.getFontMetrics().stringWidth(infoVenda)) / 2;
                g2.drawString(infoVenda, vx, py + 88);
            }
        };
        painel.setOpaque(false);
        painel.setLayout(null);

        // Botão Evoluir (alinhado com o botão da esquerda na arte: X=155..295, Y=252..304)
        JButton btnEvoluir = new JButton(podeEvoluir ? "Evoluir (" + custoUpgrade + ")" : "Nível Máx.");
        btnEvoluir.setBounds(155, 252, 140, 52);
        btnEvoluir.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnEvoluir.setBackground(podeEvoluir ? new Color(40, 95, 60, 215) : new Color(60, 60, 60, 215));
        btnEvoluir.setForeground(podeEvoluir ? Color.WHITE : new Color(170, 170, 170));
        btnEvoluir.setFocusPainted(false);
        btnEvoluir.setBorder(BorderFactory.createLineBorder(new Color(220, 200, 163), 1));
        btnEvoluir.setCursor(podeEvoluir ? new Cursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
        btnEvoluir.setEnabled(podeEvoluir);
        btnEvoluir.addActionListener(e -> {
            dialogo.dispose();
            processarUpgrade(torre);
        });
        painel.add(btnEvoluir);

        // Botão Vender (alinhado com o botão do meio na arte: X=315..455, Y=252..304)
        JButton btnVender = new JButton("Vender (+" + valorVenda + ")");
        btnVender.setBounds(315, 252, 140, 52);
        btnVender.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnVender.setBackground(new Color(150, 85, 30, 215));
        btnVender.setForeground(Color.WHITE);
        btnVender.setFocusPainted(false);
        btnVender.setBorder(BorderFactory.createLineBorder(new Color(220, 200, 163), 1));
        btnVender.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVender.addActionListener(e -> {
            dialogo.dispose();
            processarVenda(celula);
        });
        painel.add(btnVender);

        // Botão Cancelar (alinhado com o botão da direita na arte: X=475..565, Y=252..304)
        JButton btnCancelar = new JButton("Voltar");
        btnCancelar.setBounds(475, 252, 95, 52);
        btnCancelar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnCancelar.setBackground(new Color(75, 75, 75, 215));
        btnCancelar.setForeground(Color.WHITE);
        btnCancelar.setFocusPainted(false);
        btnCancelar.setBorder(BorderFactory.createLineBorder(new Color(220, 200, 163), 1));
        btnCancelar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancelar.addActionListener(e -> dialogo.dispose());
        painel.add(btnCancelar);

        // Botão Fechar (X) discreto no canto superior direito da placa
        JButton btnFechar = new JButton("X");
        btnFechar.setBounds(565, 80, 28, 28);
        btnFechar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnFechar.setBackground(new Color(130, 40, 40, 200));
        btnFechar.setForeground(Color.WHITE);
        btnFechar.setFocusPainted(false);
        btnFechar.setBorder(BorderFactory.createLineBorder(new Color(220, 200, 163), 1));
        btnFechar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnFechar.addActionListener(e -> dialogo.dispose());
        painel.add(btnFechar);

        dialogo.setContentPane(painel);
        dialogo.setSize(720, 405);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);

        retomarJogo();
    }

    private void processarUpgrade(TorreTartaruga torre) {
        if (!torre.podeEvoluir()) {
            return;
        }

        int custoUpgrade = torre.getCustoUpgrade();
        if (!jogador.gastarDinheiro(custoUpgrade)) {
            mostrarAvisoSemDinheiro();
            return;
        }

        torre.evoluir();
        atualizarHUD();
    }

    private void processarVenda(Celula celula) {
        TorreTartaruga removida = mapa.removerTartaruga(celula.getLinha(), celula.getColuna());
        if (removida != null) {
            direcaoTartaruga.remove(celula);
            inclinacaoAtaque.remove(celula);
            jogador.adicionarDinheiro(removida.getValorVenda());
            atualizarHUD();
            painelTabuleiro.repaint();
        }
    }

    private JButton criarBotaoModal(int x, int y, int largura, int altura) {
        JButton btn = new JButton();
        btn.setBounds(x, y, largura, altura);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void processarCompra(Celula celula, int escolha) {
        if (escolha == -1) {
            return;
        }

        int custo = (escolha == 0) ? 50 : (escolha == 1) ? 100 : 200;
        if (!jogador.gastarDinheiro(custo)) {
            mostrarAvisoSemDinheiro();
            return;
        }

        int lin = celula.getLinha();
        int col = celula.getColuna();
        TorreTartaruga torre;
        if (escolha == 0) {
            torre = new TartarugaVerde(col, lin);
        } else if (escolha == 1) {
            torre = new TartarugaDePente(col, lin);
        } else {
            torre = new TartarugaDeCouro(col, lin);
        }

        mapa.colocarTartaruga(lin, col, torre);
        direcaoTartaruga.put(celula, "south");
        atualizarHUD();
    }

    public void mostrarMensagemThemed(String titulo, String mensagem) {
        JDialog dialogo = new JDialog(this, true);
        dialogo.setUndecorated(true);

        JPanel painel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(24, 48, 36));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(220, 200, 163));
                g2.drawRect(2, 2, getWidth() - 5, getHeight() - 5);
                g2.drawRect(5, 5, getWidth() - 11, getHeight() - 11);
            }
        };
        painel.setLayout(null);

        JLabel lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
        lblTitulo.setBounds(20, 20, 420, 28);
        lblTitulo.setFont(new Font("Monospaced", Font.BOLD, 18));
        lblTitulo.setForeground(new Color(245, 230, 190));
        painel.add(lblTitulo);

        JLabel lblMsg = new JLabel("<html><div style='text-align: center; width: 380px;'>" + mensagem + "</div></html>", SwingConstants.CENTER);
        lblMsg.setBounds(20, 55, 420, 50);
        lblMsg.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblMsg.setForeground(new Color(230, 230, 230));
        painel.add(lblMsg);

        JButton btnOk = new JButton("OK");
        btnOk.setBounds(150, 115, 160, 36);
        btnOk.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnOk.setBackground(new Color(40, 95, 60));
        btnOk.setForeground(Color.WHITE);
        btnOk.setFocusPainted(false);
        btnOk.setBorder(BorderFactory.createLineBorder(new Color(220, 200, 163), 1));
        btnOk.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnOk.addActionListener(e -> dialogo.dispose());
        painel.add(btnOk);

        dialogo.setContentPane(painel);
        dialogo.setSize(460, 170);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    public boolean mostrarConfirmacaoThemed(String titulo, String mensagem, String textoConfirmar, String textoCancelar) {
        JDialog dialogo = new JDialog(this, true);
        dialogo.setUndecorated(true);

        final boolean[] confirmou = {false};

        JPanel painel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(24, 48, 36));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(220, 200, 163));
                g2.drawRect(2, 2, getWidth() - 5, getHeight() - 5);
                g2.drawRect(5, 5, getWidth() - 11, getHeight() - 11);
            }
        };
        painel.setLayout(null);

        JLabel lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
        lblTitulo.setBounds(20, 20, 440, 28);
        lblTitulo.setFont(new Font("Monospaced", Font.BOLD, 18));
        lblTitulo.setForeground(new Color(245, 230, 190));
        painel.add(lblTitulo);

        JLabel lblMsg = new JLabel("<html><div style='text-align: center; width: 400px;'>" + mensagem + "</div></html>", SwingConstants.CENTER);
        lblMsg.setBounds(20, 52, 440, 55);
        lblMsg.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblMsg.setForeground(new Color(230, 230, 230));
        painel.add(lblMsg);

        JButton btnConfirmar = new JButton(textoConfirmar);
        btnConfirmar.setBounds(40, 118, 185, 38);
        btnConfirmar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnConfirmar.setBackground(new Color(140, 45, 45));
        btnConfirmar.setForeground(Color.WHITE);
        btnConfirmar.setFocusPainted(false);
        btnConfirmar.setBorder(BorderFactory.createLineBorder(new Color(220, 200, 163), 1));
        btnConfirmar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnConfirmar.addActionListener(e -> {
            confirmou[0] = true;
            dialogo.dispose();
        });
        painel.add(btnConfirmar);

        JButton btnCancelar = new JButton(textoCancelar);
        btnCancelar.setBounds(255, 118, 185, 38);
        btnCancelar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnCancelar.setBackground(new Color(40, 95, 60));
        btnCancelar.setForeground(Color.WHITE);
        btnCancelar.setFocusPainted(false);
        btnCancelar.setBorder(BorderFactory.createLineBorder(new Color(220, 200, 163), 1));
        btnCancelar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancelar.addActionListener(e -> {
            confirmou[0] = false;
            dialogo.dispose();
        });
        painel.add(btnCancelar);

        dialogo.setContentPane(painel);
        dialogo.setSize(480, 175);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);

        return confirmou[0];
    }

    public void mostrarAvisoSemDinheiro() {
        if (imgAvisoConchas == null) {
            mostrarMensagemThemed("CONCHAS INSUFICIENTES", "Você não tem conchas suficientes para esta ação!");
            return;
        }

        JDialog dialogo = new JDialog(this, true);
        dialogo.setUndecorated(true);
        dialogo.setBackground(new Color(0, 0, 0, 0));

        JPanel painel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(imgAvisoConchas, 0, 0, getWidth(), getHeight(), this);
            }
        };
        painel.setOpaque(false);
        painel.setLayout(null);

        // Botao OK centralizado na placa tela_conchas_insuficientes (560x315)
        JButton botaoOk = criarBotaoModal(184, 158, 192, 42);
        botaoOk.addActionListener(e -> dialogo.dispose());

        painel.add(botaoOk);
        dialogo.setContentPane(painel);
        dialogo.setSize(560, 315);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private void registrarRanking() {
        if (!rankingRegistrado && jogador != null && gerenciadorOndas != null) {
            rankingRegistrado = true;
            GerenciadorRanking ranking = new GerenciadorRanking();
            ranking.salvarPartida(jogador.getNome(), jogador.getScore(), gerenciadorOndas.getWaveAtual());
        }
    }

    private void interromperPartida() {
        pausarJogo();

        String aviso = "Deseja realmente interromper o jogo e voltar ao menu inicial?<br>"
                + "A pontuação atual (" + jogador.getScore() + " pts na Wave " + gerenciadorOndas.getWaveAtual() + ") será salva no ranking como derrota.";

        boolean confirmou = mostrarConfirmacaoThemed(
                "INTERROMPER PARTIDA?",
                aviso,
                "Sim, Interromper",
                "Continuar Jogando"
        );

        if (confirmou) {
            pararLoops();
            registrarRanking();
            voltarAoMenu();
        } else {
            retomarJogo();
        }
    }

    public void mostrarGameOver() {
        pararLoops();
        exibirModalDerrotaWave();
    }

    public void mostrarVitoria() {
        registrarRanking();

        Image imgVitoriaTodas = carregarImagem("/br/ufv/ccf313/projeto/resource/imagens/telas_auxiliares/tela_vitoria_todas_waves.png");

        if (imgVitoriaTodas == null) {
            mostrarMensagemThemed("VITÓRIA!",
                    "Parabéns! Você limpou todas as ondas!<br>Score: " + jogador.getScore() + " | Wave: " + gerenciadorOndas.getWaveAtual());
            voltarAoMenu();
            return;
        }

        JDialog dialogo = new JDialog(this, true);
        dialogo.setUndecorated(true);
        dialogo.setBackground(new Color(0, 0, 0, 0));

        final String textoScore = String.valueOf(jogador.getScore());
        final String textoWave = gerenciadorOndas.getWaveAtual() + "/" + gerenciadorOndas.getTotalWaves();

        JPanel painel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.drawImage(imgVitoriaTodas, 0, 0, getWidth(), getHeight(), this);

                // Desenha os valores dinamicos logo apos "SCORE:" e "WAVE:"
                g2.setFont(new Font("Monospaced", Font.BOLD, 26));
                g2.setColor(Color.WHITE);
                g2.drawString(textoScore, 318, 234);
                g2.drawString(textoWave, 325, 272);
            }
        };
        painel.setOpaque(false);
        painel.setLayout(null);

        // Botao OK centralizado na base da placa (600x390)
        JButton btnOk = criarBotaoModal(176, 286, 248, 52);
        btnOk.addActionListener(e -> dialogo.dispose());

        painel.add(btnOk);
        dialogo.setContentPane(painel);
        dialogo.setSize(600, 390);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);

        voltarAoMenu();
    }

    private void voltarAoMenu() {
        new TelaPrincipal().setVisible(true);
        this.dispose();
    }

    private void salvarJogo() {
        pausarJogo();

        JDialog dialogo = new JDialog(this, true);
        dialogo.setUndecorated(true);

        JPanel painel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(24, 48, 36));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(220, 200, 163));
                g2.drawRect(2, 2, getWidth() - 5, getHeight() - 5);
                g2.drawRect(5, 5, getWidth() - 11, getHeight() - 11);
            }
        };
        painel.setLayout(null);

        JLabel lblTitulo = new JLabel("SALVAR PARTIDA", SwingConstants.CENTER);
        lblTitulo.setBounds(20, 20, 420, 28);
        lblTitulo.setFont(new Font("Monospaced", Font.BOLD, 20));
        lblTitulo.setForeground(new Color(245, 230, 190));
        painel.add(lblTitulo);

        JLabel lblInstrucao = new JLabel("Digite o nome para o slot de save:", SwingConstants.CENTER);
        lblInstrucao.setBounds(20, 55, 420, 22);
        lblInstrucao.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblInstrucao.setForeground(new Color(220, 220, 220));
        painel.add(lblInstrucao);

        JTextField campoSlot = new JTextField();
        campoSlot.setBounds(50, 88, 360, 36);
        campoSlot.setFont(new Font("Monospaced", Font.BOLD, 15));
        campoSlot.setBackground(new Color(15, 32, 24));
        campoSlot.setForeground(new Color(255, 245, 210));
        campoSlot.setCaretColor(Color.WHITE);
        campoSlot.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 200, 163), 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        painel.add(campoSlot);

        final boolean[] confirmou = {false};

        JButton btnSalvar = new JButton("Salvar");
        btnSalvar.setBounds(50, 142, 170, 40);
        btnSalvar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnSalvar.setBackground(new Color(40, 95, 60));
        btnSalvar.setForeground(Color.WHITE);
        btnSalvar.setFocusPainted(false);
        btnSalvar.setBorder(BorderFactory.createLineBorder(new Color(220, 200, 163), 1));
        btnSalvar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSalvar.addActionListener(e -> {
            if (campoSlot.getText().trim().isEmpty()) {
                mostrarMensagemThemed("AVISO", "Digite um nome válido para o slot de save!");
                return;
            }
            confirmou[0] = true;
            dialogo.dispose();
        });
        painel.add(btnSalvar);

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setBounds(240, 142, 170, 40);
        btnCancelar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnCancelar.setBackground(new Color(110, 50, 50));
        btnCancelar.setForeground(Color.WHITE);
        btnCancelar.setFocusPainted(false);
        btnCancelar.setBorder(BorderFactory.createLineBorder(new Color(220, 200, 163), 1));
        btnCancelar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancelar.addActionListener(e -> dialogo.dispose());
        painel.add(btnCancelar);

        dialogo.setContentPane(painel);
        dialogo.setSize(460, 205);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);

        if (!confirmou[0]) {
            retomarJogo();
            return;
        }

        String slot = campoSlot.getText().trim();

        // Atualiza o waveAtual do jogador antes de salvar
        jogador.setWaveAtual(gerenciadorOndas.getWaveAtual());

        GerenciadorSaveGame saveGame = new GerenciadorSaveGame();

        if (saveGame.existePartida(slot)) {
            boolean sobrescrever = mostrarConfirmacaoThemed(
                    "SAVE JÁ EXISTE",
                    "Já existe um save no slot '" + slot + "'. Deseja sobrescrever?",
                    "Sim, Sobrescrever",
                    "Cancelar"
            );
            if (!sobrescrever) {
                retomarJogo();
                return;
            }
        }

        DadosPartida dados = new DadosPartida(slot, jogador);
        dados.extrairTorresDoMapa(mapa);

        boolean salvo = saveGame.salvarPartida(dados);
        if (salvo) {
            mostrarMensagemThemed("JOGO SALVO", "Partida salva com sucesso no slot '" + slot + "'!");
        } else {
            mostrarMensagemThemed("ERRO AO SALVAR", "Não foi possível salvar a partida. Tente novamente.");
        }

        retomarJogo();
    }

    private class PainelTabuleiro extends JPanel {

        public PainelTabuleiro() {
            setDoubleBuffered(true);
        }

        // Calcula a posicao {colSuave, linSuave} seguindo cada celula da curva do caminho
        private double[] calcularPosicaoNoCaminho(double indiceFracionario) {
            List<int[]> caminho = mapa.getCaminho();
            if (caminho.isEmpty()) {
                return new double[]{0, 0};
            }

            if (indiceFracionario < 0) {
                int[] inicio = caminho.get(0);
                return new double[]{inicio[1] + indiceFracionario, inicio[0]};
            }

            int idx1 = (int) Math.floor(indiceFracionario);
            if (idx1 >= caminho.size() - 1) {
                int[] fim = caminho.get(caminho.size() - 1);
                return new double[]{fim[1], fim[0]};
            }

            int idx2 = idx1 + 1;
            double frac = indiceFracionario - idx1;
            int[] p1 = caminho.get(idx1); // {linha, coluna}
            int[] p2 = caminho.get(idx2); // {linha, coluna}

            double col = p1[1] + (p2[1] - p1[1]) * frac;
            double lin = p1[0] + (p2[0] - p1[0]) * frac;
            return new double[]{col, lin};
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

            // Congela a animacao suavemente durante os modais
            double progressoTurno;
            if (timerLogica != null && !timerLogica.isRunning()) {
                progressoTurno = Math.min(1.0, tempoPausadoMs / (double) DURACAO_TURNO_MS);
            } else {
                progressoTurno = Math.min(1.0, (System.currentTimeMillis() - inicioTurnoMs) / (double) DURACAO_TURNO_MS);
            }

            // 1. Fundo do mapa
            if (imgFundoMapa != null) {
                g2.drawImage(imgFundoMapa, 0, 0, getWidth(), getHeight(), this);
            } else {
                g2.setColor(new Color(107, 127, 78));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }

            // 2. Slots livres e tartarugas plantadas
            for (int lin = 0; lin < mapa.getLinhas(); lin++) {
                for (int col = 0; col < mapa.getColunas(); col++) {
                    Celula c = mapa.getCelula(lin, col);
                    int x = col * TAM_CELULA;
                    int y = lin * TAM_CELULA;

                    if (c.estaLivre()) {
                        g2.setColor(new Color(220, 200, 163, 95));
                        g2.fillRoundRect(x + 8, y + 8, TAM_CELULA - 16, TAM_CELULA - 16, 12, 12);
                        g2.setColor(new Color(31, 61, 46, 160));
                        g2.drawRoundRect(x + 8, y + 8, TAM_CELULA - 16, TAM_CELULA - 16, 12, 12);
                    }

                    if (c.estaOcupada()) {
                        String classeTorre = c.getTartaruga().getClass().getSimpleName();
                        String dir = direcaoTartaruga.getOrDefault(c, "south");
                        Image spriteTorre = spritesTartarugas.get(classeTorre + "_" + dir);

                        double angulo = 0.0;
                        if (inclinacaoAtaque.containsKey(c) && progressoTurno < 0.5) {
                            double pulso = Math.sin((progressoTurno / 0.5) * Math.PI);
                            angulo = inclinacaoAtaque.get(c) * pulso;
                        }

                        AffineTransform original = g2.getTransform();
                        int centroX = x + TAM_CELULA / 2;
                        int centroY = y + TAM_CELULA / 2;
                        g2.rotate(angulo, centroX, centroY);

                        if (spriteTorre != null) {
                            g2.drawImage(spriteTorre, x + 6, y + 6, TAM_CELULA - 12, TAM_CELULA - 12, this);
                        } else {
                            g2.setColor(new Color(31, 61, 46));
                            g2.fillOval(x + 12, y + 12, TAM_CELULA - 24, TAM_CELULA - 24);
                        }

                        g2.setTransform(original);
                    }
                }
            }

            // 3. Inimigos deslizando continuamente ao longo da curva do caminho
            for (InimigoLixo lixo : inimigosAtivos) {
                double indAnt = progressoCaminhoAnterior.getOrDefault(lixo, 0.0);
                double indAtual = progressoCaminhoAtual.getOrDefault(lixo, 0.0);
                double indSuave = indAnt + (indAtual - indAnt) * progressoTurno;

                double[] posSuave = calcularPosicaoNoCaminho(indSuave);
                int x = (int) (posSuave[0] * TAM_CELULA);
                int y = (int) (posSuave[1] * TAM_CELULA);

                double proporcaoVida = lixo.getVidaAtual() / (double) lixo.getVidaMaxima();
                boolean tomouDano = lixo.getVidaAtual() < lixo.getVidaMaxima();

                int tamanho = (int) (24 + 20 * proporcaoVida);
                int offset = (TAM_CELULA - tamanho) / 2;

                Image sprite;
                if (lixo instanceof LixoGarrafa) {
                    sprite = tomouDano ? imgGarrafaVermelha : imgGarrafa;
                } else if (lixo instanceof LixoRede) {
                    sprite = tomouDano ? imgRedeVermelha : imgRede;
                } else {
                    sprite = tomouDano ? imgPlasticoVermelha : imgPlastico;
                }

                if (sprite != null) {
                    g2.drawImage(sprite, x + offset, y + offset, tamanho, tamanho, this);
                } else {
                    g2.setColor(tomouDano ? Color.RED : Color.ORANGE);
                    g2.fillRect(x + offset, y + offset, tamanho, tamanho);
                }

                // Barra de vida
                int larguraBarra = 44;
                int vidaAtual = (int) (proporcaoVida * larguraBarra);
                g2.setColor(Color.DARK_GRAY);
                g2.fillRect(x + 10, y + 4, larguraBarra, 6);
                g2.setColor(new Color(230, 57, 70));
                g2.fillRect(x + 10, y + 4, Math.max(0, vidaAtual), 6);
            }

            Toolkit.getDefaultToolkit().sync();
        }
    }

    private void exibirModalVitoriaWave(int waveConcluida) {
        pararLoops();

        if (imgVitoriaOnda == null) {
            mostrarMensagemThemed("WAVE CONCLUÍDA",
                    "VITÓRIA! Você venceu a Wave " + waveConcluida + "!<br>Prepare-se para a próxima onda.");
            return;
        }

        JDialog dialogo = new JDialog(this, true);
        dialogo.setUndecorated(true);
        dialogo.setBackground(new Color(0, 0, 0, 0));

        final String textoScore = String.valueOf(jogador.getScore());
        final String textoWave = waveConcluida + "/" + gerenciadorOndas.getTotalWaves();

        JPanel painel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.drawImage(imgVitoriaOnda, 0, 0, getWidth(), getHeight(), this);

                // Preenche os campos SCORE e WAVES exatamente nos locais ilustrados na placa
                g2.setFont(new Font("Monospaced", Font.BOLD, 22));
                g2.setColor(Color.WHITE);
                g2.drawString(textoScore, 378, 203);
                g2.drawString(textoWave, 378, 225);
            }
        };
        painel.setOpaque(false);
        painel.setLayout(null);

        // Botao OK perfeitamente posicionado sobre o botao ilustrado na imagem
        JButton btnOk = criarBotaoModal(198, 240, 201, 49);
        btnOk.addActionListener(e -> dialogo.dispose());

        painel.add(btnOk);
        dialogo.setContentPane(painel);
        dialogo.setSize(600, 390);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private void exibirModalDerrotaWave() {
        pararLoops();

        final boolean[] tentarNovamente = {false};

        JDialog dialogo = new JDialog(this, true);
        dialogo.setUndecorated(true);
        dialogo.setBackground(new Color(0, 0, 0, 0));

        final String textoScore = String.valueOf(jogador.getScore());
        final String textoWave = gerenciadorOndas.getWaveAtual() + "/" + gerenciadorOndas.getTotalWaves();

        JPanel painel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (imgDerrota != null) {
                    g2.drawImage(imgDerrota, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g2.setColor(new Color(24, 48, 36, 250));
                    g2.fillRoundRect(20, 20, getWidth() - 40, getHeight() - 40, 24, 24);
                    g2.setColor(new Color(220, 200, 163));
                    g2.drawRoundRect(20, 20, getWidth() - 40, getHeight() - 40, 24, 24);

                    g2.setFont(new Font("Monospaced", Font.BOLD, 26));
                    g2.setColor(new Color(230, 80, 80));
                    String tit = "FIM DE JOGO - DERROTA";
                    int tx = (getWidth() - g2.getFontMetrics().stringWidth(tit)) / 2;
                    g2.drawString(tit, tx, 80);
                }

                // Desenha os valores nos campos ilustrados na placa
                g2.setFont(new Font("Monospaced", Font.BOLD, 22));
                g2.setColor(Color.WHITE);
                g2.drawString(textoScore, 345, 208);
                g2.drawString(textoWave, 345, 232);
            }
        };
        painel.setOpaque(false);
        painel.setLayout(null);

        // Botao Tentar Novamente estilizado e alinhado com a arte da esquerda
        JButton btnTentar = new JButton("Tentar Novamente");
        btnTentar.setBounds(113, 238, 175, 46);
        btnTentar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnTentar.setBackground(new Color(40, 95, 60, 215));
        btnTentar.setForeground(Color.WHITE);
        btnTentar.setFocusPainted(false);
        btnTentar.setBorder(BorderFactory.createLineBorder(new Color(220, 200, 163), 1));
        btnTentar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTentar.addActionListener(e -> {
            tentarNovamente[0] = true;
            dialogo.dispose();
        });
        painel.add(btnTentar);

        // Botao Voltar ao Menu estilizado e alinhado com a arte da direita
        JButton btnMenu = new JButton("Voltar ao Menu");
        btnMenu.setBounds(308, 238, 185, 46);
        btnMenu.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnMenu.setBackground(new Color(140, 45, 45, 215));
        btnMenu.setForeground(Color.WHITE);
        btnMenu.setFocusPainted(false);
        btnMenu.setBorder(BorderFactory.createLineBorder(new Color(220, 200, 163), 1));
        btnMenu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnMenu.addActionListener(e -> {
            tentarNovamente[0] = false;
            dialogo.dispose();
        });
        painel.add(btnMenu);

        dialogo.setContentPane(painel);
        dialogo.setSize(600, 390);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);

        if (tentarNovamente[0]) {
            reiniciarWaveAtual();
        } else {
            voltarParaTelaInicio();
        }
    }

    private void reiniciarWaveAtual() {
        try {
            // 1. Limpa os rastreadores auxiliares da tela
            progressoCaminhoAnterior.clear();
            progressoCaminhoAtual.clear();
            contadorPassosRede.clear();
            contadorTicks = 0;

            // 2. Restaura a vida do jogador para o valor que tinha antes da wave
            jogador.restaurarVida(vidaAntesDaWave);

            // 3. Pega a posição inicial do caminho
            List<int[]> caminho = mapa.getCaminho();
            int posInicialX = (!caminho.isEmpty()) ? caminho.get(0)[1] : 0;
            int posInicialY = (!caminho.isEmpty()) ? caminho.get(0)[0] : 0;

            filaSpawn.clear();
            List<InimigoLixo> novaOnda = gerenciadorOndas.reiniciarOndaAtual(inimigosAtivos, posInicialX, posInicialY);

            for (InimigoLixo lixo : novaOnda) {
                lixo.definirCaminho(caminho);
                filaSpawn.add(lixo);
            }

            // 5. Atualiza a interface e religa os loops do jogo
            atualizarHUD();
            repaint();
            iniciarLoops(); // <-- VERIFIQUE O NOME EXATO DESTE MÉTODO NA SUA TELA

        } catch (WaveInvalidaException | PosicaoInvalidaException e) {
            mostrarMensagemThemed("ERRO AO REINICIAR WAVE", e.getMessage());
        }
    }

        private void voltarParaTelaInicio() {
        pararLoops();
        registrarRanking();

        // Fecha a janela atual onde a TelaJogo está aberta
        java.awt.Window janelaAtual = javax.swing.SwingUtilities.getWindowAncestor(this);
        if (janelaAtual != null) {
            janelaAtual.dispose();
        } else if (this instanceof java.awt.Window) {
            ((java.awt.Window) this).dispose();
        }

        // Abre a TelaPrincipal novamente
        new TelaPrincipal().setVisible(true);
    }
}


