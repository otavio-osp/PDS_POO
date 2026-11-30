package br.ufv.ccf313.projeto.service;

import br.ufv.ccf313.projeto.model.DadosPartida;
import br.ufv.ccf313.projeto.model.Jogador;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Servico de persistencia de Save Game (Partidas Salvas) - CRUD #5 da disciplina.
 * Cada partida e gravada em um arquivo de texto individual em data/saves/<nomeSlot>.txt.
 *
 * @author Pedro Mendes Gonzaga
 */
public class GerenciadorSaveGame {

    private static final String DIRETORIO_PADRAO = "data/saves";
    private static final DateTimeFormatter FORMATADOR_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final String diretorioSaves;

    public GerenciadorSaveGame() {
        this(DIRETORIO_PADRAO);
    }

    public GerenciadorSaveGame(String diretorioSaves) {
        if (diretorioSaves == null || diretorioSaves.trim().isEmpty()) {
            this.diretorioSaves = DIRETORIO_PADRAO;
        } else {
            this.diretorioSaves = diretorioSaves.trim();
        }
        garantirDiretorioExiste();
    }

    private void garantirDiretorioExiste() {
        File pasta = new File(diretorioSaves);
        if (!pasta.exists()) {
            pasta.mkdirs();
        }
    }

    private File obterArquivoSlot(String slot) {
        if (slot == null || slot.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do slot nao pode ser nulo ou vazio.");
        }
        String nomeSanitizado = slot.trim().replaceAll("[\\\\/:*?\"<>|]", "_");
        return new File(diretorioSaves, nomeSanitizado + ".txt");
    }

    // ==========================================
    // 1. CREATE: Salva nova partida
    // ==========================================

    /**
     * Salva os dados de uma partida no arquivo data/saves/<nomeSlot>.txt.
     *
     * @param dados Instancia contendo as informacoes a persistir.
     * @return true se o salvamento foi bem sucedido, false caso ocorra falha.
     */
    public boolean salvarPartida(DadosPartida dados) {
        if (dados == null) {
            throw new IllegalArgumentException("Dados da partida nao podem ser nulos.");
        }

        garantirDiretorioExiste();
        File arquivo = obterArquivoSlot(dados.getNomeSlot());

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(arquivo, false))) {
            writer.write(dados.toLinhaArquivo());
            writer.newLine();

            // Salva as torres posicionadas no tabuleiro
            if (dados.getTorres() != null) {
                for (DadosPartida.DadosTorre dt : dados.getTorres()) {
                    writer.write(dt.toLinha());
                    writer.newLine();
                }
            }
            return true;
        } catch (IOException e) {
            System.err.println("Erro ao salvar partida no slot '" + dados.getNomeSlot() + "': " + e.getMessage());
            return false;
        }
    }

    /**
     * Sobrecarga de conveniencia: gera DadosPartida a partir do Jogador e persiste.
     *
     * @param slot Nome do slot.
     * @param jogador Instancia do Jogador com o estado atual.
     * @return true se salvo com sucesso.
     */
    public boolean salvarNovaPartida(String slot, Jogador jogador) {
        DadosPartida dados = new DadosPartida(slot, jogador);
        return salvarPartida(dados);
    }

    // ==========================================
    // 2. READ: Carrega e lista saves
    // ==========================================

    /**
     * Carrega uma partida salva especifica pelo nome do slot.
     *
     * @param slot Identificador do slot.
     * @return DadosPartida restaurado do arquivo, ou null se nao existir.
     */
    public DadosPartida carregarPartida(String slot) {
        File arquivo = obterArquivoSlot(slot);
        if (!arquivo.exists() || !arquivo.isFile()) {
            return null;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(arquivo))) {
            String linha = reader.readLine();
            if (linha != null && !linha.trim().isEmpty()) {
                DadosPartida dados = DadosPartida.fromLinhaArquivo(linha);
                String linhaExtra;
                while ((linhaExtra = reader.readLine()) != null) {
                    linhaExtra = linhaExtra.trim();
                    if (linhaExtra.startsWith("TORRE;")) {
                        try {
                            dados.adicionarTorre(DadosPartida.DadosTorre.fromLinha(linhaExtra));
                        } catch (Exception ex) {
                            System.err.println("Aviso: torre corrompida ignorada: " + linhaExtra);
                        }
                    }
                }
                return dados;
            }
        } catch (Exception e) {
            System.err.println("Erro ao carregar partida do slot '" + slot + "': " + e.getMessage());
        }
        return null;
    }

    /**
     * Lista todas as partidas salvas encontradas no diretorio de saves.
     *
     * @return Lista de DadosPartida de todos os slots existentes.
     */
    public List<DadosPartida> listarPartidasSalvas() {
        File pasta = new File(diretorioSaves);
        if (!pasta.exists() || !pasta.isDirectory()) {
            return new ArrayList<>();
        }

        File[] arquivos = pasta.listFiles((dir, name) -> name.toLowerCase().endsWith(".txt"));
        if (arquivos == null || arquivos.length == 0) {
            return new ArrayList<>();
        }

        List<DadosPartida> partidas = new ArrayList<>();
        for (File arq : arquivos) {
            try (BufferedReader reader = new BufferedReader(new FileReader(arq))) {
                String linha = reader.readLine();
                if (linha != null && !linha.trim().isEmpty()) {
                    DadosPartida dados = DadosPartida.fromLinhaArquivo(linha);
                    String linhaExtra;
                    while ((linhaExtra = reader.readLine()) != null) {
                        linhaExtra = linhaExtra.trim();
                        if (linhaExtra.startsWith("TORRE;")) {
                            try {
                                dados.adicionarTorre(DadosPartida.DadosTorre.fromLinha(linhaExtra));
                            } catch (Exception ex) {
                                // ignora linha defeituosa
                            }
                        }
                    }
                    partidas.add(dados);
                }
            } catch (Exception e) {
                System.err.println("Aviso: arquivo de save ignorado por erro de formato: " + arq.getName());
            }
        }

        // Ordena por nome do slot para exibicao consistente
        partidas.sort(Comparator.comparing(DadosPartida::getNomeSlot, String.CASE_INSENSITIVE_ORDER));
        return partidas;
    }

    /**
     * Verifica se ja existe um save registrado com o nome de slot informado.
     *
     * @param slot Nome do slot.
     * @return true se o arquivo existir.
     */
    public boolean existePartida(String slot) {
        File arquivo = obterArquivoSlot(slot);
        return arquivo.exists() && arquivo.isFile();
    }

    /**
     * Retorna a quantidade total de saves armazenados.
     */
    public int totalPartidasSalvas() {
        return listarPartidasSalvas().size();
    }

    // ==========================================
    // 3. UPDATE: Atualiza partida salva
    // ==========================================

    /**
     * Atualiza um save existente gravando os novos dados no arquivo.
     *
     * @param dados Novos dados para substituir o arquivo.
     * @return true se atualizado com sucesso.
     */
    public boolean atualizarPartida(DadosPartida dados) {
        if (dados == null) {
            throw new IllegalArgumentException("Dados da partida nao podem ser nulos.");
        }
        if (!existePartida(dados.getNomeSlot())) {
            return false;
        }
        return salvarPartida(dados);
    }

    /**
     * Atualiza o progresso de uma partida existente no slot especificado.
     *
     * @param slot Nome do slot a atualizar.
     * @param wave Nova wave atual.
     * @param score Nova pontuacao.
     * @param vida Quantidade de vidas restante.
     * @param dinheiro Quantidade de conchas restante.
     * @return true se o save existia e foi atualizado com sucesso, false caso contrario.
     */
    public boolean atualizarProgresso(String slot, int wave, int score, int vida, int dinheiro) {
        DadosPartida dados = carregarPartida(slot);
        if (dados == null) {
            return false;
        }

        dados.setWaveAtual(wave);
        dados.setScore(score);
        dados.setVida(vida);
        dados.setDinheiro(dinheiro);
        dados.setDataSalvamento(LocalDateTime.now().format(FORMATADOR_DATA));

        return salvarPartida(dados);
    }

    // ==========================================
    // 4. DELETE: Exclui partidas salvas
    // ==========================================

    /**
     * Exclui o arquivo correspondente ao slot de save informado.
     *
     * @param slot Nome do slot a ser removido.
     * @return true se o arquivo existia e foi excluido com sucesso, false caso contrario.
     */
    public boolean excluirPartida(String slot) {
        File arquivo = obterArquivoSlot(slot);
        if (arquivo.exists() && arquivo.isFile()) {
            return arquivo.delete();
        }
        return false;
    }

    /**
     * Exclui todas as partidas salvas do diretorio.
     *
     * @return true se todos os arquivos foram excluidos com sucesso.
     */
    public boolean excluirTodasPartidas() {
        File pasta = new File(diretorioSaves);
        if (!pasta.exists() || !pasta.isDirectory()) {
            return true;
        }

        File[] arquivos = pasta.listFiles((dir, name) -> name.toLowerCase().endsWith(".txt"));
        if (arquivos == null) {
            return true;
        }

        boolean sucesso = true;
        for (File f : arquivos) {
            if (!f.delete()) {
                sucesso = false;
            }
        }
        return sucesso;
    }

    public String getDiretorioSaves() {
        return diretorioSaves;
    }
}
