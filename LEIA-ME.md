# Traveler's Backpack Extras 0.2.0 (Minecraft 26.3, Fabric)

Ainda NÃO compilado nem testado em jogo.

Precisa de: Traveler's Backpack 11.4.8 e Fabric API 0.167.0 ou mais nova.

## Upgrades de pilha
- x2: blank + 4 blocos de ferro (em cruz)
- x4: x2 + 4 blocos de ouro
- x8: x4 + 4 blocos de diamante
- x16: x8 + 4 lingotes de netherita
- Infinito (1 bilhão por espaço): x16 no centro, 4 estrelas do Nether nos cantos, núcleo pesado em cima,
  3 blocos de netherita nos outros lados

ATENÇÃO: antes de REMOVER este addon (ou trocar a versão do Traveler's), esvazie as pilhas grandes.
Sem o addon a mochila não sabe ler as quantidades e os itens podem ser perdidos.
Faça backup do mundo antes de testar.

## Testar as pilhas (com itens que você não se importe de perder)
- [ ] Juntar mais de 64, sair do mundo e voltar: a quantidade continua
- [ ] Quebrar a mochila colocada no chão e recolocar: a quantidade continua
- [ ] Shift+clique, clique direito e tecla 1-9 numa pilha grande: nada some nem duplica
- [ ] Botões de organizar e transferir
- [ ] Funil colocando e tirando itens da mochila no chão
- [ ] Não deixa remover o upgrade com pilhas grandes

## Gerar o .jar
Envie o conteúdo desta pasta (incluindo `.github` e `libs`) para um repositório NOVO no GitHub,
abra Actions > build e baixe `mod-jar`. Se der erro, mande o log.

## Upgrades (receitas usam o Upgrade em Branco do Traveler's)
- Compactação: blank + 2 pistões + redstone
- Reabastecimento: funil + blank + 2 redstone
- Depósito: liberador + blank + 2 redstone
- Troca de Ferramenta: espada de ferro + blank + picareta de ferro + redstone

Restock, Depósito e Troca de Ferramenta só funcionam com a mochila equipada nas costas.

## Testes (mundo de teste)
- [ ] O jogo abre e os 4 itens aparecem na aba do Traveler's, com textura e nome
- [ ] Cada upgrade entra na mochila, abre a aba, aceita filtro e sai
- [ ] 9 lingotes viram bloco; item com nome não é compactado
- [ ] Mochila cheia: compactar não some com nada
- [ ] Agachado + mão vazia no baú (simples e duplo): guarda e puxa
- [ ] Bater em pedra, terra, madeira e num mob troca a ferramenta
- [ ] Sair e voltar ao mundo mantém os filtros

O ícone dos upgrades é derivado do Upgrade em Branco do Traveler's Backpack (LGPL).
O jar em `libs` é o Traveler's Backpack, de Tiviacz1337 (LGPL), usado só para compilar.
