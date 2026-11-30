package br.ufv.ccf313.projeto.service;

import br.ufv.ccf313.projeto.exception.PosicaoInvalidaException;
import br.ufv.ccf313.projeto.exception.WaveInvalidaException;
import br.ufv.ccf313.projeto.model.inimigo.InimigoLixo;
import br.ufv.ccf313.projeto.model.inimigo.LixoGarrafa;
import br.ufv.ccf313.projeto.model.inimigo.LixoPlastico;
import br.ufv.ccf313.projeto.model.inimigo.LixoRede;
import java.util.ArrayList;
import java.util.List;

/**
 * controla as 4 ondas de lixo, dificuldade e reinicio da onda atual
 *
 * @author Helena Santos Perez
 */
public class GerenciadorOndas {

    private int waveAtual;
    private static final int TOTAL_WAVES = 4;

    public GerenciadorOndas() {
        this.waveAtual = 1;
    }

    // avanca para a proxima wave e barra se ja estiver na ultima (update)
    public void avancarWave() throws WaveInvalidaException {
        if (waveAtual >= TOTAL_WAVES) {
            throw new WaveInvalidaException("O jogo ja atingiu a ultima wave (" + TOTAL_WAVES + ").");
        }
        this.waveAtual++;
    }

    // gera os lixos da wave atual com dificuldade escalonada (create)
    public List<InimigoLixo> gerarInimigos(int posInicialX, int posInicialY)
            throws WaveInvalidaException, PosicaoInvalidaException {
        if (waveAtual < 1 || waveAtual > TOTAL_WAVES) {
            throw new WaveInvalidaException("Numero de wave invalido: " + waveAtual);
        }
        if (posInicialX < 0 || posInicialY < 0) {
            throw new PosicaoInvalidaException("Coordenada inicial negativa para spawn de lixo.");
        }

        List<InimigoLixo> inimigos = new ArrayList<>();
        // wave 1: 10 | wave 2: 14 | wave 3: 18 | wave 4: 22 lixos
        int quantidade = 6 + (waveAtual * 4);

        for (int i = 0; i < quantidade; i++) {
            if (waveAtual == 1) {
                if (i % 3 == 2) inimigos.add(new LixoGarrafa(posInicialX, posInicialY));
                else inimigos.add(new LixoPlastico(posInicialX, posInicialY));
            } else if (waveAtual == 2) {
                int tipo = i % 4;
                if (tipo == 0) inimigos.add(new LixoPlastico(posInicialX, posInicialY));
                else if (tipo == 1 || tipo == 2) inimigos.add(new LixoGarrafa(posInicialX, posInicialY));
                else inimigos.add(new LixoRede(posInicialX, posInicialY));
            } else if (waveAtual == 3) {
                int tipo = i % 3;
                if (tipo == 0) inimigos.add(new LixoGarrafa(posInicialX, posInicialY));
                else if (tipo == 1) inimigos.add(new LixoRede(posInicialX, posInicialY));
                else inimigos.add(new LixoPlastico(posInicialX, posInicialY));
            } else {
                // onda 4 (final): mais redes e garrafas resistentes
                if (i % 2 == 0) inimigos.add(new LixoRede(posInicialX, posInicialY));
                else inimigos.add(new LixoGarrafa(posInicialX, posInicialY));
            }
        }

        aplicarBustDeWave(inimigos);
        return inimigos;
    }

    // aumenta vida e velocidade conforme a wave sobe
    private void aplicarBustDeWave(List<InimigoLixo> inimigos) {
        int bonusVida = (waveAtual - 1) * 25;
        int bonusVelocidade = (waveAtual >= 2) ? 1 : 0;
        for (InimigoLixo inimigo : inimigos) {
            inimigo.aplicarBustDeWave(bonusVida, bonusVelocidade);
        }
    }

    // apaga a tentativa perdida da onda atual e recria so ela, sem voltar pro comeco (delete)
    public List<InimigoLixo> reiniciarOndaAtual(List<InimigoLixo> inimigosAtivos, int posInicialX, int posInicialY)
            throws WaveInvalidaException, PosicaoInvalidaException {
        if (inimigosAtivos != null) {
            inimigosAtivos.clear();
        }
        return gerarInimigos(posInicialX, posInicialY);
    }

    // verifica se todos os lixos da wave acabaram (read)
    public boolean waveCompleta(List<InimigoLixo> inimigos) {
        for (InimigoLixo inimigo : inimigos) {
            if (!inimigo.estaDestruido() && inimigo.isAtiva()) return false;
        }
        return true;
    }

    // verifica se chegou na onda 4 e completou tudo
    public boolean jogoCompleto(List<InimigoLixo> inimigos) {
        return waveAtual >= TOTAL_WAVES && waveCompleta(inimigos);
    }

    public int getWaveAtual() { return waveAtual; }
    public int getTotalWaves() { return TOTAL_WAVES; }
}
