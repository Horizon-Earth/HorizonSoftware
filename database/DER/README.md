<img src="https://raw.githubusercontent.com/Horizon-Earth/.github/main/profile/assets/icones/dados.svg" width="34" height="34" alt="">

# Diagrama entidade-relacionamento (DER)

[HorizonSoftware](../../README.md) · [Dados e persistência](../README.md)

O diagrama representa o arquivo JSON usado no código. Não há tabelas SQL nem relacionamento com o banco dos outros módulos.

```mermaid
erDiagram
    HISTORICO_LOCAL ||--o{ LOCAL : "registra até cinco"
    LOCAL {
        string nome
        string estado
        string pais
        double latitude
        double longitude
    }
```

O índice da lista indica a ordem de uso. `Desastre` é um modelo do código, não uma entidade persistida nesse histórico.
