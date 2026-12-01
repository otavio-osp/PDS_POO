package br.ufv.ccf313.projeto.ui;

import br.ufv.ccf313.projeto.model.Jogador;
import br.ufv.ccf313.projeto.model.mapa.Mapa;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;

public class TelaPrincipal extends JFrame {

    private List<Image> framesFundo;
    private int indiceFrameAtual = 0;
    private int direcaoAnimacao = 1; // 1 = avanca (1->2->3), -1 = recua (3->2->1)
    private Timer timerOndas;

    private Image imgInsiraNome;
    private JTextField campoNome;

    public TelaPrincipal() {
        String base = "/br/ufv/ccf313/projeto/resource/imagens/";
        framesFundo = new ArrayList<>();

        String[] arquivosFundo = {
            "menus/menu_fundo_1_ofc.jpeg",
            "menus/menu_fundo_2_ofc.jpeg",
            "menus/menu_fundo_3_ofc.jpeg"
        };

        for (String arq : arquivosFundo) {
            Image img = carregarImagem(base + arq);
            if (img != null) {
                framesFundo.add(img);
            }
        }

        // Fallback caso alguma imagem _ofc nao seja encontrada
        if (framesFundo.isEmpty()) {
            Image fallback = carregarImagem(base + "menus/menu_fundo_2.png");
            if (fallback != null) {
                framesFundo.add(fallback);
            }
        }
        imgInsiraNome = carregarImagem(base + "telas_auxiliares/tela_insira_nome_antes.png");

        setTitle("Turtle Defence");
        setSize(800, 600);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel painel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (!framesFundo.isEmpty()) {
                    g.drawImage(framesFundo.get(indiceFrameAtual), 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        painel.setLayout(null);

        // Campo de texto exatamente dentro da barra clara abaixo de "INSIRA SEU NOME"
        campoNome = new JTextField();
        campoNome.setBounds(216, 228, 360, 36);
        campoNome.setOpaque(false);
        campoNome.setBorder(null);
        campoNome.setHorizontalAlignment(SwingConstants.CENTER);
        campoNome.setFont(new Font("Monospaced", Font.BOLD, 18));
        campoNome.setForeground(Color.WHITE);
        campoNome.setCaretColor(Color.WHITE);
        painel.add(campoNome);

        // Botao JOGAR (placa central larga)
        JButton btnJogar = criarBotaoInvisivel(192, 332, 416, 78);
        btnJogar.addActionListener(e -> iniciarPartida());
        painel.add(btnJogar);

        // Botao VER RANKING (inferior esquerdo)
        JButton btnRanking = criarBotaoInvisivel(192, 444, 198, 72);
        btnRanking.addActionListener(e -> {
            new TelaHistorico().setVisible(true);
            this.dispose();
        });
        painel.add(btnRanking);

        // Botao SAIR (inferior direito)
        JButton btnSair = criarBotaoInvisivel(416, 444, 192, 72);
        btnSair.addActionListener(e -> System.exit(0));
        painel.add(btnSair);

        // Botao CARREGAR JOGO (canto superior direito)
        JButton btnCarregar = new JButton("Carregar Jogo");
        btnCarregar.setBounds(585, 20, 185, 38);
        btnCarregar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnCarregar.setBackground(new Color(31, 61, 46));
        btnCarregar.setForeground(new Color(220, 200, 163));
        btnCarregar.setFocusPainted(false);
        btnCarregar.setBorder(javax.swing.BorderFactory.createLineBorder(new Color(220, 200, 163), 1));
        btnCarregar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCarregar.addActionListener(e -> {
            pararAnimacao();
            new TelaSaveGame().setVisible(true);
            this.dispose();
        });
        painel.add(btnCarregar);

        setContentPane(painel);
        iniciarAnimacaoOndas(painel);
    }

    private void iniciarAnimacaoOndas(JPanel painel) {
        if (framesFundo.size() <= 1) {
            return;
        }

        // Troca de frame a cada 450ms fazendo movimento vai-e-volta (mare subindo e descendo)
        timerOndas = new Timer(700, e -> {
            indiceFrameAtual += direcaoAnimacao;
            if (indiceFrameAtual >= framesFundo.size() - 1) {
                indiceFrameAtual = framesFundo.size() - 1;
                direcaoAnimacao = -1;
            } else if (indiceFrameAtual <= 0) {
                indiceFrameAtual = 0;
                direcaoAnimacao = 1;
            }
            painel.repaint();
        });
        timerOndas.start();
    }

    private void pararAnimacao() {
        if (timerOndas != null) {
            timerOndas.stop();
        }
    }

    private void iniciarPartida() {
        String nome = campoNome.getText().trim();
        if (nome.isEmpty()) {
            mostrarAvisoInsiraNome();
            return;
        }

        Jogador jogador = new Jogador(nome);
        Mapa mapa = new Mapa();
        new TelaJogo(mapa, jogador).setVisible(true);
        this.dispose();
    }

    private void mostrarAvisoInsiraNome() {
        if (imgInsiraNome == null) {
            JOptionPane.showMessageDialog(this, "Insira seu nome na placa antes de jogar!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dialogo = new JDialog(this, true);
        dialogo.setUndecorated(true);
        dialogo.setBackground(new Color(0, 0, 0, 0));

        JPanel painel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(imgInsiraNome, 0, 0, getWidth(), getHeight(), this);
            }
        };
        painel.setOpaque(false);
        painel.setLayout(null);

        // Botao X circular no canto superior direito da placa
        JButton btnFechar = criarBotaoInvisivel(450, 68, 46, 46);
        btnFechar.addActionListener(e -> {
            dialogo.dispose();
            campoNome.requestFocus();
        });

        // Botao OK na base da placa
        JButton btnOk = criarBotaoInvisivel(176, 162, 174, 38);
        btnOk.addActionListener(e -> {
            dialogo.dispose();
            campoNome.requestFocus();
        });

        painel.add(btnFechar);
        painel.add(btnOk);

        dialogo.setContentPane(painel);
        dialogo.setSize(560, 315);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private JButton criarBotaoInvisivel(int x, int y, int largura, int altura) {
        JButton btn = new JButton();
        btn.setBounds(x, y, largura, altura);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private Image carregarImagem(String caminho) {
        URL url = getClass().getResource(caminho);
        return (url != null) ? new ImageIcon(url).getImage() : null;
    }
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            new TelaPrincipal().setVisible(true);
        });
    }
}
