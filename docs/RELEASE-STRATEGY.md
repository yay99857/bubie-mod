# Estratégia de Releases e Multi-Versão (Dev)

> Registrado em 2026-12-05 com base nos dados reais do CurseForge e no custo de manutenção das 3 branches.

## 1. Regra Geral — Tronco na `1.21.1` + Ports por Marco

Não lançar as 3 versões de Minecraft para todo micro-patch (`X.Y.Z`):

- **Desenvolvimento contínuo e patches rápidos (`2.2.1`, `2.2.2`, …) → apenas `main` (`1.21.1` NeoForge):**
  - É a versão do **Bubie Pack** (`1801989`), onde tudo é validado junto com 200+ mods (`runPackGameTest`).
  - Reduz retrabalho, evita divergência entre branches e mantém iteração rápida.
- **Portar para `forge-1.20.1` e `mc-26.3` apenas em marcos (*minor/major*, ex.: `2.3.0`)** — ou em hotfix de crash grave que afete essas branches:
  - Acumula melhorias e correções estabilizadas na `1.21.1` e faz **uma única rodada de port + GameTests**.
  - Economiza ~60–70% do esforço repetitivo e entrega releases bem mais polidas nas outras versões.

## 1.1 Ritmo de Publicação — no máximo 1 release por semana

> Registrado em 2026-12-05. Motivo: da `1.0.0` (2026-11-20) à `2.5.0` (2026-12-05) saíram ~25 versões em 15 dias, 7 delas só em 05/12; a `2.3.1` desfez os chapéus de profissão no mesmo dia em que entraram (voltaram na `2.4.0`). Versão demais cansa quem joga e quem monta modpacks, enfileira aprovações no CurseForge e leva bug para o jogador.

- **No máximo 1 release (`Release`) por semana** no CurseForge. As mudanças se acumulam na `main` e saem juntas.
- **Fora do ciclo, só hotfix** de crash, perda de itens/inventário ou corrupção de save (`X.Y.Z`). Visual, texto, balanceamento e funcionalidade esperam o próximo ciclo.
- **Funcionalidade nova sai primeiro como `Beta`** no CurseForge (`X.Y.0-beta.N`, `releaseType: beta`). Vira `Release` depois de **pelo menos 3 dias** sem bug relevante. O Bubie Pack e os ports (`forge-1.20.1`, `mc-26.3`) só recebem a versão `Release`.
- **Antes de publicar:** além de `./gradlew build runGameTestServer` e `runPackGameTest`, **jogar** a versão no Bubie Pack (de preferência com amigos), abrindo cada tela que mudou. GameTest não pega layout de tela (ex.: o botão "Chapéu da profissão" sobreposto ao Cancelar na `2.5.0`).
- **Um changelog por ciclo:** uma lista curta de novidades da semana, que serve também para divulgar.
- **Não renumerar** versões já publicadas; a regra vale daqui para frente.

## 2. Prioridade por Mod

Baseline observada no CurseForge em 2026-12-05 (downloads recentes por versão de MC):

| Mod | Project ID | Total | Recentes `1.21.1` | Recentes `1.20.1` | Recentes `26.3` | Cadência recomendada |
|---|---:|---:|---:|---:|---:|---|
| **Bubie** | `1818331` | 476 | 49 | 54 | 20 | 3 versões em marcos `X.Y.0`; patches só na `1.21.1` |
| **Just Reactors** | `1833932` | 210 | 22 | 20 | 6 | 3 versões em marcos `X.Y.0`; patches só na `1.21.1` |
| **Base Blueprint** | `1809447` | 299 | 49 | 7 | 8 | Foco na `1.21.1`; portar só quando houver feature grande ou exigência do Bubie |
| **Voltaic Dynamics** | `1809423` | 299 | 44 | 6 | 12 | Foco na `1.21.1`; portar só em mudanças grandes |

**Por que manter `1.20.1` e `26.3` no Bubie (nos marcos)?**
- **`1.20.1` (Forge):** empata ou supera a `1.21.1` em downloads orgânicos pela grande base legada de modpacks Forge.
- **`26.3` (NeoForge):** volume menor hoje, mas quase sem concorrência nos filtros do CurseForge (boa descoberta orgânica e prepara o mod para a próxima migração).

## 3. Referência Técnica das Branches do Bubie

| Branch | Minecraft | Loader | JDK | CurseForge `gameVersions` |
|---|---|---|---|---|
| `main` | `1.21.1` | NeoForge | JDK 21 | `[11779, 10150, 9638, 9639]` |
| `mc-26.3` | `26.3` | NeoForge | JDK 25 | `[17045, 10150, 9638, 9639]` |
| `forge-1.20.1` | `1.20.1` | Forge | JDK 17 | `[9990, 7498, 9638, 9639]` |

> IDs de ambiente: `9638` = Client, `9639` = Server. Modloaders: `10150` = NeoForge, `7498` = Forge.

### Regras fixas de arquitetura
- **Zero dependência obrigatória de outros mods:** Bubie deve funcionar 100% em Minecraft vanilla (a Estação aceita redstone direto para carregar a barra interna de FE). Integrações (`Base Blueprint`, `Jade`, `FTB Teams`, cabos FE) são sempre opcionais e **nunca** `requiredDependency` no CurseForge.
- **Performance:** rodar `./gradlew build runGameTestServer` em toda branch antes de publicar (manter `PerfGameTests` saudável).
- **Nota sobre arquitetura futura:** se a manutenção de 3 branches ficar pesada, avaliar **Stonecutter** para unificar o código-fonte. Por enquanto, portar apenas em `X.Y.0` já resolve a maior parte do atrito.

## 4. Fluxo de Atualização no Bubie Pack (`1801989`)

Repositório: `/home/yay/minecraft-repos/bubie-pack`

1. Publicar primeiro a versão `1.21.1` do mod no CurseForge e aguardar aprovação pública (`tools/check_files.py` confirma via `api.cfwidget.com`).
2. Atualizar `pack/manifest.json` (versão do pack + novo `fileID`), `pack/mod-files.json`, `pack/overrides/config/bcc-common.toml`, `CHANGELOG.md` e `release-notes/<ver>.md`.
3. Commit + push em `origin/main`.
4. Rodar `tools/build.sh --server` e validar com `tools/prepare-pack-test.sh` + `./gradlew runPackGameTest` no `bubie-mod` (`main`, JDK 21).
5. Publicar o pack no CurseForge (`1801989`, `gameVersions: [11779, 10150]`), criar a GitHub Release (`v<ver>`) e anexar o server pack (`parentFileID`).
   - *Obs.:* o server pack (~418 MB por causa dos 210 `.jar` embutidos, especialmente `the_bumblezone` 80 MB e `L_Ender's Cataclysm` 70 MB) pode dar Cloudflare `524` no upload ao CurseForge; sempre conferir na aba *Files* antes de reenviar com `tools/release.sh --server-only <parentFileID>`.
