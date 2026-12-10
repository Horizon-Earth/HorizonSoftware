# Fluxo da busca e da consulta de clima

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
