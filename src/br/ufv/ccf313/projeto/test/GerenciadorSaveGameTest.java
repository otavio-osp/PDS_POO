package br.ufv.ccf313.projeto.test;

import br.ufv.ccf313.projeto.model.DadosPartida;
import br.ufv.ccf313.projeto.model.Jogador;
import br.ufv.ccf313.projeto.model.mapa.Mapa;
import br.ufv.ccf313.projeto.model.tartaruga.TartarugaVerde;
import br.ufv.ccf313.projeto.model.tartaruga.TartarugaDePente;
import br.ufv.ccf313.projeto.service.GerenciadorSaveGame;
import java.io.File;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitarios automatizados para o CRUD #5 - Partidas Salvas (Save Game).
 * Valida Create, Read, Update, Delete e reconstituicao do estado do Jogador em arquivo texto.
 *
 * @author Pedro Mendes Gonzaga
 */
public class GerenciadorSaveGameTest {

    private static final String PASTA_TESTE = "data/test_saves";
    private GerenciadorSaveGame gerenciador;

    @BeforeEach
    public void setUp() {
        gerenciador = new GerenciadorSaveGame(PASTA_TESTE);
        gerenciador.excluirTodasPartidas();
    }

    @AfterEach
    public void tearDown() {
        if (gerenciador != null) {
            gerenciador.excluirTodasPartidas();
        }
        File pasta = new File(PASTA_TESTE);
        if (pasta.exists()) {
            pasta.delete();
        }
    }

    // ==========================================
    // CREATE & READ TESTS
    // ==========================================

    @Test
    public void testSalvarECarregarPartidaComRestauracao() {
        Jogador jogadorOriginal = new Jogador("Pedro", 12, 180, 450, 3);
        boolean salvo = gerenciador.salvarNovaPartida("slot_campanha", jogadorOriginal);
        assertTrue(salvo, "Partida deve ser salva com sucesso");
        assertTrue(gerenciador.existePartida("slot_campanha"), "Arquivo do slot deve existir");

        DadosPartida dadosCarregados = gerenciador.carregarPartida("slot_campanha");
        assertNotNull(dadosCarregados, "Dados carregados nao devem ser nulos");
        assertEquals("slot_campanha", dadosCarregados.getNomeSlot());
        assertEquals("Pedro", dadosCarregados.getNomeJogador());
        assertEquals(12, dadosCarregados.getVida());
        assertEquals(180, dadosCarregados.getDinheiro());
        assertEquals(450, dadosCarregados.getScore());
        assertEquals(3, dadosCarregados.getWaveAtual());
        assertNotNull(dadosCarregados.getDataSalvamento());

        // Restaura o Jogador e verifica se o estado esta integro
        Jogador jogadorRestaurado = dadosCarregados.restaurarJogador();
        assertNotNull(jogadorRestaurado);
        assertEquals("Pedro", jogadorRestaurado.getNome());
        assertEquals(12, jogadorRestaurado.getVida());
        assertEquals(180, jogadorRestaurado.getDinheiro());
        assertEquals(450, jogadorRestaurado.getScore());
        assertEquals(3, jogadorRestaurado.getWaveAtual());
    }

    @Test
    public void testSalvarERestaurarPartidaComTorresNoMapa() {
        Jogador jogador = new Jogador("Pedro", 15, 250, 100, 2);
        Mapa mapaOriginal = new Mapa();

        // Adiciona 2 tartarugas: uma verde nivel 1 e uma de pente evoluida para nivel 2
        TartarugaVerde tv = new TartarugaVerde(2, 1);
        TartarugaDePente tp = new TartarugaDePente(4, 1);
        tp.evoluir(); // agora nivel 2

        mapaOriginal.colocarTartaruga(1, 2, tv);
        mapaOriginal.colocarTartaruga(1, 4, tp);
        assertEquals(2, mapaOriginal.getCelulasComTartaruga().size());

        // Cria o save extraindo as torres do mapa
        DadosPartida dados = new DadosPartida("slot_com_torres", jogador);
        dados.extrairTorresDoMapa(mapaOriginal);
        assertEquals(2, dados.getTorres().size());

        boolean salvo = gerenciador.salvarPartida(dados);
        assertTrue(salvo);

        // Carrega o save e restaura em um novo mapa vazio
        DadosPartida dadosCarregados = gerenciador.carregarPartida("slot_com_torres");
        assertNotNull(dadosCarregados);
        assertEquals(2, dadosCarregados.getTorres().size());

        Mapa mapaRestaurado = new Mapa();
        dadosCarregados.restaurarTorresNoMapa(mapaRestaurado);

        assertEquals(2, mapaRestaurado.getCelulasComTartaruga().size());
        assertNotNull(mapaRestaurado.getCelula(1, 2).getTartaruga());
        assertEquals("Tartaruga-Verde", mapaRestaurado.getCelula(1, 2).getTartaruga().getNome());
        assertEquals(1, mapaRestaurado.getCelula(1, 2).getTartaruga().getNivel());

        assertNotNull(mapaRestaurado.getCelula(1, 4).getTartaruga());
        assertEquals("Tartaruga-de-Pente", mapaRestaurado.getCelula(1, 4).getTartaruga().getNome());
        assertEquals(2, mapaRestaurado.getCelula(1, 4).getTartaruga().getNivel());
    }

    @Test
    public void testCarregarPartidaInexistenteRetornaNull() {
        DadosPartida dados = gerenciador.carregarPartida("slot_fantasma");
        assertNull(dados, "Carregar slot inexistente deve retornar null");
        assertFalse(gerenciador.existePartida("slot_fantasma"));
    }

    @Test
    public void testListarMultiplasPartidasSalvas() {
        Jogador j1 = new Jogador("Jogador 1", 15, 150, 0, 1);
        Jogador j2 = new Jogador("Jogador 2", 10, 200, 300, 2);
        Jogador j3 = new Jogador("Jogador 3", 5, 50, 900, 4);

        gerenciador.salvarNovaPartida("save_alfa", j1);
        gerenciador.salvarNovaPartida("save_beta", j2);
        gerenciador.salvarNovaPartida("save_gama", j3);

        List<DadosPartida> lista = gerenciador.listarPartidasSalvas();
        assertEquals(3, lista.size(), "Devem existir 3 saves listados");
        assertEquals(3, gerenciador.totalPartidasSalvas());

        // Verifica ordenacao e presenca
        assertEquals("save_alfa", lista.get(0).getNomeSlot());
        assertEquals("save_beta", lista.get(1).getNomeSlot());
        assertEquals("save_gama", lista.get(2).getNomeSlot());
    }

    // ==========================================
    // UPDATE TESTS
    // ==========================================

    @Test
    public void testAtualizarPartidaExistente() {
        Jogador inicial = new Jogador("Otavio", 15, 150, 0, 1);
        gerenciador.salvarNovaPartida("slot_update", inicial);

        DadosPartida dadosModificados = new DadosPartida("slot_update", "Otavio", 8, 350, 750, 3, "01/01/2026 12:00:00");
        boolean atualizou = gerenciador.atualizarPartida(dadosModificados);
        assertTrue(atualizou, "Atualizacao de save existente deve ser bem sucedida");

        DadosPartida recarregado = gerenciador.carregarPartida("slot_update");
        assertNotNull(recarregado);
        assertEquals(8, recarregado.getVida());
        assertEquals(350, recarregado.getDinheiro());
        assertEquals(750, recarregado.getScore());
        assertEquals(3, recarregado.getWaveAtual());
    }

    @Test
    public void testAtualizarProgressoDireto() {
        Jogador inicial = new Jogador("Helena", 15, 150, 100, 1);
        gerenciador.salvarNovaPartida("slot_progresso", inicial);

        boolean sucesso = gerenciador.atualizarProgresso("slot_progresso", 4, 1200, 7, 450);
        assertTrue(sucesso);

        DadosPartida atualizado = gerenciador.carregarPartida("slot_progresso");
        assertEquals(4, atualizado.getWaveAtual());
        assertEquals(1200, atualizado.getScore());
        assertEquals(7, atualizado.getVida());
        assertEquals(450, atualizado.getDinheiro());
    }

    @Test
    public void testAtualizarPartidaInexistenteFalha() {
        DadosPartida inexistente = new DadosPartida("nao_existe", "Anonimo", 10, 100, 0, 1);
        boolean resultado = gerenciador.atualizarPartida(inexistente);
        assertFalse(resultado, "Atualizar slot inexistente deve retornar false");

        boolean resultadoProgresso = gerenciador.atualizarProgresso("nao_existe", 2, 100, 10, 50);
        assertFalse(resultadoProgresso);
    }

    // ==========================================
    // DELETE TESTS
    // ==========================================

    @Test
    public void testExcluirPartida() {
        Jogador j = new Jogador("Tomas", 10, 100);
        gerenciador.salvarNovaPartida("slot_para_excluir", j);
        assertTrue(gerenciador.existePartida("slot_para_excluir"));

        boolean excluiu = gerenciador.excluirPartida("slot_para_excluir");
        assertTrue(excluiu, "Exclusao deve retornar true");
        assertFalse(gerenciador.existePartida("slot_para_excluir"), "Arquivo nao deve mais existir");
        assertNull(gerenciador.carregarPartida("slot_para_excluir"));

        boolean falhaAoRepetir = gerenciador.excluirPartida("slot_para_excluir");
        assertFalse(falhaAoRepetir, "Excluir arquivo ja removido deve retornar false");
    }

    @Test
    public void testExcluirTodasPartidas() {
        gerenciador.salvarNovaPartida("s1", new Jogador("J1"));
        gerenciador.salvarNovaPartida("s2", new Jogador("J2"));
        assertEquals(2, gerenciador.totalPartidasSalvas());

        boolean todasExcluidas = gerenciador.excluirTodasPartidas();
        assertTrue(todasExcluidas);
        assertEquals(0, gerenciador.totalPartidasSalvas());
        assertTrue(gerenciador.listarPartidasSalvas().isEmpty());
    }

    // ==========================================
    // VALIDACOES E EXCECOES
    // ==========================================

    @Test
    public void testValidacaoSlotNuloOuVazio() {
        assertThrows(IllegalArgumentException.class, () -> {
            gerenciador.salvarNovaPartida("", new Jogador("Teste"));
        });
        assertThrows(IllegalArgumentException.class, () -> {
            gerenciador.carregarPartida("  ");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            gerenciador.excluirPartida(null);
        });
    }

    @Test
    public void testConversaoLinhaArquivoFormatoValidoEInvalido() {
        String linhaValida = "slotX;Pedro;14;220;600;2;30/11/2026 15:30:00";
        DadosPartida dados = DadosPartida.fromLinhaArquivo(linhaValida);
        assertEquals("slotX", dados.getNomeSlot());
        assertEquals("Pedro", dados.getNomeJogador());
        assertEquals(14, dados.getVida());
        assertEquals(220, dados.getDinheiro());
        assertEquals(600, dados.getScore());
        assertEquals(2, dados.getWaveAtual());
        assertEquals("30/11/2026 15:30:00", dados.getDataSalvamento());

        assertEquals(linhaValida, dados.toLinhaArquivo());

        assertThrows(IllegalArgumentException.class, () -> {
            DadosPartida.fromLinhaArquivo("invalido;apenas;tres;partes");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            DadosPartida.fromLinhaArquivo("");
        });
    }
}
