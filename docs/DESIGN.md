# Bubie: aparência

O Bubie é o mascote do bubie.gg refeito em blocos no estilo do Minecraft. As texturas são geradas por
`tools/gen_textures.py` com esta paleta; o modelo é Java puro (`BubieModel`), sem GeckoLib.

## Forma
- **Cabeça:** monitor CRT creme, mais largo que alto e maior que o corpo. Na frente, uma tela escura rebaixada e um
  "queixo" com um LED âmbar.
- **Rosto:** desenhado na tela numa camada emissiva, então brilha no escuro. As expressões trocam só essa textura.
- **Corpo:** moletom preto com capuz caído nas costas, cordões e bolso canguru.
- **Braços, mãos, pernas e pés:** creme e curtos.
- **Tamanho:** cerca de 0,9 bloco de altura e 0,6 de largura; passa em portas e túneis de 1×2.

## Paleta
| Parte | Cores |
|---|---|
| Casco creme | `#FFF9EE` luz, `#F3E7D5` base, `#DDCBB2` sombra, `#BFA586` sombra funda |
| Membros | `#F7EEE1`, `#E2D2BC` |
| Brilho âmbar | `#FFE6B0`, `#F4BF69`, `#C98F3A` |
| Moletom preto | `#4C4547`, `#38333A`, `#29252B`, `#736B6C` (cordões), `#1B181E` (contorno) |
| Tela | cinza-grafite, cerca de `#2A2629` |

## Expressões
| Estado | Rosto |
|---|---|
| Parado | olhos de pontinho, boca reta |
| Feliz (carinho, tarefa concluída) | olhos `^^`, sorriso |
| Trabalhando | olhos focados |
| Problema (inventário cheio, sem ferramenta, sem baú) | `404`, com um balão de aviso |
| Bateria fraca | olhos fechados, "z" piscando |
| Machucado | olhos `><` |

## Animações
Sem partes que se separam: só o corpo inteiro sobe (o pulo de comemorar); fora isso, uma parte só afunda na de baixo.
Ao ser colocado no chão a tela liga como uma TV antiga e, com a vida a zero, desliga do mesmo jeito. Os sons são
notas do bloco musical, sem arquivos de som próprios.
