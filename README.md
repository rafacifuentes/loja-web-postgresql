# Loja Web — PostgreSQL, Filters, Listeners e GitHub Codespaces

**Disciplina:** Programação para Web I  
**Tecnologias:** Java 17, Java EE 8 / Servlet 4.0 (`javax.servlet`), JSP, JSTL, JDBC, PostgreSQL 16, Maven, Tomcat 9 e Docker Compose.

**Aluno:** Joao Rafael Cifuentes

## Descrição

Aplicação didática de e-commerce. Os usuários fazem login consultando o PostgreSQL; os produtos também são carregados do banco. O carrinho permanece na `HttpSession` sob o atributo `carrinho`. O usuário pode revisar o checkout e confirmar a compra. O pedido e seus itens são gravados em uma única transação JDBC; o carrinho somente é removido da sessão depois do `commit`.

O projeto mantém o layout verde e responsivo das atividades anteriores.

## Requisitos

- GitHub Codespaces com Docker-in-Docker habilitado pelo `.devcontainer/devcontainer.json`.
- Docker Engine e Docker Compose.
- PostgreSQL 16 (iniciado pelo Compose).
- Java 17 e Maven (incluídos na imagem do Codespaces).
- Tomcat 9 (executado no container da aplicação; compatível com Servlet 4.0 / `javax.servlet`).

## Executar no GitHub Codespaces

1. Abra o repositório no GitHub e crie/abra um Codespace na branch `main`.
2. No terminal, entre na pasta do projeto:

   ```bash
   cd /workspaces/loja-web-postgrelsql
   ```

3. Inicie o PostgreSQL e a aplicação:

   ```bash
   docker compose up --build -d
   ```

4. Confira os serviços:

   ```bash
   docker compose ps
   ```

   O serviço `postgres` deve ficar `healthy` e `loja-web` deve ficar `Up`.

5. Confira o endpoint local:

   ```bash
   curl -I http://localhost:8080/loja-web-sessao/
   ```

6. Na aba **PORTS** do Codespaces, deixe a porta **8080 como Public**. A porta **5432 do PostgreSQL deve permanecer Private**. Abra a URL encaminhada e acrescente `/loja-web-sessao/` ao final.

## Executar localmente com Docker

Com Docker Desktop iniciado, na raiz do projeto:

```bash
docker compose up --build -d
docker compose ps
```

Acesse `http://localhost:8080/loja-web-sessao/`.

Para parar sem apagar os dados do banco:

```bash
docker compose down
```

Para apagar também o volume de dados (recria o banco do zero na próxima execução):

```bash
docker compose down -v
```

## Banco de dados

O arquivo `database/loja_web.sql` cria as tabelas:

- `usuario` — `id`, `nome`, `email`, `senha`, `ativo`;
- `produto` — `id`, `nome`, `descricao`, `preco`, `ativo`, `icone`;
- `pedido` — `id`, `usuario_id`, `data_hora`, `total`;
- `pedido_item` — `id`, `pedido_id`, `produto_id`, `quantidade`, `preco_unitario`.

As chaves estrangeiras ligam pedido ao usuário e cada item ao pedido e produto. O PostgreSQL recebe o script automaticamente na primeira criação do volume `dados-postgres`.

### Credenciais de teste

| Usuário | E-mail | Senha |
|---|---|---|
| Carlos Lima | `carlos@loja.com` | `123456` |
| Ana Beatriz Santos | `ana@loja.com` | `123456` |

As senhas em texto simples são exclusivamente didáticas para corresponder ao exercício e aos dados de teste. Em uma aplicação real, devem ser armazenadas usando hash seguro.

## Endpoints principais

| Método | Endpoint | Descrição | Acesso |
|---|---|---|---|
| GET | `/` | Página principal | Público |
| GET/POST | `/login` | Exibe login e autentica | Público |
| POST | `/logout` | Invalida a sessão | Público |
| GET | `/produtos` | Lista produtos ativos do PostgreSQL | Autenticado |
| GET | `/carrinho` | Exibe carrinho da sessão | Autenticado |
| POST | `/carrinho/itens` | Adiciona produto ao carrinho | Autenticado |
| DELETE | `/carrinho/itens?id={id}` | Remove item do carrinho | Autenticado |
| DELETE | `/carrinho` | Limpa carrinho | Autenticado |
| GET | `/checkout` | Apresenta resumo para confirmação | Autenticado |
| POST | `/pedidos` | Grava pedido e itens em transação | Autenticado |
| GET | `/pedidos` | Lista pedidos do usuário | Autenticado |
| GET | `/pedidos?id={id}` | Exibe confirmação do pedido | Autenticado |

## Filtros e listeners

- `EncodingFilter` é mapeado primeiro em `/*` e configura UTF-8.
- `AutenticacaoFilter` é executado depois e protege `/produtos`, `/carrinho`, `/carrinho/*`, `/checkout`, `/pedidos` e `/pedidos/*`. Obtém a sessão com `getSession(false)` e redireciona usuários anônimos para `/login`.
- `AppContextListener` registra `inicioAplicacao` e testa conexão PostgreSQL ao iniciar a aplicação.
- `SessionCounterListener` atualiza `sessoesAtivas` no `ServletContext` com sincronização para concorrência.

## Como testar

1. Abra `/login` e autentique com uma das contas de teste.
2. Confirme que e-mail/senha inválidos são rejeitados.
3. Acesse `/produtos` e verifique os produtos do PostgreSQL.
4. Em uma janela anônima, tente acessar `/produtos`, `/carrinho`, `/checkout` ou `/pedidos`: deve redirecionar para `/login`.
5. Na sessão autenticada, adicione produtos ao carrinho e confira quantidades e subtotais.
6. Acesse `/checkout`, confira nome, e-mail, itens e total, então clique em **Confirmar pedido**.
7. A aplicação deve gravar `pedido` e `pedido_item` usando transação JDBC. O carrinho é limpo apenas após sucesso; em caso de erro, ocorre rollback e o carrinho permanece.
8. Confira `Meus pedidos` em `/pedidos`.
9. Faça logout e confirme que a sessão é invalidada.
10. Abra a página principal e confira `inicioAplicacao` e `sessoesAtivas` no rodapé.

### Conferir pedido diretamente no PostgreSQL

```bash
docker compose exec postgres psql -U loja_user -d loja_web -c "SELECT * FROM pedido ORDER BY id DESC;"
docker compose exec postgres psql -U loja_user -d loja_web -c "SELECT * FROM pedido_item ORDER BY id DESC;"
```

## Observações técnicas

- O acesso JDBC está centralizado em `ConnectionFactory`.
- `UsuarioDAO`, `ProdutoDAO` e `PedidoDAO` concentram as consultas e gravações.
- Nenhuma JSP executa SQL.
- `Connection` é criada e fechada em cada operação DAO; não é armazenada na sessão nem no contexto.
- A gravação de pedido e itens usa `commit()` e `rollback()` na mesma conexão.
