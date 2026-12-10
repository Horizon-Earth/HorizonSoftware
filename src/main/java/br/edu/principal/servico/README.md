<img src="https://raw.githubusercontent.com/Horizon-Earth/.github/main/profile/assets/icones/globo.svg" width="34" height="34" alt="">

# Serviços e consultas

[HorizonSoftware](../../../../../../../README.md) · [Ponto de entrada e pacotes](../README.md)

Regras e serviços da aplicação: consultas às APIs, avaliação de risco e dados guardados no computador.

## Arquivos e finalidade

| Arquivo | Finalidade |
| :--- | :--- |
| [ClienteHttp.java](ClienteHttp.java) | Cliente HTTP usado pelos serviços para chamar as APIs. |
| [ServicoGeocodificacao.java](ServicoGeocodificacao.java) | Busca de cidades pelo nome. |
| [ServicoClima.java](ServicoClima.java) | Consulta do clima atual e da previsão. |
| [AvaliadorRisco.java](AvaliadorRisco.java) | Transforma a previsão dos próximos dias em avisos de risco. |
| [HistoricoBuscas.java](HistoricoBuscas.java) | Guarda as cidades pesquisadas recentemente. |
| [CidadesPopulares.java](CidadesPopulares.java) | Lista de cidades sugeridas na busca. |
