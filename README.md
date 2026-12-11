# Horizon Earth — Aplicação integrada

Aplicação desktop JavaFX que reúne os três projetos da equipe em um único programa: autenticação de usuários, exploração do globo 3D e agenda de contatos.

## O que está integrado

- **LoginSystem:** cadastro e login local, sessão do usuário e autenticação Google opcional com OAuth 2.0/PKCE.
- **HorizonSoftware:** globo 3D, busca de cidades/países, clima atual, previsão de sete dias e marcadores.
- **Agenda de Contatos:** cadastro, pesquisa, edição e remoção de contatos.

O login é a porta de entrada. Depois de autenticar, o usuário chega a uma única janela com as abas **Globo 3D** e **Agenda de contatos**. A opção **Sair** encerra a sessão e retorna à tela de autenticação.

## Requisitos

- JDK 17 ou superior.
- Maven 3.8 ou superior.
- MySQL 8 ou superior em execução.
- Conexão com a internet para busca geográfica, dados meteorológicos e login Google.

## Preparar os bancos de dados

Os dois bancos foram mantidos separados para preservar os esquemas originais e evitar migrações destrutivas.

Crie o banco e a tabela do LoginSystem:

```bash
mysql -u root -p < database/login/schema.sql
```

Crie a estrutura da Agenda:

```bash
mysql -u root -p < database/agenda/schema.sql
```

### Configurar o LoginSystem

Copie `resources/db.properties.example` para `resources/db.properties` e preencha os valores do seu MySQL. O arquivo real é ignorado pelo Git e não deve ser publicado.

É possível sobrescrever as propriedades por variáveis de ambiente:

- `LOGINSYSTEM_DB_URL`
- `LOGINSYSTEM_DB_USER`
- `LOGINSYSTEM_DB_PASSWORD`

### Configurar a Agenda

A Agenda aceita as variáveis:

- `AGENDA_DB_URL` (padrão: `jdbc:mysql://localhost:3306/agenda_contatos`)
- `AGENDA_DB_USER` (padrão: `root`)
- `AGENDA_DB_PASSWORD`

Para compatibilidade com a versão anterior da Agenda, `DB_SENHA` continua sendo aceita como alternativa para a senha.

### Login com Google (opcional)

Copie `resources/google.properties.example` para `resources/google.properties` e configure as credenciais OAuth 2.0 do tipo **Aplicativo para computador (Desktop)**. Sem essas credenciais, o login local continua disponível. Nunca publique o Client Secret.

## Executar durante o desenvolvimento

Na raiz do projeto:

```bash
mvn clean javafx:run
```

## Testar e gerar o JAR

Executar os testes e construir o artefato:

```bash
mvn clean verify
```

O JAR integrado é gerado em:

```text
target/horizon-earth-3.0.0.jar
```

Executar o JAR:

```bash
java -jar target/horizon-earth-3.0.0.jar
```

O JAR empacota as dependências Java e os recursos do projeto. Como JavaFX inclui bibliotecas nativas específicas do sistema operacional, use o artefato produzido para o mesmo sistema em que ele será executado. O fluxo de CI gera artefatos separados para Windows e Linux.

A verificação de empacotamento usada pelo CI pode ser executada manualmente:

```bash
java -jar target/horizon-earth-3.0.0.jar --smoke-test
```

O teste de fumaça verifica se classes e recursos essenciais dos três módulos estão presentes no JAR. Ele não substitui um teste visual da interface nem uma validação de conexão com os bancos.

## Testes automatizados

```bash
mvn test
```

Os testes unitários da Agenda não exigem MySQL. O teste de interface original só é habilitado quando a variável `DISPLAY` está definida e requer ambiente gráfico e banco de dados preparado.

## Estrutura principal

```text
src/main/java/
├── br/edu/principal/                 # Aplicação e globo 3D
├── loginsystem/                      # Autenticação e sessão
└── com/mycompany/agendacontatos/     # Agenda de contatos

resources/
├── icons/                            # Ícones do login e do Horizon
├── images/                           # Imagens
├── style.css                         # Estilo do login
└── com/mycompany/agendacontatos/     # FXML, CSS e imagens da Agenda

database/
├── login/                            # Schema e migração do LoginSystem
└── agenda/                           # Schema da Agenda
```

## Observações operacionais

- O login e a Agenda usam bancos distintos: `loginsystem` e `agenda_contatos`.
- O globo e a consulta meteorológica não dependem do MySQL.
- O histórico de lugares recentes continua em `~/.horizon-earth/recentes.json`.
- O login Google é opcional; o login local não depende da configuração OAuth.
- As credenciais reais ficam fora do controle de versão.
