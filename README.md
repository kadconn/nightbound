# Nightbound — Fabric 1.21.1 (Java 21)

Mod sobrenatural: vampiros, lobisomens e caçadores. **Fase 2 (base + sistema de habilidades).**

## Como compilar
1. Instale o JDK 21.
2. Na pasta do projeto: `gradle wrapper --gradle-version 8.10` (uma vez) e depois `./gradlew build`
   (ou abra a pasta no IntelliJ IDEA e importe como projeto Gradle).
3. O .jar sai em `build/libs/`. Para testar: `./gradlew runClient`.
4. Para regenerar texturas/sons/JSON: `python3 tools/gen_assets.py` (Pillow, numpy, ffmpeg).

## O que já existe
- **Origem do jogador** (humano / vampiro / lobisomem / caçador), salva no jogador e sincronizada com o cliente.
  Ao entrar pela 1ª vez: 2% vampiro, 2% lobisomem. `/nightbound race <origem>` e `/nightbound blood <0-100>` (op).
- **Habilidades (tecla K):** pontos ganhos ao matar mobs hostis (1) e Vampiros/Lobisomens (3). 9 habilidades por origem,
  incluindo avançadas com pré-requisito: **Daywalker** (vampiro: imunidade ao sol), Elo Lunar, Maestria em Prata.
- **Vampiro:** O capacete NÃO protege do sol; só as habilidades Resistência ao Sol / Daywalker. Barra de sangue (HUD), queima ao sol (capacete protege), visão noturna, força/velocidade/regeneração
  enquanto alimentado, fraqueza e dano ao zerar. Mordida: agachado + mão vazia em uma criatura.
- **Lobisomem:** buffs à noite, mais fortes na lua cheia.
- **Caçador:** Instinto de Caçador (destaca criaturas da noite a 16 blocos), imune a maldições.
- **Mobs:** Vampiro (cura ao morder, "pisca" para as costas do alvo, queima ao sol) e Lobisomem (salto, fúria <50% de vida
  com uivo, some ao amanhecer). Ambos podem infectar jogadores humanos.
- **Itens:** Espada de Prata, Estaca de Madeira, Frasco de Sangue, Presa, Pelo, Prata Bruta, Barra de Prata, ovos de spawn.
- **Bloco/Estrutura de mundo:** Minério de Prata (geração no Overworld). Crafts e fundição.
- **Ficha** (tecla K), HUD de sangue, 9 sons sintetizados, texturas próprias, tradução EN/PT-BR.

## Ainda NÃO existe (próximas fases)
Criação de ficha ao entrar (tela com personalização de corpo), modelos 3D/animações próprias (os mobs usam o
modelo humanoide com textura própria), bosses com fases, estruturas (vilas/castelos), conquistar vila, cura da
maldição, mais itens/comidas, partículas/efeitos customizados.
