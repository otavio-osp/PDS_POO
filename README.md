# Turtle Defence

Projeto de Desenvolvimento de Software para a disciplina **CCF313 - Programação Orientada a Objetos** da **Universidade Federal de Viçosa (UFV) - Campus Florestal**.

**Professor:** Philipe de Freitas Melo  
**Entrega Parcial:** 19/10/2026

---

## 1. Sobre o Projeto

O projeto consiste em um jogo de **Tower Defense** em 2D desenvolvido em Java, utilizando uma **interface gráfica simples** (GUI em JavaFX ou Swing). O tema central é a conscientização ecológica sobre a poluição marinha e o descarte de dejetos antrópicos nos oceanos.

* **Mecânica Principal:** O jogador deve proteger a costa litorânea posicionando diferentes espécies de tartarugas marinhas (que atuam como torres de defesa). As tartarugas atacam resíduos sólidos (garrafas plásticas, redes de pesca, microplásticos) que avançam em direção à praia.
* **Economia e Progresso:** Destruir dejetos gera conchas (moeda do jogo) para comprar novas unidades ou realizar upgrades. Ao final de cada partida, os recordes e estatísticas são gravados no sistema de ranking.

---

## 2. Divisão de Responsabilidades (8 Integrantes)

Para manter o desenvolvimento estruturado e garantir a colaboração ativa no GitHub, as responsabilidades foram divididas conforme o planejamento da equipe:

| # | Integrante | Módulo | Atribuições Principais |
| :---: | :--- | :--- | :--- |
| **1** | **Lethícia Gonçalves da Silva** | Base do Combate | Classe abstrata `Entidade.java`, posições e lógica matemática de colisões no mapa (`CollisionService.java`) |
| **2** | **Tomás Viana Resende** | Tartarugas / Torres | Classe abstrata `TorreTartaruga.java`, espécies (`TartarugaDeCouro`, `TartarugaDePente`, `TartarugaVerde`), e mecânica de upgrades |
| **3** | **Bruna Lima Ribeiro** | Lixos / Inimigos | Classe abstrata `InimigoLixo.java` e tipos de dejetos (`GarrafaPet`, `RedeFantasma`, `Microplastico`) com escalonamento por round |
| **4** | **Helena Santos Perez** | Motor do Jogo & Exceções | Loop principal (`GameLoop.java`), controle de ondas (`WaveService.java`) e exceções customizadas (`PosicaoInvalidaException`, `RecursosInsuficientesException`) |
| **5** | **Otávio Soares Pedroso** | Mapa & Jogador | Lógica do mapa/caminho (`Mapa.java`, `CelulaGrid.java`), gestão de moedas/vida (`Jogador.java`) e regras de compra (`LojaService.java`) |
| **6** | **Pedro Mendes Gonzaga** | Persistência & Arquivos | Classes Repository para salvar e carregar dados em arquivos de texto (saves de partidas, ranking e configurações) |
| **7** | **Marina Larissa Xavier Soares** | Interface da Partida & Controller | Tela gráfica principal do jogo (JavaFX/Swing) com renderização do mapa, animações e cliques do mouse (`GameController.java`, `TelaJogoView.java`) |
| **8** | **Caroline Melo Silva** | Menus & Testes Unitários | Telas gráficas de menu e ranking (`TelaMenuView.java`, `TelaRankingView.java`) e suíte de testes unitários com JUnit |

---

## 3. Detalhamento das 5 Funcionalidades Completas (CRUD)

O sistema contempla 5 subsistemas com ciclo de vida completo de operações **CRUD** (*Create, Read, Update, Delete*):

### 1. Gerenciamento de Ranking e Recordes (`GerenciadorRanking`, `RegistroRanking`)
* **Create:** Gravação atômica da pontuação final ao término da partida (`salvarPartida`), gravando `<Nome>;<Score>;<Wave>;<DataHora>` em `data/ranking.txt` com `flush()` imediato.
* **Read:** Leitura resiliente (`carregarDoArquivo`) que descarta linhas avulsas corrompidas sem travar o jogo; ordenação decrescente por pontuação e recuperação do Top 10 (`getTopRegistros(10)`) na `TelaHistorico`.
* **Update:** Atualização automática de score e onda alcançada (`atualizarRegistro`) caso o jogador supere seu recorde anterior.
* **Delete:** Exclusão seletiva por jogador (`removerRegistro`) e limpeza total do histórico (`limparHistorico`) com confirmação modal gráfica.

### 2. Gerenciamento de Torres no Tabuleiro (`TorreTartaruga`, `Mapa`, `Celula`)
* **Create:** Compra de espécies (`TartarugaVerde`, `TartarugaDePente`, `TartarugaDeCouro`) com custos diferenciados em conchas e posicionamento em slots livres da areia, inicializando orientação visual ao sul (`"south"`).
* **Read:** Clique em células ocupadas para inspeção de atributos (nível, dano, alcance, velocidade e valor de venda).
* **Update:** Aprimoramento de nível até o teto (`NIVEL_MAXIMO = 3`) via `evoluir()`, escalonando dano e atributos em troca de conchas.
* **Delete:** Venda de torres (`processarVenda`), liberando a célula para `LIVRE` e reembolsando 70% do custo acumulado de compra e melhorias.

### 3. Gerenciamento de Jogador e Perfis (`Jogador`, `GerenciadorJogador`)
* **Create:** Cadastro de perfis persistentes em `data/jogadores.txt` com parâmetros padrão e verificação de nomes duplicados.
* **Read:** Consulta individual (`buscarPerfil`) ou listagem completa (`listarPerfis`) de estatísticas acumuladas (vitórias, derrotas, conchas acumuladas).
* **Update:** Edição de título honorífico (`atualizarTitulo`), alteração de nome e consolidação de resultados após as partidas.
* **Delete:** Remoção de perfis individuais e limpeza da base de dados de jogadores.

### 4. Gerenciamento de Ondas de Dejetos (`GerenciadorOndas`)
* **Create:** Geração dinâmica de 4 ondas progressivas de resíduos (`LixoPlastico`, `LixoGarrafa`, `LixoRede`) com escalonamento de quantidade e velocidade.
* **Read:** Monitoramento em tempo real de inimigos ativos, fila de spawn e exibição da wave atual no HUD.
* **Update:** Reinício de onda após derrota (`reiniciarOndaAtual`), limpando resíduos ativos, restaurando a vida da praia ao valor pré-onda e reiniciando o percurso do rio.
* **Delete:** Eliminação de inimigos abatidos por ataques das tartarugas e finalização da onda ao liquidar todos os alvos.

### 5. Gerenciamento de Partidas Salvas - Save Game (`GerenciadorSaveGame`, `DadosPartida`, `TelaSaveGame`)
* **Create:** Salvamento do estado completo da partida através do botão "Salvar Jogo" no HUD da `TelaJogo`. Captura vidas, conchas, score, wave e serializa todas as torres presentes no tabuleiro com espécie, coordenadas `(linha, coluna)` e nível de upgrade.
* **Read:** Tela dedicada `TelaSaveGame` acessada via menu principal ("Carregar Jogo"), exibindo cartões visuais dos slots salvos e reconstituindo fielmente o tabuleiro, o jogador e a orientação das defesas.
* **Update:** Detecção de slots existentes com diálogo modal de confirmação para sobrescrever partidas salvas, além de método direto de atualização de progresso.
* **Delete:** Exclusão seletiva de saves (`excluirPartida`) e limpeza total (`excluirTodasPartidas`) com feedback gráfico.

---

## 4. Como Executar o Protótipo (Entrega Parcial)

A entrega parcial conta com uma classe principal executável (`Main.java`) que instancia os modelos de domínio e executa o ciclo completo de testes do CRUD de Ranking no terminal.

### Opção 1: Pela IDE (VS Code / Antigravity / Eclipse)
1. Abra a pasta do projeto `PDS_POO` no editor.
2. Abra o arquivo `src/br/ufv/ccf313/projeto/Main.java`.
3. Clique no botão **Run** que aparece logo acima do método `public static void main(String[] args)`.

### Opção 2: Pelo Terminal (PowerShell / Bash)
Na raiz da pasta `PDS_POO`, compile e execute:

```powershell
# 1. Compilar as classes
javac -d target/classes src/br/ufv/ccf313/projeto/model/*.java src/br/ufv/ccf313/projeto/service/*.java src/br/ufv/ccf313/projeto/Main.java

# 2. Executar o protótipo
java -cp target/classes br.ufv.ccf313.projeto.Main
```

---

## 5. Como Executar os Testes Unitários (JUnit 5)

As suítes de testes automatizados com cobertura JUnit 5 estão localizadas no pacote `src/br/ufv/ccf313/projeto/test/` e podem ser executadas em conjunto através da classe `Runner.java`:

### Testes do CRUD de Save Game (`GerenciadorSaveGameTest.java` - 11 testes):
* `testSalvarECarregarPartidaComRestauracao()`: Salva uma partida completa e valida a integridade na recuperação dos atributos.
* `testAtualizarPartidaExistente()`: Atualiza vidas, conchas e wave de um slot previamente gravado.
* `testCarregarPartidaInexistenteRetornaNull()`: Garante tratamento seguro e retorno `null` para slots não encontrados.
* `testListarMultiplasPartidasSalvas()`: Valida a listagem ordenada de múltiplos slots gravados no arquivo.
* `testAtualizarProgressoDireto()`: Atualização direcionada de dados de progresso no slot.
* `testAtualizarPartidaInexistenteFalha()`: Valida recusa ao tentar atualizar slot que não existe.
* `testSalvarERestaurarPartidaComTorresNoMapa()`: Serialização e deserialização das torres no tabuleiro (espécie, coordenadas e nível de upgrade).
* `testValidacaoSlotNuloOuVazio()`: Validação defensiva com `IllegalArgumentException` para nomes de slots inválidos.
* `testConversaoLinhaArquivoFormatoValidoEInvalido()`: Robustez no parsing de linhas válidas e tolerância contra linhas corrompidas.
* `testExcluirPartida()`: Exclusão unitária de um slot específico preservando os demais.
* `testExcluirTodasPartidas()`: Limpeza e reinicialização completa do arquivo de saves.

### Testes do CRUD de Ranking (`GerenciadorRankingTest.java` - 5 testes):
* `testAdicionarEOrdenarRanking()`: Inserção e ordenação automática decrescente por pontuação.
* `testBuscarRegistroExistenteENaoExistente()`: Consulta por nome de jogador cadastrado e tratamento de não cadastrado.
* `testAtualizarRegistro()`: Atualização de pontuação e ondas sobrevividas de um jogador existente.
* `testRemoverRegistro()`: Exclusão de registro e validação da redução do total cadastrado.
* `testNomeInvalido()`: Validação e tratamento de exceção (`IllegalArgumentException`) ao tentar cadastrar nomes vazios.

### Pela IDE ou Terminal:
Execute a classe `src/br/ufv/ccf313/projeto/test/Runner.java` para rodar todos os testes de todas as suítes e exibir o relatório consolidado no console.

---

## 6. Estrutura de Pacotes

```text
src/br/ufv/ccf313/projeto/
├── Main.java              # Ponto de entrada do jogo
├── model/                 # Classes de domínio e POJOs
│   ├── DadosPartida.java      # Modelo de dados de persistência do Save Game
│   ├── Jogador.java           # Estado do jogador (vida, conchas, score, wave)
│   ├── RegistroRanking.java   # Modelo de registro de recordes
│   ├── inimigo/               # Entidades de resíduos (Sacola, Garrafa, Rede)
│   ├── mapa/                  # Estrutura matricial do tabuleiro (Mapa, Celula)
│   └── tartaruga/             # Defensores (Verde, Couro, Pente, TorreTartaruga)
├── service/               # Regras de negócio e persistência
│   ├── GerenciadorSaveGame.java # CRUD de persistência de saves (saves.txt)
│   ├── GerenciadorRanking.java  # CRUD de pontuação e histórico (ranking.txt)
│   ├── GerenciadorCombate.java  # Motor de alcance e resolução de dano
│   └── GerenciadorOndas.java    # Controle de fluxo das waves
├── ui/                    # Interface gráfica em Java Swing
│   ├── TelaPrincipal.java     # Menu inicial animado com botões "Jogar", "Carregar Jogo" e "Ranking"
│   ├── TelaJogo.java          # Tabuleiro, HUD com botão "Salvar Jogo", combate e loops
│   ├── TelaSaveGame.java      # Painel temático com listagem, carregamento e exclusão de saves
│   └── TelaHistorico.java     # Visualização da tabela de classificação geral
└── test/                  # Suíte de testes automatizados (JUnit 5)
    ├── Runner.java                 # Executor mestre dos testes
    ├── GerenciadorSaveGameTest.java # 11 testes unitários do CRUD de Save Game
    ├── GerenciadorRankingTest.java  # 5 testes unitários do CRUD de Ranking
    ├── JogadorTest.java            # 8 testes de regras do jogador
    └── TorreTartarugaTest.java     # Testes de compra, upgrade e venda de torres
```