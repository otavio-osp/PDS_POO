package br.ufv.ccf313.projeto.test;

import br.ufv.ccf313.projeto.exception.PosicaoInvalidaException;
import br.ufv.ccf313.projeto.exception.WaveInvalidaException;
import br.ufv.ccf313.projeto.model.inimigo.InimigoLixo;
import br.ufv.ccf313.projeto.service.GerenciadorOndas;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * testes das 4 ondas, dificuldade, excecoes e reinicio da onda perdida
 *
 * @author Helena Santos Perez
 */
public class GerenciadorOndasTest {

    private GerenciadorOndas gerenciadorOndas;

    @BeforeEach
    public void setUp() {
        gerenciadorOndas = new GerenciadorOndas();
    }

    @Test
    public void testEstadoInicial() {
        assertEquals(1, gerenciadorOndas.getWaveAtual());
        assertEquals(4, gerenciadorOndas.getTotalWaves());
    }

    @Test
    public void testQuantidadeDeInimigosPorWave() throws Exception {
        assertEquals(10, gerenciadorOndas.gerarInimigos(0, 2).size());

        gerenciadorOndas.avancarWave();
        assertEquals(14, gerenciadorOndas.gerarInimigos(0, 2).size());

        gerenciadorOndas.avancarWave();
        assertEquals(18, gerenciadorOndas.gerarInimigos(0, 2).size());

        gerenciadorOndas.avancarWave();
        assertEquals(22, gerenciadorOndas.gerarInimigos(0, 2).size());
    }

    @Test
    public void testEscalonamentoDeVidaPorWave() throws Exception {
        List<InimigoLixo> wave1 = gerenciadorOndas.gerarInimigos(0, 2);
        int vidaWave1 = wave1.get(0).getVidaMaxima();

        gerenciadorOndas.avancarWave();
        List<InimigoLixo> wave2 = gerenciadorOndas.gerarInimigos(0, 2);
        int vidaWave2 = wave2.get(0).getVidaMaxima();

        assertEquals(vidaWave1 + 25, vidaWave2);
    }

    @Test
    public void testExcecoesDeWaveEPosicaoInvalida() throws Exception {
        // posicao negativa deve lancar PosicaoInvalidaException
        assertThrows(PosicaoInvalidaException.class, () -> {
            gerenciadorOndas.gerarInimigos(-1, 2);
        });

        // avanca ate a wave 4 e tenta passar do limite -> lanca WaveInvalidaException
        gerenciadorOndas.avancarWave();
        gerenciadorOndas.avancarWave();
        gerenciadorOndas.avancarWave();
        assertEquals(4, gerenciadorOndas.getWaveAtual());

        assertThrows(WaveInvalidaException.class, () -> {
            gerenciadorOndas.avancarWave();
        });
    }

    @Test
    public void testReiniciarOndaAtualMantemAWaveSemResetarTudo() throws Exception {
        gerenciadorOndas.avancarWave();
        gerenciadorOndas.avancarWave();
        assertEquals(3, gerenciadorOndas.getWaveAtual());

        List<InimigoLixo> tentativaPerdida = gerenciadorOndas.gerarInimigos(0, 2);

        // apaga a tentativa perdida e recria so a wave 3
        List<InimigoLixo> novaTentativa = gerenciadorOndas.reiniciarOndaAtual(tentativaPerdida, 0, 2);

        assertTrue(tentativaPerdida.isEmpty());
        assertEquals(3, gerenciadorOndas.getWaveAtual());
        assertEquals(18, novaTentativa.size());
    }

    @Test
    public void testWaveCompletaEJogoCompleto() throws Exception {
        List<InimigoLixo> inimigos = gerenciadorOndas.gerarInimigos(0, 2);
        assertFalse(gerenciadorOndas.waveCompleta(inimigos));

        for (InimigoLixo inimigo : inimigos) {
            inimigo.receberDano(inimigo.getVidaMaxima());
        }
        assertTrue(gerenciadorOndas.waveCompleta(inimigos));

        gerenciadorOndas.avancarWave();
        gerenciadorOndas.avancarWave();
        gerenciadorOndas.avancarWave();
        assertEquals(4, gerenciadorOndas.getWaveAtual());
        assertTrue(gerenciadorOndas.jogoCompleto(inimigos));
    }
}
