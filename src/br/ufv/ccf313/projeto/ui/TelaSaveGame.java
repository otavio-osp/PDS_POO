package br.ufv.ccf313.projeto.ui;

import br.ufv.ccf313.projeto.model.DadosPartida;
import br.ufv.ccf313.projeto.model.Jogador;
import br.ufv.ccf313.projeto.model.mapa.Mapa;
import br.ufv.ccf313.projeto.service.GerenciadorSaveGame;
import java.awt.BorderLayout;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.net.URL;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;

/**
 * Interface Grafica para visualizacao, carregamento e exclusao de partidas salvas (CRUD #5).
 * Segue a mesma estetica visual da TelaHistorico.
 *
 * @author Pedro Mendes Gonzaga
 */
public class TelaSaveGame extends JFrame {

    private Image imgFundo;
    private GerenciadorSaveGame gerenciadorSaveGame;
    private DefaultListModel<DadosPartida> modeloLista;
    private JList<DadosPartida> listaSaves;

    public TelaSaveGame() {
        this.gerenciadorSaveGame = new GerenciadorSaveGame();

        String base = "/br/ufv/ccf313/projeto/resource/imagens/";
        imgFundo = carregarImagem(base + "menus/tela_ranking.jpeg");

        setTitle("Turtle Defence - Partidas Salvas");
        setSize(800, 600);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel painel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (imgFundo != null) {
                    g.drawImage(imgFundo, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(new Color(31, 61, 46));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }

                // Cobre perfeitamente o texto 'RANKING' desenhado na arte de fundo
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int px = 220, py = 45, pw = 360, ph = 46;
                g2.setColor(new Color(38, 24, 14));
                g2.fillRoundRect(px, py, pw, ph, 14, 14);
                g2.setColor(new Color(210, 190, 150));
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawRoundRect(px, py, pw, ph, 14, 14);

                // Titulo estilizado sobre a placa
                g2.setFont(new Font("Monospaced", Font.BOLD, 21));
                g2.setColor(new Color(20, 12, 6));
                g2.drawString("PARTIDAS SALVAS", px + 80, py + 31);
                g2.setColor(new Color(245, 230, 190));
                g2.drawString("PARTIDAS SALVAS", px + 78, py + 29);
            }
        };
        painel.setLayout(null);

        // Modelo e JList com renderizacao customizada (sem data nem horario)
        modeloLista = new DefaultListModel<>();
        listaSaves = new JList<>(modeloLista);
        listaSaves.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaSaves.setFont(new Font("Monospaced", Font.BOLD, 13));
        listaSaves.setBackground(new Color(24, 48, 36, 230));
        listaSaves.setForeground(Color.WHITE);
        listaSaves.setSelectionBackground(new Color(55, 110, 80));
        listaSaves.setSelectionForeground(new Color(255, 235, 170));
        listaSaves.setFixedCellHeight(38);

        listaSaves.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof DadosPartida) {
                    DadosPartida dp = (DadosPartida) value;
                    label.setText(String.format("  [%-10s]  Jogador: %-14s | Wave: %d | Vidas: %2d | Conchas: %3d",
                            dp.getNomeSlot(),
                            dp.getNomeJogador(),
                            dp.getWaveAtual(),
                            dp.getVida(),
                            dp.getDinheiro()));
                }
                label.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
                return label;
            }
        });

        JScrollPane scrollPane = new JScrollPane(listaSaves);
        scrollPane.setBounds(100, 105, 600, 370);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(210, 190, 150), 2));
        scrollPane.getViewport().setBackground(new Color(24, 48, 36));
        painel.add(scrollPane);

        // Botao CARREGAR PARTIDA
        JButton btnCarregar = criarBotaoEstilizado("Carregar Partida", 100, 498, 185, 42,
                new Color(40, 95, 60), Color.WHITE);
        btnCarregar.addActionListener(e -> carregarPartidaSelecionada());
        painel.add(btnCarregar);

        // Botao EXCLUIR SAVE
        JButton btnExcluir = criarBotaoEstilizado("Excluir Save", 305, 498, 185, 42,
                new Color(140, 45, 45), Color.WHITE);
        btnExcluir.addActionListener(e -> excluirPartidaSelecionada());
        painel.add(btnExcluir);

        // Botao VOLTAR
        JButton btnVoltar = criarBotaoEstilizado("Voltar ao Menu", 510, 498, 190, 42,
                new Color(60, 60, 60), new Color(220, 200, 163));
        btnVoltar.addActionListener(e -> {
            new TelaPrincipal().setVisible(true);
            this.dispose();
        });
        painel.add(btnVoltar);

        setContentPane(painel);
        atualizarListaSaves();
    }

    private void atualizarListaSaves() {
        modeloLista.clear();
        List<DadosPartida> lista = gerenciadorSaveGame.listarPartidasSalvas();
        for (DadosPartida dp : lista) {
            modeloLista.addElement(dp);
        }
        if (!modeloLista.isEmpty()) {
            listaSaves.setSelectedIndex(0);
        }
    }

    private void carregarPartidaSelecionada() {
        DadosPartida selecionado = listaSaves.getSelectedValue();
        if (selecionado == null) {
            JOptionPane.showMessageDialog(this,
                    "Selecione uma partida da lista para carregar!",
                    "Nenhum Save Selecionado",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Jogador jogadorRestaurado = selecionado.restaurarJogador();
        Mapa mapa = new Mapa();
        selecionado.restaurarTorresNoMapa(mapa);

        new TelaJogo(mapa, jogadorRestaurado).setVisible(true);
        this.dispose();
    }

    private void excluirPartidaSelecionada() {
        DadosPartida selecionado = listaSaves.getSelectedValue();
        if (selecionado == null) {
            JOptionPane.showMessageDialog(this,
                    "Selecione uma partida da lista para excluir!",
                    "Nenhum Save Selecionado",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Image imgRemover = carregarImagem("/br/ufv/ccf313/projeto/resource/imagens/telas_auxiliares/tela_remover_slot.png");
        if (imgRemover == null) {
            int confirmacao = JOptionPane.showConfirmDialog(this,
                    "Deseja realmente excluir a partida salva no slot '" + selecionado.getNomeSlot() + "'?",
                    "Confirmar Exclusao",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (confirmacao == JOptionPane.YES_OPTION) {
                confirmarExclusaoSlot(selecionado);
            }
            return;
        }

        JDialog dialogo = criarDialogoImagem(imgRemover, 578, 432);
        JPanel painelModal = (JPanel) dialogo.getContentPane();

        // Botao SIM na janela 578x432
        JButton btnSim = criarBotaoInvisivel(138, 254, 126, 50);
        btnSim.addActionListener(ev -> {
            dialogo.dispose();
            confirmarExclusaoSlot(selecionado);
        });

        // Botao NAO na janela 578x432
        JButton btnNao = criarBotaoInvisivel(315, 254, 126, 50);
        btnNao.addActionListener(ev -> dialogo.dispose());

        painelModal.add(btnSim);
        painelModal.add(btnNao);

        dialogo.setVisible(true);
    }

    private void confirmarExclusaoSlot(DadosPartida selecionado) {
        boolean excluido = gerenciadorSaveGame.excluirPartida(selecionado.getNomeSlot());
        if (excluido) {
            atualizarListaSaves();
            mostrarModalExclusaoSucesso();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Nao foi possivel excluir o save selecionado.",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarModalExclusaoSucesso() {
        Image imgSucesso = carregarImagem("/br/ufv/ccf313/projeto/resource/imagens/telas_auxiliares/tela_confirmacao_exclusao.png");
        if (imgSucesso == null) {
            JOptionPane.showMessageDialog(this,
                    "Partida excluida com sucesso!",
                    "Save Excluido",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog dialogo = criarDialogoImagem(imgSucesso, 578, 432);
        JPanel painelModal = (JPanel) dialogo.getContentPane();

        // Botao OK na janela 578x432
        JButton btnOk = criarBotaoInvisivel(224, 254, 130, 50);
        btnOk.addActionListener(ev -> dialogo.dispose());
        painelModal.add(btnOk);

        dialogo.setVisible(true);
    }

    private JDialog criarDialogoImagem(Image img, int largura, int altura) {
        JDialog dialogo = new JDialog(this, true);
        dialogo.setUndecorated(true);
        dialogo.setBackground(new Color(0, 0, 0, 0));

        JPanel painelModal = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(img, 0, 0, getWidth(), getHeight(), this);
            }
        };
        painelModal.setOpaque(false);
        painelModal.setLayout(null);

        dialogo.setContentPane(painelModal);
        dialogo.setSize(largura, altura);
        dialogo.setLocationRelativeTo(this);
        return dialogo;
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

    private JButton criarBotaoEstilizado(String texto, int x, int y, int largura, int altura,
                                        Color corFundo, Color corTexto) {
        JButton btn = new JButton(texto);
        btn.setBounds(x, y, largura, altura);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBackground(corFundo);
        btn.setForeground(corTexto);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(new Color(220, 200, 163), 1));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private Image carregarImagem(String caminho) {
        URL url = getClass().getResource(caminho);
        return (url != null) ? new ImageIcon(url).getImage() : null;
    }
}
