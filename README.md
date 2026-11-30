# Sistema de Chamados de TI

**Disciplina:** Linguagem de Programação II · **Atividade:** Unidade 03 · **Professor:** Jerffeson Gomes Dutra

| Integrante | Matrícula |
|---|---|
| ARTHUR LUCAS COSTA CIRIÁCO DA SILVA | 20250030524 |
| ARTHUR WHEBSTER DE BRITO SILVA | 20250041205 |
| GUSTAVO HENRIQUE DE SOUSA SOBRAL | 20250037249 |
| JOSE VINICIUS DE LIMA | 20250067720 |

**Repositório:** https://github.com/gustavossobral/trabalho-lp2

---

## Como rodar

### Pré-requisitos
- JDK 17 ou superior
- MySQL 8 rodando em `localhost:3306`
- Python 3 (só para servir o frontend; pode ser trocado pelo Live Server do VS Code)

### 1. Backend (porta 8081)
O banco `chamados_ti` e as tabelas são criados automaticamente na primeira execução.

1. Confira o usuário do MySQL em `backend/src/main/resources/application.properties` (padrão: `root`).
2. Defina a senha do MySQL na variável de ambiente `DB_PASSWORD`.
   - **Terminal:**
     ```bash
     cd backend
     export DB_PASSWORD='sua_senha'
     ./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
     ```
   - **IntelliJ:** abra o projeto, faça o link do `backend/pom.xml` como projeto Maven, adicione `DB_PASSWORD=sua_senha` em *Run → Edit Configurations → TrabalhoApplication → Environment variables* e rode `TrabalhoApplication`.
3. A API sobe em `http://localhost:8081`. A documentação interativa (Swagger) fica em `http://localhost:8081/swagger-ui.html`. Para usar os endpoints protegidos no Swagger, faça o login em `POST /usuarios/login`, copie o `token` e cole no botão **Authorize**.

### 2. Frontend (porta 5500)
```bash
cd frontend
python3 -m http.server 5500
```
Acesse **http://localhost:5500**. O frontend precisa ser servido por HTTP; abrir o `index.html` direto do disco faz o navegador bloquear as chamadas à API (CORS).

### 3. Primeiro acesso
Na primeira execução, quando o banco ainda não tem nenhum técnico, a aplicação cria um técnico inicial:

| Matrícula | Senha | Perfil |
|---|---|---|
| `admin` | `admin123` | TECNICO |

As credenciais podem ser trocadas em `app.tecnico-inicial.matricula` e `app.tecnico-inicial.senha` no `application.properties`.

### 4. Testes
```bash
cd backend
./mvnw test
```
São 24 testes: o fluxo completo pelos services, o polimorfismo das entidades e a autorização pela API. Eles usam um banco H2 em memória (`backend/src/test/resources/application.properties`), então não dependem do MySQL.

### Roteiro para demonstração
1. Entre como `admin` / `admin123` (técnico).
2. Em **Solicitantes**, **Equipamentos** e **Peças**, cadastre ao menos um registro de cada. Use **Editar** para mostrar a alteração.
3. Clique em **Sair** e entre como o solicitante cadastrado. O menu mostra só **Chamados** e **Meus dados**.
4. Abra um incidente e uma requisição. Na requisição, clique em **Aprovar custo**.
5. Saia e entre de novo como técnico. Em **Chamados**, clique em **Assumir** e depois em **Gerar OS**.
6. Em **Ordens de serviço**, adicione uma peça (o estoque é baixado), informe o laudo e feche a OS (o valor total é calculado).
7. Volte em **Chamados** e clique em **Concluir**.

---

## Tecnologias

| Camada | Tecnologia |
|---|---|
| Backend | Java 17, Spring Boot 4 (Web MVC, Data JPA, Validation), Lombok, MapStruct |
| Banco de dados | MySQL 8 (aplicação) e H2 (testes) |
| Documentação da API | springdoc-openapi (Swagger UI) |
| Frontend | HTML, CSS e JavaScript puros |

## Estrutura do projeto

```
trabalho-u3-lp2/
├── backend/                      API REST em Spring Boot
│   └── src/main/java/br/com/lp2/trabalho/
│       ├── model/                entidades (classes do domínio, com o comportamento polimórfico) e enums
│       ├── service/              regras de negócio, autenticação e regras de acesso
│       ├── controller/           endpoints REST e o perfil exigido em cada um
│       ├── seguranca/            sessão do usuário logado e verificação de perfil por endpoint
│       ├── repository/           acesso ao banco (Spring Data JPA)
│       ├── dto/                  objetos de entrada (request) e saída (response)
│       ├── mapper/               conversão entre entidades e DTOs (MapStruct)
│       ├── exception/            exceções personalizadas, tratador global e formato de erro
│       └── config/               CORS, Swagger e técnico inicial
├── frontend/                     interface web (index.html, style.css, app.js)
├── Sistema de Chamados de TI 01.jpeg  diagrama de classes UML (parte 1)
├── Sistema de Chamados de TI 02.jpeg  diagrama de classes UML (parte 2)
└── Sistema de Chamados de TI 03.jpeg  diagrama de classes UML (parte 3)
```

**Decisão de arquitetura:**
- As entidades guardam o estado e o comportamento que muda conforme o tipo: prazo do chamado, custo de manutenção, perfil do usuário e subtotal do item.
- Os *services* concentram as regras que envolvem mais de uma classe: transições de status, estoque, limites e permissões.
- Os *controllers* só expõem as operações e declaram qual perfil pode usar cada uma.

---

## Diagrama de classes (UML)

O diagrama atualizado, dividido em três imagens, mostra as classes, relações e multiplicidades:

![Diagrama de classes UML - parte 1](Sistema%20de%20Chamados%20de%20TI%2001.jpeg)

![Diagrama de classes UML - parte 2](Sistema%20de%20Chamados%20de%20TI%2002.jpeg)

![Diagrama de classes UML - parte 3](Sistema%20de%20Chamados%20de%20TI%2003.jpeg)

Onde cada método do diagrama está implementado:

| Classe | Métodos | Implementação |
|---|---|---|
| `Usuario` | `getPerfil()` (abstrato) | sobrescrito em `Solicitante` e `Tecnico` |
| `Usuario` | `autenticar(senha)` | `UsuarioService` / `AutenticacaoService` |
| `Chamado` | `calcularPrazoHoras()`, `getTipo()`, `podeReceberPecas()` (abstratos) | sobrescritos em `ChamadoIncidente` e `ChamadoRequisicao` |
| `Chamado` | `calcularDataLimite()` | `Chamado` |
| `Chamado` | `assumir`, `aguardarPeca`, `retomarAtendimento`, `concluir`, `cancelar` | `ChamadoService` |
| `Equipamento` | `calcularCustoManutencao(pecas)` | `Equipamento`, usando `calcularMaoDeObra()` (abstrato) de `Computador` e `Impressora` |
| `Tecnico` | `incrementarAtivos`, `decrementarAtivos` | `TecnicoService` |
| `OrdemServico` | `adicionarPeca`, `fecharOrdemServico` | `OrdemServicoService` |
| `ItemPeca` | `calcularSubtotal()` | `ItemPeca` |
| `PecaReposicao` | `baixarEstoque`, `reporEstoque` | `PecaReposicaoService` |

### Relações e multiplicidades

| Relação | Multiplicidade |
|---|---|
| `Solicitante` **abre** `Chamado` | 1 → 0..* |
| `Tecnico` **atende** `Chamado` | 0..1 → 0..* |
| `Chamado` **refere-se a** `Equipamento` | 0..* → 1 |
| `Chamado` **gera** `OrdemServico` | 1 → 0..1 |
| `Tecnico` **executa** `OrdemServico` | 1 → 0..* |
| `OrdemServico` ↔ `PecaReposicao` (classe de associação `ItemPeca`) | 0..* ↔ 0..* |

---

## Modelagem orientada a objetos

### Classes do domínio (12)
`Usuario`, `Solicitante`, `Tecnico`, `Chamado`, `ChamadoIncidente`, `ChamadoRequisicao`, `Equipamento`, `Computador`, `Impressora`, `OrdemServico`, `ItemPeca`, `PecaReposicao`.

Os enums `StatusChamado`, `NivelUrgencia` e `Perfil` não entram nessa contagem.

### Encapsulamento
Todos os atributos das entidades são `private`, e o acesso é feito por getters e setters. O método `calcularMaoDeObra()` é `protected`: só a própria hierarquia de `Equipamento` o usa. Os dados entram e saem da API por DTOs, então a entidade nunca é exposta diretamente; a senha, por exemplo, não aparece em nenhuma resposta.

### Herança
Três hierarquias, todas com classes abstratas próprias e subclasses com atributos e comportamentos específicos:

| Classe abstrata | Subclasses e atributos próprios |
|---|---|
| `Usuario` (matrícula, nome, senha) | `Solicitante` (setor, ramal) · `Tecnico` (especialidade, chamadosAtivos) |
| `Chamado` (id, título, status, urgência, dataAbertura) | `ChamadoIncidente` (sintomaCritico, sistemaParado) · `ChamadoRequisicao` (justificativa, aprovacaoCusto) |
| `Equipamento` (patrimônio, modelo, setor, emGarantia) | `Computador` (processador, memoriaRamGb, sistemaOperacional) · `Impressora` (tipoToner, conexaoRede) |

### Polimorfismo
Cada superclasse declara métodos abstratos, e cada subclasse os sobrescreve com a sua regra. Os services chamam o método pela superclasse, sem precisar saber o tipo.

1. **Prazo de atendimento:** `Chamado.calcularPrazoHoras()`.
   - `ChamadoIncidente`: CRÍTICA 2h, ALTA 4h, MÉDIA 8h, BAIXA 24h. Se o sistema estiver parado, o prazo cai pela metade.
   - `ChamadoRequisicao`: CRÍTICA 24h, ALTA 48h, MÉDIA 72h, BAIXA 120h.
   - `calcularDataLimite()` usa esse prazo para qualquer tipo de chamado.
2. **Custo de manutenção:** `Equipamento.calcularCustoManutencao(pecas)` soma as peças e chama `calcularMaoDeObra()`, que cada subclasse implementa. Equipamento em garantia custa zero.
   - `Computador`: R$ 80,00 de mão de obra.
   - `Impressora`: R$ 50,00 de mão de obra, mais R$ 20,00 se estiver ligada em rede.
3. **Recebimento de peças:** `Chamado.podeReceberPecas()`.
   - `ChamadoIncidente` sempre pode receber peças.
   - `ChamadoRequisicao` só pode depois que o custo foi aprovado.
4. **Perfil de acesso:** `Usuario.getPerfil()`. `Solicitante` devolve `SOLICITANTE` e `Tecnico` devolve `TECNICO`. A autorização de toda a API depende desse valor.

### Estado dinâmico: ciclo de vida do `Chamado`

```
                assumir                   aguardar-peca
  ABERTO ───────────────► EM_ATENDIMENTO ───────────────► AGUARDANDO_PECA
    │                      │  ▲                                │
    │ cancelar             │  └── retomar / peça adicionada ───┘
    ▼                      │ concluir (OS fechada)
 CANCELADO ◄── cancelar ── ┤
   (sem OS)                ▼
                       CONCLUIDO
```

| Transição | Condição |
|---|---|
| ABERTO → EM_ATENDIMENTO | o técnico logado assume o chamado e ainda tem vaga (limite de 5 chamados ativos) |
| EM_ATENDIMENTO → AGUARDANDO_PECA | só o técnico responsável |
| AGUARDANDO_PECA → EM_ATENDIMENTO | o técnico responsável retoma, ou automaticamente quando uma peça é adicionada à OS |
| EM_ATENDIMENTO → CONCLUIDO | só o técnico responsável; se o chamado tiver OS, ela precisa estar fechada |
| qualquer status não final → CANCELADO | só se o chamado não gerou OS (veja as regras de quem pode cancelar) |
| CONCLUIDO / CANCELADO | estados finais, sem saída |

A `OrdemServico` também tem estado: fica **aberta** enquanto não tem data de encerramento e passa a **fechada** ao registrar o laudo. Uma OS fechada não aceita mais peças.

---

## Autenticação e autorização

### Autenticação
1. `POST /usuarios/login` confere a matrícula e a senha.
2. Se estiverem certas, gera um token de sessão válido por 8 horas.
3. As demais chamadas enviam o token no cabeçalho `Authorization: Bearer <token>`.
4. `POST /usuarios/logout` encerra a sessão.

Token ausente, inválido ou expirado é recusado com `SessaoInvalidaException` (HTTP 401).

### Autorização (2 perfis)
O `AutenticacaoInterceptor` lê a anotação `@PerfisPermitidos` de cada endpoint e recusa os perfis não autorizados com `AcessoNegadoException` (HTTP 403). As regras de dono do registro ficam nos services.

| Operação | SOLICITANTE | TECNICO |
|---|---|---|
| Cadastrar, alterar e remover técnicos, equipamentos e peças | ✗ | ✓ |
| Cadastrar, listar e remover solicitantes | ✗ | ✓ |
| Consultar e alterar dados de solicitante | só os próprios | qualquer um |
| Listar equipamentos | ✓ | ✓ |
| Abrir chamado | só em seu próprio nome | em nome de qualquer solicitante |
| Listar e consultar chamados | só os próprios | todos |
| Assumir chamado | ✗ | ✓ (para si mesmo) |
| Aguardar peça, retomar e concluir | ✗ | só o técnico responsável |
| Cancelar chamado | só os próprios, e apenas enquanto ABERTO | chamado sem técnico ou que ele atende |
| Aprovar custo de requisição | só o solicitante da requisição | ✗ |
| Gerar OS, adicionar peças e fechar OS | ✗ | só o técnico responsável |
| Repor e dar baixa em estoque | ✗ | ✓ |

O frontend mostra para cada perfil apenas o menu e os botões que ele pode usar. Mesmo assim, toda permissão é conferida de novo no backend.

---

## Regras de negócio implementadas

| # | Regra | Onde |
|---|---|---|
| 1 | A matrícula é única entre todos os usuários (um técnico não pode ter a mesma matrícula de um solicitante). | `UsuarioService` |
| 2 | Um técnico atende no máximo 5 chamados ao mesmo tempo. | `TecnicoService.incrementarAtivos` |
| 3 | O contador de chamados ativos do técnico nunca fica negativo; ele sobe ao assumir e desce ao concluir ou cancelar. | `TecnicoService` |
| 4 | O prazo (SLA) depende do tipo do chamado, da urgência e de "sistema parado"; a data limite é a abertura mais o prazo. | `ChamadoIncidente`, `ChamadoRequisicao`, `Chamado` |
| 5 | As transições de status seguem o ciclo de vida acima; qualquer transição fora dele é recusada. | `ChamadoService` |
| 6 | Só o técnico responsável pelo chamado muda o status dele e mexe na sua OS. | `ChamadoService`, `OrdemServicoService` |
| 7 | Um chamado só pode ser concluído com a ordem de serviço fechada. | `ChamadoService.concluir` |
| 8 | Um chamado finalizado ou que já gerou OS não pode ser cancelado. O solicitante só cancela os próprios chamados, e apenas enquanto estão ABERTOS. | `ChamadoService.cancelar` |
| 9 | O solicitante só abre, consulta e lista os próprios chamados. | `ChamadoService` |
| 10 | A OS só é gerada para chamado em atendimento, no máximo uma por chamado, pelo técnico que o atende. | `OrdemServicoService.gerar` |
| 11 | Uma requisição só recebe peças depois que o próprio solicitante aprova o custo. | `ChamadoRequisicao.podeReceberPecas`, `ChamadoService.aprovarCusto` |
| 12 | Adicionar peça exige OS aberta e estoque suficiente, baixa o estoque e guarda no item o preço daquele momento. Repetir a peça soma a quantidade ao item existente. | `OrdemServicoService.adicionarPeca` |
| 13 | O estoque nunca fica negativo e só muda por reposição ou baixa, sempre com quantidade maior que zero. | `PecaReposicaoService` |
| 14 | A OS só é fechada com laudo técnico, e o valor total é o custo de manutenção do equipamento (zero se estiver em garantia). | `OrdemServicoService`, `Equipamento` |
| 15 | Não podem ser removidos: solicitante com chamados, técnico com chamados ativos ou histórico, e o próprio técnico logado. | `SolicitanteService`, `TecnicoService` |
| 16 | A sessão expira em 8 horas e deixa de valer se o usuário for removido. | `AutenticacaoService` |

### Operações que envolvem várias classes
- **Adicionar peça à OS:** `OrdemServico` (aberta e técnico), `Chamado` (status e `podeReceberPecas`), `PecaReposicao` (estoque) e `ItemPeca` (quantidade e preço).
- **Fechar OS:** `OrdemServico`, `Chamado` e `Equipamento` (`calcularCustoManutencao`), que soma o `calcularSubtotal` de cada `ItemPeca`.
- **Assumir e concluir chamado:** `Chamado`, `Tecnico` (vagas) e `OrdemServico`.

## Regras de negócio identificadas e não implementadas

1. Escalonar automaticamente os chamados com prazo vencido e gerar um relatório de atrasos.
2. Permitir que um técnico assuma apenas chamados compatíveis com a sua especialidade.
3. Transferir um chamado em atendimento para outro técnico.
4. Reabrir um chamado concluído em até 7 dias, caso o problema volte.
5. Impedir que o mesmo equipamento tenha dois chamados abertos ao mesmo tempo.
6. Alertar quando o estoque de uma peça ficar abaixo de um mínimo.
7. Exigir aprovação de um gestor para requisições acima de um valor-limite.
8. Controlar a garantia por data de vencimento, em vez de um campo verdadeiro/falso.
9. Devolver as peças ao estoque quando uma ordem de serviço for cancelada.
10. Bloquear o login após várias tentativas com senha errada.
11. Permitir que o solicitante avalie o atendimento ao final do chamado.

---

## Funcionalidades

### Cadastros (CRUD)
| Recurso | Operações | Endpoints |
|---|---|---|
| Solicitantes | cadastrar, listar, buscar, alterar, remover | `/solicitantes` |
| Técnicos | cadastrar, listar, buscar, alterar, remover | `/tecnicos` |
| Equipamentos | cadastrar e alterar computador ou impressora, listar, buscar, remover | `/equipamentos`, `/equipamentos/computadores`, `/equipamentos/impressoras` |
| Peças de reposição | cadastrar, listar, buscar, alterar, remover | `/pecas` |

### Além do CRUD (regras de negócio e interação entre classes)
| # | Funcionalidade | Endpoint |
|---|---|---|
| 1 | Login com geração de sessão | `POST /usuarios/login` |
| 2 | Logout | `POST /usuarios/logout` |
| 3 | Consultar o usuário logado | `GET /usuarios/me` |
| 4 | Abrir incidente, com cálculo de prazo e data limite | `POST /chamados/incidentes` |
| 5 | Abrir requisição | `POST /chamados/requisicoes` |
| 6 | Técnico assumir chamado | `PATCH /chamados/{id}/assumir` |
| 7 | Colocar chamado aguardando peça | `PATCH /chamados/{id}/aguardar-peca` |
| 8 | Retomar atendimento | `PATCH /chamados/{id}/retomar` |
| 9 | Aprovar custo de requisição | `PATCH /chamados/{id}/aprovar-custo` |
| 10 | Concluir chamado | `PATCH /chamados/{id}/concluir` |
| 11 | Cancelar chamado | `PATCH /chamados/{id}/cancelar` |
| 12 | Gerar ordem de serviço | `POST /ordens-servico` |
| 13 | Adicionar peça à OS, com baixa de estoque | `POST /ordens-servico/{numero}/pecas` |
| 14 | Fechar OS, com cálculo do custo de manutenção | `PATCH /ordens-servico/{numero}/fechar` |
| 15 | Repor estoque de peça | `PATCH /pecas/{codigo}/repor-estoque` |
| 16 | Dar baixa manual no estoque | `PATCH /pecas/{codigo}/baixar-estoque` |
| 17 | Listar chamados por status | `GET /chamados?status=` |
| 18 | Listar chamados de um solicitante | `GET /solicitantes/{matricula}/chamados` |
| 19 | Listar chamados de um técnico | `GET /tecnicos/{matricula}/chamados` |

---

## Tratamento de exceções

Todas as exceções passam pelo `GlobalExceptionHandler`, que devolve sempre o mesmo formato (`ErrorResponse`: data e hora, status, erro, mensagem e caminho).

### Exceções personalizadas (`exception/custom`)
| Exceção | Situação | HTTP |
|---|---|---|
| `RegraNegocioException` | base das regras de negócio; usada também para OS sem laudo, remoção bloqueada etc. | 422 |
| `TransicaoStatusInvalidaException` | mudança de status fora do ciclo de vida do chamado | 422 |
| `LimiteChamadosAtivosException` | técnico já atende 5 chamados | 422 |
| `EstoqueInsuficienteException` | baixa maior que o estoque da peça | 422 |
| `OrdemServicoFechadaException` | tentativa de alterar uma OS já fechada | 422 |
| `CustoNaoAprovadoException` | peça adicionada a uma requisição sem custo aprovado | 422 |
| `RecursoNaoEncontradoException` | chamado, usuário, equipamento, peça ou OS inexistente | 404 |
| `RegistroDuplicadoException` | matrícula, patrimônio ou código já cadastrado | 409 |
| `CredenciaisInvalidasException` | matrícula ou senha erradas no login | 401 |
| `SessaoInvalidaException` | token ausente, inválido ou expirado | 401 |
| `AcessoNegadoException` | perfil sem permissão, ou usuário que não é dono do registro | 403 |

### Validação de dados e outros erros
| Situação | Exceção | HTTP |
|---|---|---|
| Campos obrigatórios, tamanhos e valores positivos nos DTOs (Bean Validation) | `MethodArgumentNotValidException` | 400 |
| JSON malformado ou valor de enum inexistente | `HttpMessageNotReadableException` | 400 |
| Método HTTP não aceito no endereço | `HttpRequestMethodNotSupportedException` | 405 |
| Endereço inexistente | `NoResourceFoundException` | 404 |
| Violação de integridade no banco | `DataIntegrityViolationException` | 409 |
| Erro inesperado | `Exception` | 500 |

## Persistência

Os dados são salvos em **banco de dados MySQL** com Spring Data JPA (a alternativa opcional ao salvamento em arquivos prevista no enunciado). Ao iniciar, a aplicação se conecta ao banco e todos os dados salvos ficam disponíveis. O Hibernate cria e atualiza as tabelas a partir das entidades (`ddl-auto=update`). As heranças usam a estratégia `JOINED`: uma tabela para a classe abstrata e uma para cada subclasse.

---

## Situações de risco

### 1. Dois técnicos assumem o mesmo chamado ao mesmo tempo
- **Situação:** os técnicos Ana e Bruno clicam em "Assumir" no mesmo chamado ABERTO quase no mesmo instante.
- **Problema:** `ChamadoService.assumir()` lê o chamado, confere que o status é ABERTO e só depois grava o técnico. Entre a leitura e a gravação, a segunda requisição também vê o status ABERTO e passa na validação.
- **Impacto:** o chamado fica com o último técnico que gravou, mas os dois tiveram `chamadosAtivos` incrementado. Um técnico passa a ter uma vaga ocupada por um chamado que não é dele e pode ser barrado indevidamente pelo limite de 5.
- **Mitigação:** adicionar um campo `@Version` em `Chamado` (lock otimista), para que a segunda gravação seja recusada com `TransicaoStatusInvalidaException` ("chamado já assumido").
- **Classes:** `Chamado`, `Tecnico`, `ChamadoService`, `TecnicoService`.

### 2. Duas ordens de serviço usam a última unidade da mesma peça
- **Situação:** resta 1 unidade da peça `MEM8`, e dois técnicos a adicionam em OS diferentes ao mesmo tempo.
- **Problema:** `PecaReposicaoService.baixarEstoque()` confere se `quantidadeEstoque >= quantidade` e depois grava o novo saldo. As duas requisições leem saldo 1, passam na verificação e gravam 0.
- **Impacto:** as duas OS registram a peça, mas só existe uma. O estoque mostra 0 quando o real seria −1, e uma das manutenções fica sem a peça que foi cobrada.
- **Mitigação:** fazer a baixa numa operação atômica no banco (`UPDATE ... SET quantidade_estoque = quantidade_estoque - :qtd WHERE quantidade_estoque >= :qtd`) ou usar `@Version` em `PecaReposicao`, recusando a segunda baixa com `EstoqueInsuficienteException`.
- **Classes:** `PecaReposicao`, `ItemPeca`, `OrdemServicoService`, `PecaReposicaoService`.

### 3. Preço da peça alterado com a OS ainda aberta
- **Situação:** a OS 10 já tem 1 unidade de `MEM8` a R$ 150,00. O preço é atualizado para R$ 180,00 e o técnico adiciona mais 1 unidade na mesma OS.
- **Problema:** em `OrdemServicoService.adicionarPeca()`, uma peça repetida soma a quantidade ao `ItemPeca` existente, que guarda o preço do primeiro uso. A nova unidade herda o preço antigo.
- **Impacto:** a OS é fechada cobrando R$ 300,00 em vez de R$ 330,00, e o valor total fica diferente do custo real das peças.
- **Mitigação:** criar um novo `ItemPeca` quando o preço atual for diferente do preço registrado no item, ou impedir a alteração de preço de peças usadas em OS abertas.
- **Classes:** `ItemPeca`, `PecaReposicao`, `OrdemServico`, `OrdemServicoService`.

### 4. Garantia vencida, mas ainda marcada no cadastro
- **Situação:** um computador sai da garantia em março, mas ninguém atualiza o cadastro, e em junho ele recebe uma manutenção com troca de peças.
- **Problema:** `Equipamento.emGarantia` é um valor verdadeiro/falso mantido à mão, e `Equipamento.calcularCustoManutencao()` confia nesse campo para devolver custo zero.
- **Impacto:** a OS é fechada com valor R$ 0,00 e as peças e a mão de obra deixam de ser cobradas.
- **Mitigação:** trocar o campo por uma data de fim da garantia e verificar se o equipamento estava em garantia na data de fechamento da OS.
- **Classes:** `Equipamento`, `Computador`, `Impressora`, `OrdemServico`.

### 5. Senhas guardadas em texto puro
- **Situação:** um backup do banco `chamados_ti` é copiado para um computador sem proteção e acaba vazando.
- **Problema:** `Usuario.senha` é gravada sem criptografia, e `UsuarioService.autenticar()` compara o texto diretamente.
- **Impacto:** quem tiver o backup consegue entrar como qualquer técnico e concluir ou cancelar chamados em nome dele. Usuários que repetem a senha em outros sistemas também ficam expostos.
- **Mitigação:** guardar só o hash da senha com BCrypt no cadastro e comparar o hash em `UsuarioService.autenticar()`.
- **Classes:** `Usuario`, `Solicitante`, `Tecnico`, `UsuarioService`, `AutenticacaoService`.
 permissões diferentes |
