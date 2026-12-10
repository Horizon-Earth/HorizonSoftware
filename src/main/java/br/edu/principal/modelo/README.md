<img src="https://raw.githubusercontent.com/Horizon-Earth/.github/main/profile/assets/icones/globo.svg" width="34" height="34" alt="">

# Modelos de dados

[HorizonSoftware](../../../../../../../README.md) · [Ponto de entrada e pacotes](../README.md)

Dados da aplicação: lugares, clima, previsão, avisos de risco e desastres. Só guardam informação, sem tela e sem acesso à internet.

## Arquivos e finalidade

| Arquivo | Finalidade |
| :--- | :--- |
| [Local.java](Local.java) | Lugar escolhido: nome, estado, país, latitude e longitude. |
| [Clima.java](Clima.java) | Clima atual de um lugar. |
| [Previsao.java](Previsao.java) | Clima de agora junto com a previsão dos próximos dias. |
| [PrevisaoDia.java](PrevisaoDia.java) | Previsão de um único dia. |
| [CodigoTempo.java](CodigoTempo.java) | Interpretação do código de tempo devolvido pela API. |
| [ResultadoBusca.java](ResultadoBusca.java) | Lugares encontrados em uma busca e o aviso que acompanha o resultado. |
| [Aviso.java](Aviso.java) | Aviso de risco com nível, título e detalhe. |
| [NivelRisco.java](NivelRisco.java) | Níveis de risco: baixo, médio e alto. |
| [Desastre.java](Desastre.java) | Ocorrência de desastre natural. |
| [TipoDesastre.java](TipoDesastre.java) | Tipos de desastre e a cor de cada um no mapa. |
