# Persistência local do HorizonSoftware

O globo não usa MySQL. O único dado persistido pelo módulo é a lista de lugares recentes, em `~/.horizon-earth/recentes.json`. Clima e previsão vêm do Open-Meteo e não são gravados nesse arquivo.

- [Modelo conceitual (DER adaptado ao JSON)](DER/README.md)
- [Modelo lógico (DL)](DL/README.md)
- [Exemplo e inspeção do arquivo](scripts/README.md)
