<p align="center"><img src="src/main/resources/bubie_logo.png" width="128" alt="Bubie"></p>

# Bubie

O Bubie é um robozinho ajudante (tela CRT creme, moletom preto). Ele segue você, carrega itens e, com uma tarefa,
trabalha sozinho e guarda tudo num baú. Não depende de nenhum outro mod.

| Branch | Minecraft | Loader |
|---|---|---|
| `main` | 1.21.1 | NeoForge |
| `mc-26.3` | 26.3 | NeoForge |
| `forge-1.20.1` | 1.20.1 | Forge |

| | |
|---|---|
| ![Três Bubies](docs/screenshots/portrait.png) | ![Pedreira com escada](docs/screenshots/quarry.png) |
| ![Editor](docs/screenshots/editor.png) | ![Menu: tarefa](docs/screenshots/menu_job.png) |

## Como começar
1. Crie um **Bubie** e clique no chão para ligar. Ele passa a ser seu.
2. Com a **Prancheta do Bubie**, dê Shift + clique num baú (ou numa Estação) e depois clique no Bubie.
3. No menu do Bubie (clique direito), escolha a tarefa, dê uma ferramenta e redstone e clique em **Trabalhar**.

Sem área marcada, ele trabalha num raio em volta do baú (ajustável no menu). Para uma área exata, clique em dois cantos
com a Prancheta antes de entregá-la. Shift + clique com a mão vazia guarda o Bubie no inventário com tudo o que ele tem.

## Tarefas
| Tarefa | O que faz |
|---|---|
| **Lenhador** | Derruba árvores inteiras e replanta a muda. Não mexe em casas |
| **Escavador** | Areia, cascalho, terra e argila, em camadas |
| **Pedreira** | Escava a área deixando uma escada nas paredes. Tampa água e lava antes |
| **Fazendeiro** | Colhe e replanta plantações, cana, cacto, abóbora, melancia e outras |
| **Pecuarista** | Tosquia ovelhas, ordenha vacas, alimenta casais para reproduzir |
| **Minerador** | Veios de minério expostos ou túneis com ramificações (tag `c:ores`) |
| **Coletor** | Junta os itens do chão na área |
| **Guarda** | Enfrenta monstros com a arma que você der (deixa creepers em paz) |
| **Entregador** | Recolhe itens de baús e fornalhas, ou organiza baús com Molduras |
| **Construtor** | Constrói uma Planta de Base bloco por bloco (precisa do mod Base Blueprint) |
| **Boneco** | Boneco de treino: aguenta qualquer golpe e registra o dano |

Um Bubie novo não tem tarefa: ele só te segue ou fica parado até você escolher uma na aba Tarefa. Vários Bubies na mesma área dividem o trabalho. Cada tarefa tem um chapéu próprio, que o editor pode esconder.

## Itens
| Item | Receita |
|---|---|
| **Bubie** | cobre, vidraça, cobre / cobre, HD vazio, cobre / redstone, lã preta, redstone |
| **HD** (18 espaços) | ferro, redstone, ferro / redstone, ouro, redstone / ferro, redstone, ferro |
| **SSD** (36 espaços) | quartzo, ouro, quartzo / redstone, diamante, redstone / quartzo, ouro, quartzo |
| **Prancheta do Bubie** | _, redstone, _ / papel, graveto, papel / papel, papel, papel |
| **Estação do Bubie** | cobre, vidraça, cobre / redstone, baú, redstone / ferro, ferro, ferro |
| **Estação Sem Fio** | _, tocha de redstone, _ / cobre, vidraça, cobre / cobre, bússola, cobre |
| **Chips** | pepitas de ouro e redstone em volta de: açúcar (velocidade), bússola (alcance), funil (ímã), alto-forno (fundição), bloco de cobre (eficiência), diamante (programa) |

- **Drives:** a carga do Bubie fica no HD ou SSD. Tirando o drive, a carga vai junto.
- **Chips** (4 espaços): Velocidade, Alcance, Ímã, Fundição, Eficiência e Programa. Chips iguais somam.
- **Estação:** casa do Bubie. Carrega com FE ou redstone, guarda 27 pilhas e mostra onde estão os Bubies dela.
- **Estação Sem Fio:** vinculada a uma Estação (Shift + clique), mostra os Bubies e abastece a Estação (botão Abastecer) de qualquer lugar.

## Regras
- **Energia:** um pó de redstone dá 5 minutos de trabalho, um bloco 45. Carvão não serve.
- **Não morre:** jogadores não o machucam e, com a vida a zero, ele desliga e vira item sem perder nada.
- Quebra blocos em nome do dono, então proteções como FTB Chunks valem para ele.
- Usa a ferramenta do slot dele, com encantamentos, e para antes de ela quebrar. Se houver ferramenta melhor no armazenamento para o bloco, troca sozinho.
- **Mostrar no mundo:** no menu, a câmera voa em 3D em volta do Bubie para você escolher o baú, desenhar a área e o túnel do Minerador.
- **Câmera do Bubie:** veja pelos olhos dele, ao vivo, no menu ou na Estação Sem Fio. **Esc** volta.
- **Ícone 3D:** o item Bubie mostra o próprio Bubie, com cores, roupa, chapéu e ferramenta.
- **Demo:** `/bubie demo` e depois `/bubie demo confirm` (precisa de cheats) montam uma vila de teste com um Bubie em cada tarefa. Use num mundo descartável.

## Configuração
Servidor: `serverconfig/bubie-server.toml` (limite por jogador, energia, velocidade, tamanho da área, Estação carregar
chunks, `advancedJobsNeedChip` e outras). Cliente: `config/bubie-client.toml`.

## Desenvolvimento
| Comando | O que faz |
|---|---|
| `./gradlew build` | Gera `build/libs/bubie-<versão>.jar` |
| `./gradlew runClient` | Abre o jogo com o mod |
| `./gradlew runGameTestServer` | Roda os GameTests |
| `tools/prepare-pack-test.sh` e `./gradlew runPackGameTest` | Os mesmos testes com os mods do Bubie Pack |
| `python tools/gen_textures.py` | Gera as texturas |

Regras do código, branches e ciclo de versões: [CONTRIBUTING.md](CONTRIBUTING.md). Aparência e paleta:
[docs/DESIGN.md](docs/DESIGN.md). Bugs e sugestões: [issues](https://github.com/yay99857/bubie-mod/issues).

## Licença
[MIT](LICENSE).
