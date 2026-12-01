package br.ufv.ccf313.projeto.service;

import br.ufv.ccf313.projeto.model.Jogador;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GerenciadorJogador {

    private static final String CAMINHO_ARQUIVO = "data/jogadores.txt";
    private List<Jogador> perfis;

    public GerenciadorJogador() {
        this.perfis = new ArrayList<>();
    }

    // CREATE: cadastra um novo perfil de jogador
    public boolean criarPerfil(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do jogador nao pode ser nulo ou vazio.");
        }
        if (buscarPerfil(nome) != null) {
            return false;
        }
        Jogador novo = new Jogador(nome.trim());
        perfis.add(novo);
        salvarNoArquivo();
        return true;
    }

    // READ: busca perfil pelo nome do jogador
    public Jogador buscarPerfil(String nome) {
        if (nome == null) return null;
        for (Jogador j : perfis) {
            if (j.getNome().equalsIgnoreCase(nome.trim())) {
                return j;
            }
        }
        return null;
    }

    // READ: retorna todos os perfis cadastrados
    public List<Jogador> listarPerfis() {
        return new ArrayList<>(perfis);
    }

    // READ: retorna o total de perfis
    public int totalPerfis() {
        return perfis.size();
    }

    // UPDATE: atualiza o titulo de um jogador
    public boolean atualizarTitulo(String nome, String novoTitulo) {
        Jogador j = buscarPerfil(nome);
        if (j == null) {
            return false;
        }
        j.setTituloPerfil(novoTitulo);
        salvarNoArquivo();
        return true;
    }

    // UPDATE: renomeia um perfil
    public boolean atualizarNome(String nomeAtual, String novoNome) {
        if (novoNome == null || novoNome.trim().isEmpty()) {
            return false;
        }
        Jogador j = buscarPerfil(nomeAtual);
        if (j == null) {
            return false;
        }
        if (buscarPerfil(novoNome) != null) {
            return false;
        }
        j.setNome(novoNome);
        salvarNoArquivo();
        return true;
    }

    // UPDATE: registra resultado de uma partida no perfil
    public void registrarResultadoPartida(String nome, boolean vitoria, int conchasGanhas) {
        Jogador j = buscarPerfil(nome);
        if (j == null) {
            criarPerfil(nome);
            j = buscarPerfil(nome);
        }
        if (vitoria) {
            j.registrarVitoria(conchasGanhas);
        } else {
            j.registrarDerrota(conchasGanhas);
        }
        salvarNoArquivo();
    }

    // DELETE: remove um perfil pelo nome
    public boolean removerPerfil(String nome) {
        Jogador j = buscarPerfil(nome);
        if (j == null) {
            return false;
        }
        perfis.remove(j);
        salvarNoArquivo();
        return true;
    }

    // DELETE: remove todos os perfis
    public void limparTodosPerfis() {
        perfis.clear();
        salvarNoArquivo();
    }

    // Salva todos os perfis no arquivo (formato: nome;vitorias;derrotas;conchas;titulo)
    public void salvarNoArquivo() {
        File arquivo = new File(CAMINHO_ARQUIVO);
        arquivo.getParentFile().mkdirs();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(arquivo, false))) {
            for (Jogador j : perfis) {
                writer.write(j.toArquivo());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Erro ao salvar perfis no arquivo: " + e.getMessage());
        }
    }

    // Carrega todos os perfis do arquivo para a lista em memoria
    public List<Jogador> carregarDoArquivo() {
        perfis.clear();
        File arquivo = new File(CAMINHO_ARQUIVO);
        if (!arquivo.exists()) {
            return new ArrayList<>();
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(arquivo))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (!linha.trim().isEmpty()) {
                    Jogador j = Jogador.fromArquivo(linha);
                    perfis.add(j);
                }
            }
        } catch (IOException | NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println("Erro ao carregar perfis do arquivo: " + e.getMessage());
            perfis.clear();
        }
        return new ArrayList<>(perfis);
    }
}
