package br.ufv.ccf313.projeto.service;

import br.ufv.ccf313.projeto.exception.PosicaoInvalidaException;
import br.ufv.ccf313.projeto.exception.WaveInvalidaException;
import br.ufv.ccf313.projeto.model.inimigo.InimigoLixo;
import br.ufv.ccf313.projeto.model.inimigo.LixoGarrafa;
import br.ufv.ccf313.projeto.model.inimigo.LixoPlastico;
import br.ufv.ccf313.projeto.model.inimigo.LixoRede;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * Controla as 4 ondas de lixo, dificuldade gradual e reinicio da onda atual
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

    // gera os lixos da wave atual com progressao gradual de quantidade e resistencia (create)
    public List<InimigoLixo> gerarInimigos(int posInicialX, int posInicialY)
            throws WaveInvalidaException, PosicaoInvalidaException {
        if (waveAtual < 1 || waveAtual > TOTAL_WAVES) {
            throw new WaveInvalidaException("Numero de wave invalido: " + waveAtual);
        }
        if (posInicialX < 0 || posInicialY < 0) {
            throw new PosicaoInvalidaException("Coordenada inicial negativa para spawn de lixo.");
        }

        List<InimigoLixo> inimigos = new ArrayList<>();
        // Progressao gradual: wave 1: 16 | wave 2: 28 | wave 3: 40 | wave 4: 52 lixos
        int quantidade = 4 + (waveAtual * 12);

        for (int i = 0; i < quantidade; i++) {
            if (waveAtual == 1) {
                // Wave 1 (aquecimento): maioria plastico, algumas garrafas e poucas redes
                if (i % 6 == 5) inimigos.add(new LixoRede(posInicialX, posInicialY));
                else if (i % 3 == 2) inimigos.add(new LixoGarrafa(posInicialX, posInicialY));
                else inimigos.add(new LixoPlastico(posInicialX, posInicialY));
            } else if (waveAtual == 2) {
                // Wave 2 (intermediaria): equilibrio entre plastico, garrafa e rede
                int tipo = i % 4;
                if (tipo == 0) inimigos.add(new LixoRede(posInicialX, posInicialY));
                else if (tipo == 1 || tipo == 2) inimigos.add(new LixoGarrafa(posInicialX, posInicialY));
                else inimigos.add(new LixoPlastico(posInicialX, posInicialY));
            } else if (waveAtual == 3) {
                // Wave 3 (dificil): metade redes, resto garrafas e poucos plasticos
                int tipo = i % 4;
                if (tipo == 0 || tipo == 1) inimigos.add(new LixoRede(posInicialX, posInicialY));
                else if (tipo == 2) inimigos.add(new LixoGarrafa(posInicialX, posInicialY));
                else inimigos.add(new LixoPlastico(posInicialX, posInicialY));
            } else {
                // Wave 4 (final): horda pesada de redes e garrafas resistentes
                if (i % 3 != 0) inimigos.add(new LixoRede(posInicialX, posInicialY));
                else inimigos.add(new LixoGarrafa(posInicialX, posInicialY));
            }
        }

        aplicarBustDeWave(inimigos);
        return inimigos;
    }

    // aumenta vida e velocidade de forma gradual conforme a wave sobe
    private void aplicarBustDeWave(List<InimigoLixo> inimigos) {
        int bonusVida = (waveAtual - 1) * 267;       // +0, +60, +120, +180 de vida
        int bonusVelocidade = (waveAtual - 1);      // +0, +1, +2, +3 de velocidade
        for (InimigoLixo inimigo : inimigos) {
            inimigo.aplicarBustDeWave(bonusVida, bonusVelocidade);
        }
    }

    // exclui todos os lixos da tentativa atual (delete)
    public void excluirWaveAtual(List<InimigoLixo> inimigosAtivos, Queue<InimigoLixo> filaSpawn) {
        if (inimigosAtivos != null) {
            inimigosAtivos.clear();
        }
        if (filaSpawn != null) {
            filaSpawn.clear();
        }
    }

    // apaga a tentativa perdida da onda atual e recria so ela, sem voltar pro comeco (delete + create)
    public List<InimigoLixo> reiniciarOndaAtual(List<InimigoLixo> inimigosAtivos, int posInicialX, int posInicialY)
            throws WaveInvalidaException, PosicaoInvalidaException {
        excluirWaveAtual(inimigosAtivos, null);
        return gerarInimigos(posInicialX, posInicialY);
    }

    // sobrecarga que limpa tambem a fila de spawn antes de recriar a wave atual
    public List<InimigoLixo> reiniciarOndaAtual(List<InimigoLixo> inimigosAtivos, Queue<InimigoLixo> filaSpawn,
            int posInicialX, int posInicialY) throws WaveInvalidaException, PosicaoInvalidaException {
        excluirWaveAtual(inimigosAtivos, filaSpawn);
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

    public void setWaveAtual(int waveAtual) throws WaveInvalidaException {
        if (waveAtual < 1 || waveAtual > TOTAL_WAVES) {
            throw new WaveInvalidaException("Wave invalida: " + waveAtual + ". Deve estar entre 1 e " + TOTAL_WAVES + ".");
        }
        this.waveAtual = waveAtual;
    }
}
