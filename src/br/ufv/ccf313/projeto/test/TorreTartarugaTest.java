package br.ufv.ccf313.projeto.test;

import br.ufv.ccf313.projeto.model.Jogador;
import br.ufv.ccf313.projeto.model.mapa.Mapa;
import br.ufv.ccf313.projeto.model.mapa.TipoCelula;
import br.ufv.ccf313.projeto.model.tartaruga.TartarugaDeCouro;
import br.ufv.ccf313.projeto.model.tartaruga.TartarugaDePente;
import br.ufv.ccf313.projeto.model.tartaruga.TartarugaVerde;
import br.ufv.ccf313.projeto.model.tartaruga.TorreTartaruga;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TorreTartarugaTest {

    private Mapa mapa;
    private Jogador jogador;

    @BeforeEach
    public void setUp() {
        mapa = new Mapa();
        jogador = new Jogador("Tester", 15, 500);
    }

    @Test
    public void testCicloCompletoCrudTartaruga() {
        // Create: comprar e posicionar em slot livre (1, 2)
        TorreTartaruga torre = new TartarugaVerde(2, 1);
        assertTrue(jogador.gastarDinheiro(torre.getCustoCompra()));
        assertTrue(mapa.colocarTartaruga(1, 2, torre));
        assertEquals(450, jogador.getDinheiro());

        // Read: consultar celula e atributos
        TorreTartaruga lida = mapa.getCelula(1, 2).getTartaruga();
        assertNotNull(lida);
        assertEquals("Tartaruga-Verde", lida.getNome());
        assertEquals(1, lida.getNivel());
        assertEquals(50, lida.getTotalInvestido());
        assertEquals(35, lida.getValorVenda());

        // Update: evoluir ate o nivel maximo
        assertTrue(lida.podeEvoluir());
        assertTrue(jogador.gastarDinheiro(lida.getCustoUpgrade()));
        lida.evoluir();
        assertEquals(2, lida.getNivel());
        assertEquals(80, lida.getTotalInvestido());
        assertEquals(56, lida.getValorVenda());
        assertEquals(420, jogador.getDinheiro());

        assertTrue(jogador.gastarDinheiro(lida.getCustoUpgrade()));
        lida.evoluir();
        assertEquals(3, lida.getNivel());
        assertFalse(lida.podeEvoluir());
        assertEquals(110, lida.getTotalInvestido());
        assertEquals(77, lida.getValorVenda());
        assertEquals(390, jogador.getDinheiro());

        // Nao deve evoluir alem do nivel maximo
        lida.evoluir();
        assertEquals(3, lida.getNivel());
        assertEquals(110, lida.getTotalInvestido());

        // Delete: vender tartaruga e devolver conchas ao jogador
        TorreTartaruga removida = mapa.removerTartaruga(1, 2);
        assertNotNull(removida);
        assertEquals(TipoCelula.LIVRE, mapa.getCelula(1, 2).getTipo());
        assertNull(mapa.getCelula(1, 2).getTartaruga());

        jogador.adicionarDinheiro(removida.getValorVenda());
        assertEquals(467, jogador.getDinheiro());
    }

    @Test
    public void testValorVendaPorEspecie() {
        TorreTartaruga pente = new TartarugaDePente(0, 0);
        assertEquals(70, pente.getValorVenda());
        pente.evoluir();
        assertEquals(112, pente.getValorVenda());

        TorreTartaruga couro = new TartarugaDeCouro(0, 0);
        assertEquals(140, couro.getValorVenda());
        couro.evoluir();
        assertEquals(224, couro.getValorVenda());
    }
}
