<img src="https://raw.githubusercontent.com/Horizon-Earth/.github/main/profile/assets/icones/guia.svg" width="34" height="34" alt="">

# Arquitetura e fluxos

[HorizonSoftware](../../README.md) · [Documentação do projeto](../README.md)

Acompanhe o fluxo do programa do início ao resultado.

```mermaid
flowchart LR
    A["Pessoa digita na BarraBusca"] --> B["ServicoGeocodificacao consulta Open-Meteo"]
    B --> C["Pessoa escolhe um Local"]
    C --> D["Câmera e marcador localizam o ponto"]
    C --> E["HistoricoBuscas grava os recentes"]
    C --> F["ServicoClima busca clima e previsão"]
    F --> G["AvaliadorRisco deriva os avisos"]
    G --> H["PainelClima exibe os resultados"]
```
