# Diagrama de classes do globo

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
