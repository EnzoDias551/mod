# Tom's Wireless Plus (Minecraft 26.3, Fabric)

Versão 1.5.0. Ainda NÃO compilada nem testada em jogo.

## Gerar o .jar pelo GitHub (sem instalar nada)
1. Crie um repositório no GitHub e envie o conteúdo desta pasta (incluindo `.github`).
2. Aba Actions > build > aguarde > baixe o artefato `mod-jar`.
   Se der erro, copie o log e me envie.

Ou no PC, com JDK 25 e Gradle 9.8.2: `gradle build` (saída em `build/libs`).

## Instalar
Coloque na pasta `mods`: este jar, Tom's Simple Storage (Fabric 26.3-2.12.2) e Fabric API.

## Usar
Agachado, clique com o controle no terminal para vincular. Depois clique no ar ou aperte B.
Se houver vários controles no inventário, a tecla B usa o primeiro encontrado.

## Teste (num mundo de teste)
- [ ] Os dois itens aparecem no criativo, com textura e nome
- [ ] Abre a 5000 blocos de distância no Overworld e mostra os itens
- [ ] Controle do Overworld é recusado no Nether
- [ ] Controle Dimensional abre no Nether e no End
- [ ] Tela continua aberta por mais de 1 minuto

## Autocrafting
Não use junto com o Fabricate.

1. Encoste o **Crafter** num cabo, conector ou terminal da rede do Tom (precisa ter um Inventory Connector).
2. Clique com um **Padrão** em branco para abrir a tela. Shift+clique nos ingredientes, aperte a seta e retire o padrão pronto.
3. Coloque o padrão num Crafter.
4. No terminal do Tom, os itens **com brilho** são craftáveis: clique e escolha a quantidade.

### Modo Máquina
O Crafter manda os ingredientes para o bloco encostado nele e traz o resultado.
- O padrão tem que estar no Crafter encostado naquela máquina (um tipo de máquina por Crafter).
- A máquina não pode encostar nos baús do estoque.
- Fornalha: o resultado aparece sozinho e o carvão sai do estoque.
- Outras máquinas: clique no espaço do resultado com o item no cursor (a quantidade do cursor é a quantidade produzida).

- Cada Crafter faz um pedido por vez. Fechar o mundo esquece o pedido (os itens não somem).
- Padrões usam exatamente o item gravado.

## Ponte Quântica (como o terminal quântico do AE2)
Liga várias redes do Tom's Storage em uma só, sem cabo.
1. Coloque uma ponte encostada em cada rede (cabo, conector, terminal etc.). Cada rede precisa ter um Inventory Connector.
2. Com o **Vinculador Quântico**, clique numa ponte (ele copia ou cria o canal) e depois nas outras. Todas as pontes do mesmo canal formam uma rede só. Pode ter quantas quiser.
3. Agachado + clique numa ponte tira o canal dela. Agachado + clique no ar esquece o canal do Vinculador. Clicar na ponte sem item mostra o canal.

**Básica:** mesma dimensão, qualquer distância, mas as duas áreas precisam estar carregadas.

**Upgrade Dimensional:** clique com ele numa ponte. Essa ponte passa a funcionar entre dimensões (as DUAS pontas precisam ter o upgrade) e mantém a área em volta carregada (3x3 chunks), mesmo sem ninguém por perto.
- A base inteira precisa caber nessa área. Se for maior, use `/forceload add` no resto.
- Não use `/forceload` nos mesmos chunks de uma ponte com upgrade: ao quebrar a ponte, esses chunks são liberados.
- Entre dimensões, o terminal vê e usa os itens da outra base, mas os Crafters da outra base não aparecem. Dentro da mesma dimensão, tudo se junta.

## Testar
- [ ] Duas bases, mesmo canal: o terminal de uma mostra os itens da outra (pode levar uns 2 segundos)
- [ ] Três pontes no mesmo canal
- [ ] Com upgrade nas duas: Overworld <-> Nether
- [ ] Ir para longe (ou sair do mundo e voltar): as bases continuam ligadas
- [ ] Quebrar a ponte devolve o upgrade e separa as redes
- [ ] A tela de padrão abre e os botões funcionam
- [ ] Papoula -> corante e corante + lã -> lã vermelha; pedir a lã pelo terminal sem ter corante
- [ ] Ferro bruto em modo Máquina com fornalha encostada
- [ ] Clicar num item com brilho não tira nada do estoque de graça
- [ ] Quebrar o Crafter devolve os padrões

As texturas dos controles são derivadas do Tom's Simple Storage (licença MIT inclusa).

## Leitor Somente Retirada (v1.6)
Bloco que mostra os itens de um baú no Terminal e deixa retirar, mas **nunca insere** nada nele.
1. Coloque o Leitor encostado no baú e encostado num cabo (ou conector) da rede, que precisa ter um Inventory Connector.
2. O baú NÃO pode encostar no Inventory Connector, em Trims nem em outros baús que a rede enxergue; senão ele entra como baú normal.
3. Clique no Leitor para ver quantos inventários ele enxerga.
