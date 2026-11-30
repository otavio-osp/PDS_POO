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

## 3. Planejamento das 5 Funcionalidades Completas (CRUD)

O sistema contempla 5 funcionalidades completas com operações de Create, Read, Update e Delete:

1. **Gerenciamento de Ranking e Recordes** *(Implementada e Aprimorada)*: Cadastrar pontuação, consultar Top 10 ordenado decrescente, atualizar pontuação de jogadores existentes e excluir registros. Aprimorado com leitura linha a linha tolerante a falhas, higienização de strings e gravação segura com `flush()`.
2. **Gerenciamento de Torres no Tabuleiro** *(Implementada)*: Comprar/posicionar tartarugas em slots livres, consultar propriedades no grid, realizar upgrade (até Nível 3) e vender/remover unidades com reembolso.
3. **Gerenciamento de Jogador e Perfis** *(Planejada)*: Cadastro de jogador, consulta de estatísticas, edição de preferências e exclusão de perfil.
4. **Gerenciamento de Ondas de Dejetos** *(Implementada)*: Criação e configuração de ondas progressivas, consulta de inimigos da onda, escalonamento de dificuldade e reinício de ondas.
5. **Gerenciamento de Partidas Salvas (Save Game)** *(Implementada)*: CRUD completo para salvar estado completo da partida (slot, jogador, vidas, conchas, score, wave e posicionamento/evolução de todas as torres no tabuleiro) em arquivo de texto (`data/saves.txt`), listar slots salvos, atualizar/sobrescrever progresso e excluir partidas salvas via `GerenciadorSaveGame` e tela interativa `TelaSaveGame`.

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