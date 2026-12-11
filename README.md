<p align="left">
  <img src="https://raw.githubusercontent.com/Horizon-Earth/.github/main/profile/assets/icones/globo.svg" width="48" height="48" alt="Ícone do HorizonSoftware">
</p>

# HorizonSoftware — Globo 3D

**Explore a Terra e consulte informações climáticas de diferentes lugares.** Aplicação desktop desenvolvida em Java e JavaFX 3D · versão **2.0.0**.

[Como executar](#como-executar) · [Funcionalidades](#funcionalidades) · [Documentação](docs/README.md) · [Horizon Earth](https://github.com/Horizon-Earth)

## Objetivo

Apresentar informações geográficas e climáticas em uma interface visual e interativa, facilitando a exploração de lugares e a consulta de condições ambientais.

## Funcionalidades

- Girar o globo com o mouse e aproximar ou afastar a câmera.
- Buscar cidades, estados e países.
- Posicionar no globo o local encontrado.
- Consultar condições climáticas atuais e previsão para os próximos sete dias.
- Exibir avisos estimados a partir da previsão. Esses avisos são informativos e não substituem alertas oficiais.
- Manter até cinco lugares consultados recentemente.
- Exibir marcadores visuais relacionados a ocorrências de desastres naturais.

## Demonstração visual

![Mockup do HorizonSoftware com o globo e o painel de clima](docs/ui-ux/mockups/V.final.jpeg)

<sub>A imagem acima é um mockup de interface, não uma captura de tela de execução.</sub>

## Tecnologias utilizadas

- **Java 17**
- **JavaFX 21** para a interface e a cena 3D
- **Maven** para gerenciamento e execução do projeto
- **Gson** para leitura e gravação dos dados locais em JSON
- **Open-Meteo** para dados meteorológicos e consultas relacionadas

## Como executar

### Requisitos

- JDK 17 ou superior.
- Maven instalado.
- Conexão com a internet para consultar lugares e dados meteorológicos.

### Execução pelo terminal

Clone o repositório e execute os comandos na pasta raiz:

~~~bash
git clone https://github.com/Horizon-Earth/HorizonSoftware.git
cd HorizonSoftware
mvn clean compile javafx:run
~~~

Na primeira execução, o Maven fará o download das dependências necessárias.

### Execução pelo Eclipse

1. Abra o Eclipse.
2. Selecione **File → Import → Existing Maven Projects**.
3. Escolha a pasta clonada.
4. Aguarde a importação das dependências.
5. Execute o objetivo Maven `clean compile javafx:run`.

## Dados e persistência local

O projeto não utiliza MySQL. O histórico de lugares recentes é armazenado localmente em `~/.horizon-earth/recentes.json`. A aplicação cria esse arquivo quando registra uma consulta.

A pasta [database/](database/README.md) reúne a documentação do formato de dados e um arquivo JSON de exemplo. Não há script SQL para executar.

## Organização do repositório

~~~text
HorizonSoftware/
├── README.md
├── LICENSE
├── .gitignore
├── pom.xml
├── src/          # Código-fonte Java
├── resources/    # Ícones, imagens e recursos usados pela aplicação
├── database/     # Documentação e exemplo do histórico local em JSON
├── docs/         # UML, diagramas, wireframes, mockups e apresentações
└── support/      # Materiais de apoio
~~~

## Documentação

- [Visão geral da documentação](docs/README.md)
- [Código-fonte e pacotes](src/README.md)
- [Diagrama de classes](docs/uml/README.md)
- [Fluxo e arquitetura](docs/diagrams/README.md)
- [Interface, wireframes e mockups](docs/ui-ux/README.md)
- [Dados e persistência local](database/README.md)
- [Recursos visuais e créditos](resources/README.md)
- [Materiais de apoio](support/README.md)
- [Roteiro da apresentação](docs/presentations/README.md)

## Equipe

Projeto desenvolvido pela equipe **Horizon Earth**. Consulte os [integrantes e suas funções no perfil da organização](https://github.com/Horizon-Earth#equipe).

## Versões anteriores

<details>
<summary>Ver a evolução do projeto</summary>

| Versão | Nome | O que mudou |
| :--- | :--- | :--- |
| V.2.0.0 (atual) | Planeta mais bonito | Cena 3D aprimorada, marcação de lugares e camada visual para ocorrências de desastres. |
| V.1.4.0 | Busca por país e cidade e novo fundo | A busca passou a encontrar países e cidades, e a cena ganhou um novo fundo. |
| V.1.3.0 | Busca de lugares e clima real | Busca de lugares e clima real do local escolhido. |
| V.1.2.0 | Câmera orbital e movimento suave | Câmera que orbita o planeta e movimentos mais suaves. |
| V.1.0.0 | Globo com mapa-múndi | O mapa-múndi foi aplicado à esfera, que virou um globo. |
| V.0.2.0 | Esfera com iluminação | A esfera ganhou iluminação na cena. |
| V.0.1.0 | Esfera básica | Primeira versão: uma esfera 3D em JavaFX. |

</details>

## Créditos e licença

Os dados meteorológicos são fornecidos pelo [Open-Meteo](https://open-meteo.com/en/docs). A textura da Terra e os demais recursos externos possuem seus créditos registrados na documentação do projeto. Os materiais próprios seguem a [licença MIT](LICENSE).
