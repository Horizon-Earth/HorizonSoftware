# Horizon Earth — Globo 3D (V.2.0.0)

Globo 3D interativo da Terra em JavaFX. A pessoa busca uma cidade, um estado ou um país, a câmera voa até o lugar e o painel mostra o clima de agora, a previsão de 7 dias e os riscos dos próximos dias.

## O que já funciona
- Esfera 3D com textura de satélite da NASA (Blue Marble)
- Oceano com brilho e continentes foscos
- Nuvens, halo de atmosfera e céu estrelado ao fundo
- Câmera orbital: arrastar o mouse gira o planeta e o scroll dá zoom
- Busca de cidades, estados e países, com sugestões de cidades populares
- Cidades pesquisadas recentemente ficam salvas no computador
- Marcador no lugar escolhido e voo da câmera até ele
- Painel com o clima de agora e a previsão de 7 dias (só aparece depois que um lugar é escolhido)
- Avisos de risco com base na previsão dos próximos dias
- Base para registrar desastres no globo (terremoto, tempestade, incêndio, vulcão, enchente e seca)

## Tecnologias
- Java 17 e JavaFX 21.0.2
- Gson, para ler as respostas em JSON das APIs e guardar as cidades recentes
- Maven com o javafx-maven-plugin
- Open-Meteo, para a busca de lugares e o clima

## Estrutura do código

```text
src/main/java/br/edu/principal/
├── Main.java
├── globo/      Cena 3D: planeta, câmera, atmosfera e marcadores
├── modelo/     Dados: lugares, clima, previsão, avisos e desastres
├── servico/    APIs, avaliação de risco e histórico de buscas
└── visao/      Interface: barra de busca, painel de clima e ícones
```

## Como rodar no Eclipse
1. `File > Import... > Maven > Existing Maven Projects` e escolha a pasta que contém o `pom.xml`.
2. Botão direito no projeto > `Run As > Maven build...` (com os três pontinhos).
3. No campo **Goals**, digite: `clean compile javafx:run`
4. Clique em **Run**. Na primeira vez o Maven baixa o JavaFX, então precisa de internet.

Pelo terminal: `mvn clean compile javafx:run`

Requer Java 17 ou superior. A busca de lugares e o clima também precisam de internet.

## Imagens (resources/images)
- `earth_texture.jpg` — mapa-múndi equirretangular (4096x2048), NASA Blue Marble
- `earth_specular.png` — mapa de brilho (branco = oceano brilhante)
- `clouds.png` — camada de nuvens
- `stars.jpg` — céu estrelado, gerado para o projeto

Todas são opcionais: sem elas o programa roda com cores simples.

## Histórico de versões

| Versão | Nome | O que mudou |
| :--- | :--- | :--- |
| V.2.0.0 (atual) | Planeta mais bonito | Planeta mais bonito, marcador no lugar certo e base do histórico de desastres. |
| V.1.4.0 | Busca por país e cidade e novo fundo | A busca passou a encontrar países e cidades, e a cena ganhou um novo fundo. |
| V.1.3.0 | Busca de lugares e clima real | Busca de lugares e clima real do local escolhido. |
| V.1.2.0 | Câmera orbital e movimento suave | Câmera que orbita o planeta e movimentos mais suaves. |
| V.1.0.0 | Globo com mapa-múndi | O mapa-múndi foi aplicado na esfera, que virou um globo. |
| V.0.2.0 | Esfera com iluminação | A esfera ganhou iluminação na cena. |
| V.0.1.0 | Esfera básica | Primeira versão: uma esfera 3D em JavaFX. |

## O que falta (próximos passos)
- Abrir o globo pelo menu do [LoginSystem](https://github.com/Horizon-Earth/LoginSystem). O globo é executado de forma independente na versão atual.
- Histórico de desastres (a base já foi criada na V.2.0.0)
- População e notícias por país

## Equipe

Projeto livre de POO da [Horizon Earth](https://github.com/Horizon-Earth), IFCE Campus Maranguape.

## Créditos
Clima e busca de lugares: Open-Meteo.com.
Textura da Terra: NASA Visible Earth (Blue Marble), domínio público.

---

<!-- estrutura-guia:inicio -->
## 🗂️ Organização do repositório

As pastas abaixo separam as responsabilidades do projeto. Abra uma delas para ver seus arquivos, suas subpastas e o estado do conteúdo.

| Pasta | O que você encontra |
| :--- | :--- |
| 🗄️ [database/](database/README.md) | Modelagem e estrutura do banco de dados; reúne DER, diagrama lógico e scripts SQL. |
| 📚 [docs/](docs/README.md) | Documentação produzida pela equipe sobre este projeto. Materiais externos de consulta pertencem a support/. |
| 🎨 [resources/](resources/README.md) | Recursos consumidos pela aplicação durante sua execução, como imagens, ícones, FXML e CSS. Documentos de consulta pertencem a support/. |
| 💻 [src/](src/README.md) | Código-fonte da aplicação, organizado em pacotes e classes. |
| 🧰 [support/](support/README.md) | Materiais externos e auxiliares usados como apoio ao desenvolvimento. |

### Arquivos da raiz

| Arquivo | Finalidade |
| :--- | :--- |
| [.gitignore](.gitignore) | Arquivos locais e gerados que o Git deve ignorar. |
| [LICENSE](LICENSE) | Condições de uso e distribuição sob a licença MIT. |
| [pom.xml](pom.xml) | Dependências, compilação e execução do projeto Maven. |

**Execução:** abra a raiz como projeto Maven e use `mvn clean compile javafx:run`. Fontes em `src/main/java/`; texturas em `resources/images/`.
<!-- estrutura-guia:fim -->
