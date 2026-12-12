# Identidade visual e padrões da interface

[HorizonSoftware](../../README.md) · [Interface e experiência de uso](README.md)

## Escopo

Este documento registra os padrões que já aparecem na interface do globo 3D: barra de busca, lista de locais e painel de clima. Os valores foram conferidos nas classes `BarraBusca` e `PainelClima`; portanto, não são uma paleta inventada para o projeto.

A tela de autenticação e a Agenda de contatos são módulos integrados de outros projetos. Seus estilos próprios não são redefinidos por este guia.

## Direção visual

- **Estilo:** interface escura, tecnológica e limpa.
- **Superfícies:** azul-marinho profundo, com cartões ligeiramente mais claros.
- **Texto:** branco azulado para conteúdo principal e azul acinzentado para informações secundárias.
- **Destaques:** azul para interação e informação; verde, âmbar e vermelho para níveis de risco.
- **Forma:** cantos arredondados em campos, cartões e listas.
- **Composição:** globo como área principal; busca flutuante e painel lateral de clima que aparece após selecionar um local.

## Paleta de cores observada

| Função | HEX | Uso |
| :--- | :--- | :--- |
| Fundo do painel | `#0E1D3F` | Fundo principal do painel de clima |
| Cartão e lista | `#14264D` | Cartões, lista de resultados e campo de busca |
| Borda principal | `#243A6A` | Divisórias e contornos |
| Borda/interação | `#2C4478` | Campo de busca, lista e item selecionado |
| Texto principal | `#EAF2FF` | Títulos e informações importantes |
| Texto secundário | `#9FB0CF` | Subtítulos, detalhes e ações discretas |
| Texto de apoio | `#8190AD` | Texto de orientação do campo de busca |
| Destaque azul | `#6FA8FF` | Coordenadas e títulos de seção |
| Risco baixo | `#4ADE80` | Indicador verde |
| Risco médio | `#FFB547` | Indicador âmbar |
| Risco alto | `#FF6B4A` | Indicador vermelho |

A barra de busca usa também um fundo translúcido equivalente a `rgba(20, 38, 77, 0.92)`.

## Tipografia

A implementação define tamanhos e pesos por componente, mas não fixa uma família tipográfica: o JavaFX usa a fonte padrão do sistema (`Font.font(null, ...)`).

- Títulos de local: 28 px, negrito.
- Temperatura principal: 46 px, negrito.
- Texto do campo de busca: 15 px.
- Conteúdo e detalhes: entre 12 e 15 px.
- Créditos e informações auxiliares: 11 px.

Não declarar uma família específica como padrão enquanto ela não estiver configurada no código.

## Componentes e comportamento

- **Busca:** campo arredondado, altura aproximada de 46 px e largura de 440 px; sugere locais após a digitação e apresenta recentes/populares quando acionado vazio.
- **Resultados:** lista azul-marinho, com títulos de seção em azul e item selecionado destacado.
- **Painel de clima:** largura fixa de 320 px; aparece depois da seleção de um local.
- **Cartão de clima atual:** fundo de cartão, borda discreta e cantos arredondados.
- **Riscos:** cores semânticas para baixo, médio e alto; o texto acompanha o indicador.
- **Estados:** carregamento, erro com opção de tentar novamente e dados carregados.

## Limites e pendências

- Este guia documenta o que está implementado no módulo do globo; não estabelece uma identidade visual nova para LoginSystem ou Agenda.
- Não há família tipográfica própria configurada no código analisado.
- O mockup de referência deve ser tratado como proposta visual, não como captura da aplicação em execução.
