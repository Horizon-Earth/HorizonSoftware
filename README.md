# Horizon Earth — Aplicação integrada (v3.0.3)

Aplicação desktop JavaFX que reúne os três projetos da equipe em um único programa: autenticação de usuários, exploração do globo 3D e agenda de contatos.

## O que está integrado
- LoginSystem: cadastro e login local, sessão do usuário e autenticação Google opcional com OAuth 2.0/PKCE.
- HorizonSoftware: globo 3D, busca de cidades/países, clima atual, previsão de sete dias e marcadores.
- Agenda de Contatos: cadastro, pesquisa, edição e remoção de contatos.

O login é a porta de entrada. Depois de autenticar, o usuário chega a uma única janela com as abas Globo 3D e Agenda de contatos. A opção Sair encerra a sessão e retorna à tela de autenticação.

## Para executar o aplicativo
O pacote distribuído contém as dependências Java, JavaFX e o banco local H2. Não é necessário instalar MySQL, Docker, Maven, configurar senhas de banco ou executar scripts SQL.

Único requisito externo: Java Runtime (JRE) 17 ou superior instalado no computador.

Para o arquivo `.jar` rodar, vá em **Actions** no repositório e baixe:
- `horizon-earth-3.0.3-Linux` no caso de macOS/Linux
- `horizon-earth-3.0.3-windows` para Windows

Depois do download, extraia o arquivo (se necessário), abra um terminal na pasta onde está o arquivo e execute:

Windows
```bash
java -jar horizon-earth-3.0.3.jar
```

Linux / macOS
```bash
java -jar horizon-earth-3.0.3.jar
```

Use o pacote gerado para o mesmo sistema operacional do computador. O CI publica um JAR para Windows e outro para Linux, pois o JavaFX inclui componentes nativos específicos da plataforma.

## Banco de dados automático
No primeiro uso, o aplicativo cria automaticamente as tabelas de login e de contatos. Os dados ficam salvos localmente na pasta do usuário:
- Windows: `%USERPROFILE%\.horizon-earth\data`
- Linux: `~/.horizon-earth/data`

O banco é persistente: fechar e abrir o programa novamente não apaga contas nem contatos. Não há servidor externo para configurar.

Os arquivos em `database/login/` e `database/agenda/` documentam a estrutura criada pelo próprio aplicativo. Não precisam ser executados manualmente.

## Login com Google (opcional)
O cadastro e o login tradicionais funcionam sem configurar serviços externos. A autenticação Google é opcional e exige credenciais OAuth 2.0 próprias do tipo Aplicativo para computador (Desktop). Sem essas credenciais, basta usar usuário e senha.

## Globo e dados meteorológicos
A pesquisa de locais e a consulta meteorológica precisam de conexão com a internet. O banco local, o cadastro, o login tradicional e a Agenda não precisam de internet depois que o JAR e o Java estiverem disponíveis.

## Testes e geração do JAR (desenvolvimento)
Para compilar e executar os testes automatizados:
```bash
mvn --batch-mode clean verify
```

O arquivo é gerado em:
```text
target/horizon-earth-3.0.3.jar
```

O smoke test valida classes, recursos e a inicialização real das tabelas do banco empacotado:
```bash
java -jar target/horizon-earth-3.0.3.jar --smoke-test
```

Resultado esperado:
```text
HORIZON_DATABASE_OK
HORIZON_SMOKE_TEST_OK
```

## Estrutura principal
```text
src/main/java/
├── br/edu/principal/                 # Aplicação e globo 3D
├── loginsystem/                      # Autenticação, sessão e banco local
└── com/mycompany/agendacontatos/     # Agenda de contatos

resources/
├── icons/                            # Ícones do login e do Horizon
├── images/                           # Imagens
├── style.css                         # Estilo do login
└── com/mycompany/agendacontatos/     # FXML, CSS e imagens da Agenda

database/
├── login/                            # Documentação do esquema de usuários
└── agenda/                           # Documentação do esquema de contatos
```
