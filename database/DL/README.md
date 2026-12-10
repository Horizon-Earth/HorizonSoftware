# Modelo lógico do histórico em JSON

O arquivo é um vetor UTF-8 de objetos do tipo `Local`. A posição zero é a busca mais recente.

| Campo | Tipo | Uso |
| --- | --- | --- |
| `nome` | texto | Nome do lugar; o carregamento ignora registros sem nome. |
| `estado`, `pais` | texto opcional | Complementam o rótulo, quando disponíveis. |
| `latitude`, `longitude` | número | Coordenadas utilizadas no mapa e na identificação de lugares semelhantes. |

Ao registrar um lugar, o código remove duplicatas com diferença menor que 0,01° em cada coordenada, coloca o novo no início e limita a lista a cinco. Não há chave, tabela ou DDL.
