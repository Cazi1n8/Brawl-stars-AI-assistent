# Brawl Assistant AI

Aplicativo Android de apoio tático para Brawl Stars.

## Recursos desta primeira compilação
- Seleção manual de Brawler, modo e tipo de mapa.
- Orientações estratégicas gerais por modo e terreno.
- Histórico local de até 30 partidas.
- Interface em português e tema gamer escuro.

## Limites
Esta versão não reconhece automaticamente personagens ou mapas pela câmera, não prevê trajetórias com visão computacional e não controla o jogo. Não usa mira automática, desvio automático, leitura de memória nem modificação do Brawl Stars.

## Gerar APK
O GitHub Actions compila automaticamente em cada push na branch `main` e também permite execução manual. O arquivo `app-debug.apk` fica nos artefatos da execução concluída.

Requisitos locais: JDK 17, Android SDK 35 e Gradle 8.9 ou compatível com Android Gradle Plugin 8.7.3.
