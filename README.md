<div align="center">

# Publicação
**API REST em Java para criar publicações e consultar comentários com cache e tolerância a falhas**

![Java 17](https://img.shields.io/badge/Java-17-22324A?style=flat-square)
![Spring Boot 3.1.1](https://img.shields.io/badge/Spring_Boot-3.1.1-397A35?style=flat-square)
![MongoDB 8.0](https://img.shields.io/badge/MongoDB-8.0-00684A?style=flat-square)
![Redis](https://img.shields.io/badge/Redis-cache-B3261E?style=flat-square)
![Resilience4j](https://img.shields.io/badge/Resilience4j-Circuit_Breaker-5048A4?style=flat-square)

[Execução local](#execução-local) · [API](#api) · [Demonstração](#demonstração) · [Resiliência](#resiliência) · [Testes](#testes)

</div>

## Como funciona

A API guarda o título, a imagem e o texto de cada publicação no MongoDB. A listagem lê apenas os documentos salvos. Ao abrir uma publicação pelo ID, a API também busca os comentários. Essa separação evita uma chamada externa por item na listagem.

```mermaid
flowchart LR
    A[Cliente] --> B[API Spring Boot]
    B --> C[(MongoDB)]
    B -->|Detalhe por ID| D[CommentService]
    D -->|Consulta e grava| E[(Redis)]
    D -->|Sem comentários no cache| F[OpenFeign]
    F --> G[Serviço de comentários · WireMock]
    style B fill:#123047,color:#fff,stroke:#38bdf8
    style D fill:#10463f,color:#fff,stroke:#34d399
```

O MapStruct converte as requisições em objetos de domínio e entidades. O Spring Data persiste as publicações na coleção `publications`. O cliente OpenFeign chama `GET /comments/{publicationId}` e o WireMock simula esse serviço durante o desenvolvimento.

## Execução local

Use **JDK 17**, Git, Docker com Compose v2 e curl. O Maven Wrapper baixa o Maven na primeira execução. Os comandos abaixo usam Bash e devem ser executados na raiz do projeto. No Windows, use WSL ou substitua `./mvnw` por `.\mvnw.cmd` no PowerShell e adapte os comandos de shell.

### 1. Obtenha o código

```bash
git clone https://github.com/marcoavfcc01121979/publicacao.git
cd publicacao
java -version
docker compose version
docker info
```

Confirme que o Docker está em execução e que seu usuário tem acesso ao daemon.

### 2. Inicie os bancos

```bash
docker compose up -d
docker compose ps
docker compose exec redis redis-cli ping
docker compose exec mongodb mongosh -u root -p example --authenticationDatabase admin --quiet --eval 'db.runCommand({ping: 1})'
```

Aguarde o Redis responder `PONG` e o MongoDB retornar `ok: 1`. O primeiro início pode levar alguns segundos.

### 3. Inicie o simulador de comentários

```bash
docker run -d --rm --name publicacao-wiremock \
  -p 127.0.0.1:8082:8080 \
  -v "$PWD/wiremock/mappings:/home/wiremock/mappings:ro" \
  wiremock/wiremock:3.13.3

curl -i http://localhost:8082/comments/6b2ee4d550ef3c2471619ea7
```

Espere um HTTP 200 com um comentário de João. O [mapeamento de exemplo](wiremock/mappings/comments.json) atende somente a esse ID. A seção de demonstração mostra como associar a resposta a uma publicação nova.

### 4. Execute a aplicação

```bash
./mvnw spring-boot:run
```

Deixe o processo aberto. Em outro terminal, na pasta do projeto, execute os exemplos a seguir.

## API

| Método | Rota | Resposta de sucesso |
| --- | --- | --- |
| POST | `/api/v1/publications` | 201 sem corpo |
| GET | `/api/v1/publications` | 200 com uma lista, inicialmente `[]` |
| GET | `/api/v1/publications/{id}` | 200 com a publicação e os comentários disponíveis |

```bash
API=http://localhost:8080/api/v1/publications
curl -i -X POST "$API" \
  -H 'Content-Type: application/json' \
  -d '{"title":"Diário de viagem","imageUrl":"https://example.com/praia.jpg","text":"Amanhecer em Fortaleza."}'

curl -sS "$API"
```

Os campos `title` e `text` são obrigatórios e devem conter texto. `imageUrl` é opcional. Copie o `id` da publicação na listagem, pois o POST não devolve o identificador. Também é possível importar a [coleção do Postman](Publicacao.postman_collection.json).

## Demonstração

### Consulte um comentário e confira o cache

No mesmo terminal, substitua o valor de `ID` pelo identificador copiado. O primeiro comando curl registra uma resposta temporária no WireMock para a nova publicação.

```bash
ID='cole-o-id-aqui'
curl -i -X POST http://localhost:8082/__admin/mappings \
  -H 'Content-Type: application/json' \
  --data-binary "$(sed "s/6b2ee4d550ef3c2471619ea7/$ID/g" wiremock/mappings/comments.json)"

curl -sS "$API/$ID"
docker compose exec redis redis-cli HGET 'comments:' "$ID"
```

Exemplo de resposta da API, com ID ilustrativo.

```json
{
  "id": "6b2ee4d550ef3c2471619ea7",
  "title": "Diário de viagem",
  "imageUrl": "https://example.com/praia.jpg",
  "text": "Amanhecer em Fortaleza.",
  "comments": [
    { "author": "João", "text": "Muito bom o curso do DevDeOlho" }
  ]
}
```

### Simule uma indisponibilidade

```bash
docker stop publicacao-wiremock
curl -i "$API/$ID"
```

Se o Redis contiver a lista preenchida, a consulta continuará retornando o comentário. Isso demonstra um acerto de cache. Para observar a falha externa, crie outra publicação e consulte o novo ID com o simulador desligado. Para restaurar o serviço, repita o passo 3 e registre novamente os mapeamentos temporários.

## Resiliência

O Resilience4j protege o método `CommentService.getComments`, incluindo a leitura do cache. Uma lista vazia provoca nova chamada externa. O Redis guarda os resultados no hash `comments:`, com um campo por ID e sem expiração configurada.

| Parâmetro do circuito `comments` | Valor |
| --- | --- |
| Janela de avaliação | 10 chamadas |
| Mínimo para avaliação | 5 chamadas |
| Limite de falhas | 50% |
| Critério de lentidão | Acima de 2 segundos |
| Limite de chamadas lentas | 50% |
| Espera em estado aberto | 10 segundos |
| Chamadas permitidas em estado semiaberto | 3 |

Com o circuito aberto, o fallback consulta diretamente o Redis. Se não houver valor, o campo `comments` pode ser omitido. Se o próprio Redis estiver indisponível, o fallback também pode falhar. As mudanças de estado aparecem nos logs da aplicação.

## Configuração local

| Componente | Endereço padrão | Onde ajustar |
| --- | --- | --- |
| API | `localhost:8080` | Variável `SERVER_PORT` |
| MongoDB | `localhost:27017` · banco `circuit-breaker` | [application.yml](src/main/resources/application.yml) |
| Redis | `localhost:6379` | [RedisConfig.java](src/main/java/com/marcoavfcc/publicacao/config/RedisConfig.java) |
| Comentários | `http://localhost:8082` | Variável `CLIENT_COMMENTS_URL` |

> [!IMPORTANT]
> O [Compose](docker-compose.yml) usa credenciais de demonstração do MongoDB e Redis sem senha. A API não exige autenticação. Mantenha este ambiente local e revise credenciais, acesso e tratamento de erros antes de expor o serviço.

## Testes

```bash
./mvnw test
./mvnw clean package
java -jar target/publication-0.0.1-SNAPSHOT.jar
```

A suíte verifica a inicialização do contexto Spring e a preservação dos campos na inserção. O último comando executa o pacote gerado. Pare a instância anterior com Ctrl+C antes de usá-lo.

<details>
<summary><strong>Diagnóstico de problemas</strong></summary>

- **404 na API** — confirme o ID na listagem. Para publicação inexistente, a resposta inclui `timestamp`, `status`, `message` e `path`.
- **404 no WireMock** — verifique a URL registrada e o ID. Reiniciar o contêiner remove os mapeamentos temporários.
- **500 ao consultar** — confira a conexão com os bancos e os logs. O tratador genérico também pode responder 500 para erros de validação.
- **Porta ocupada** — confira `docker ps` e as instâncias Java em execução. Atualize os endereços dos clientes se alterar as portas.

</details>

## Encerramento

Pare a aplicação com Ctrl+C e execute os comandos abaixo. O volume do MongoDB preserva as publicações entre execuções.

```bash
docker stop publicacao-wiremock
docker compose down
```
