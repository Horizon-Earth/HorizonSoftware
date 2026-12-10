<img src="https://raw.githubusercontent.com/Horizon-Earth/.github/main/profile/assets/icones/guia.svg" width="34" height="34" alt="">

# Modelagem UML

[HorizonSoftware](../../README.md) · [Documentação do projeto](../README.md)

Recorte das classes usadas na busca, posicionamento e previsão.

```mermaid
classDiagram
    Main --|> Application
    Main ..> BarraBusca
    Main ..> CameraOrbital
    Main ..> PainelClima
    Main ..> ServicoGeocodificacao
    Main ..> ServicoClima
    Main ..> AvaliadorRisco
    BarraBusca ..> HistoricoBuscas
    HistoricoBuscas --> Local
    ServicoGeocodificacao ..> ResultadoBusca
    ResultadoBusca --> Local
```
