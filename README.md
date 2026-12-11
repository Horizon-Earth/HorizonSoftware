<img src="https://raw.githubusercontent.com/Horizon-Earth/.github/main/profile/assets/icones/globo.svg" width="48" height="48" alt="">

# HorizonSoftware · Globo 3D

**Explore a Terra e consulte o clima de um lugar.** Projeto desktop em JavaFX 3D · versão **2.0.0**.

[Como executar](#como-executar) · [Documentação](docs/README.md) · [Roteiro da apresentação](docs/presentations/README.md) · [Horizon Earth](https://github.com/Horizon-Earth)

## O que dá pra fazer

- Arrastar para girar o globo e usar a roda do mouse para aproximar.
- Buscar uma cidade, um estado ou um país. O globo aponta o local encontrado e guarda até cinco escolhas recentes.
- Ver o clima atual, a previsão de sete dias e avisos estimados a partir da previsão. Eles não substituem alertas oficiais.

O histórico de buscas ajuda a retomar as últimas cidades consultadas. O globo também possui uma camada de marcadores coloridos para representar ocorrências de desastres naturais.

![Mockup do HorizonSoftware com o globo e o painel de clima](docs/ui-ux/mockups/V.final.jpeg)

## Como executar

Você precisa de **JDK 17 ou superior** e **Maven**. Na raiz do repositório, rode:

```bash
mvn clean compile javafx:run
```

No Eclipse, importe como **Existing Maven Project** e execute os objetivos Maven `clean compile javafx:run`. Na primeira execução o Maven baixa dependências. A busca de lugares e a previsão também precisam de internet.

## Onde encontrar cada coisa

- [Código Java](src/main/java/br/edu/principal/README.md): globo, modelos de dados, serviços e tela.
- [Histórico local](database/README.md): modelo dos locais recentes em JSON. Não exige MySQL.
- [Fluxo da consulta de clima](docs/diagrams/README.md) e [diagrama de classes](docs/uml/README.md).
- [Texturas e créditos](resources/images/README.md) e [documentos de apoio](support/README.md).

## Versões anteriores

<details>
<summary>Ver a evolução do projeto</summary>

| Versão | Nome | O que mudou |
| :--- | :--- | :--- |
| V.2.0.0 (atual) | Planeta mais bonito | Cena 3D aprimorada, marcação de lugares e camada visual para ocorrências de desastres. |
| V.1.4.0 | Busca por país e cidade e novo fundo | A busca passou a encontrar países e cidades, e a cena ganhou um novo fundo. |
| V.1.3.0 | Busca de lugares e clima real | Busca de lugares e clima real do local escolhido. |
| V.1.2.0 | Câmera orbital e movimento suave | Câmera que orbita o planeta e movimentos mais suaves. |
| V.1.0.0 | Globo com mapa-múndi | O mapa-múndi foi aplicado na esfera, que virou um globo. |
| V.0.2.0 | Esfera com iluminação | A esfera ganhou iluminação na cena. |
| V.0.1.0 | Esfera básica | Primeira versão: uma esfera 3D em JavaFX. |

</details>

[Licença MIT](LICENSE) para os materiais próprios. Dados do [Open-Meteo](https://open-meteo.com/en/docs) e textura da Terra do acervo [NASA Visible Earth](https://visibleearth.nasa.gov/).
