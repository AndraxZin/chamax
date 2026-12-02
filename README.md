# Chamax

Sistema de chamados de TI em Java, com orientação a objetos, tela Swing e banco PostgreSQL.
Projeto Integrador N2 de Programação Orientada a Objetos — Unieuro, 2026.

- **Integrante:** Caio Andrax
- **Professor:** Aldo Henrique Dias Mendes
- **Tema:** Chamados de TI
- **Banco:** PostgreSQL (hospedado no Neon)
- **Java:** 17 ou superior (Maven)
- **Repositório:** https://github.com/AndraxZin/chamax (ramo `master`)

![Tela principal do Chamax](docs/tela-principal.png)

## O que o sistema faz

No suporte de TI, os chamados chegam de dois tipos: **TIC** (suporte físico: computador, projetor, impressora) e **Sistemas** (alteração de documentos e correção de sites). Cada tipo tem uma regra de prazo diferente. O Chamax:

- abre chamados dos dois tipos pela tela;
- calcula o prazo de cada chamado conforme o tipo;
- lista e exclui chamados, com os dados guardados no banco;
- recusa dados inválidos e mostra o motivo na tela.

| Situação | Prazo | Quem calcula |
|---|---|---|
| Qualquer chamado urgente (reunião parada) | 1 h | as duas classes filhas |
| TIC, colaborador sem computador reserva | 4 h | `ChamadoTIC` |
| TIC, colaborador com computador reserva | 48 h | `ChamadoTIC` |
| Sistemas, prioridade 1 / 2 / 3 | 8 h / 24 h / 72 h | `ChamadoSistemas` |

## Como executar

1. Crie o banco: rode o [`banco.sql`](banco.sql) no SQL Editor do Neon (ou em qualquer PostgreSQL).
2. Copie `config.exemplo.properties` para `config.properties`, na raiz do projeto (ao lado do `pom.xml`), e preencha com o endereço, o usuário e a senha do banco. Esse arquivo fica fora do Git.
3. Abra a pasta no IntelliJ como projeto Maven e espere o Maven baixar o driver do PostgreSQL.
4. Rode `chamax.Principal` para abrir a janela, ou `chamax.TesteConsole` para testar as classes sem banco e sem tela.

Se o IntelliJ reclamar da versão do Java, escolha um JDK 17 ou superior em **File → Project Structure → Project**.

## Estrutura do código

Todas as classes ficam em `src/main/java/chamax/`.

| Classe | Responsabilidade |
|---|---|
| `Priorizavel` | Interface: o contrato `calcularPrazo()`, que devolve o prazo em horas. |
| `Chamado` | Classe abstrata: número, descrição, urgência e solicitante; valida a entrada nos setters. |
| `ChamadoTIC` | Filha de `Chamado`: suporte físico; considera o computador reserva. |
| `ChamadoSistemas` | Filha de `Chamado`: documentos e sites; considera a prioridade de 1 a 3. |
| `Solicitante` | Quem abriu o chamado (nome e gerência). |
| `ChamadoInvalidoException` | Exceção própria, lançada quando uma regra é quebrada. |
| `ChamadoDAO` | O único lugar com SQL: salvar, listar e excluir, com `PreparedStatement`. |
| `Conexao` | Abre a conexão lendo o `config.properties`. |
| `TelaChamados` | Janela Swing: lê os campos, cria os objetos e chama o DAO. |
| `Principal` | Ponto de entrada: abre a janela. |
| `TesteConsole` | Teste das classes sem banco e sem tela. |

![Diagrama de classes](docs/diagrama-classes.png)

## Conceitos de orientação a objetos

| Conceito | Onde está | O que mostra |
|---|---|---|
| Encapsulamento | `Chamado.setDescricao` (linhas 19–24) | Atributo `private`; o setter valida antes de guardar. |
| Atributo sem setter | `Chamado.numero` (linha 5) | Quem gera o número é o banco; se mudasse, o excluir apagaria o chamado errado. |
| Herança | `ChamadoTIC extends Chamado` (linha 4) | `super(...)` envia os dados comuns para a classe mãe. |
| Polimorfismo | `TelaChamados.carregar` (linhas 105–106) | A lista é do tipo `Chamado`, mas cada objeto calcula o próprio prazo. |
| Classe abstrata | `Chamado` (linha 4) | Não existe chamado genérico; a mãe não sabe calcular o prazo. |
| Interface | `Priorizavel` | Contrato que garante que todo chamado sabe informar o prazo. |
| Composição | `Chamado` tem um `Solicitante` (linha 8) | No banco, vira a chave estrangeira `solicitante_id`. |
| Exceção personalizada | `ChamadoInvalidoException` | Lançada nos setters (`throw`), capturada na tela (`catch`). |

![Aviso de prioridade inválida](docs/tela-erro.png)

## Banco de dados

Duas tabelas, ligadas pela chave estrangeira `chamado.solicitante_id`:

- **solicitante:** `id`, `nome`, `gerencia`
- **chamado:** `id`, `descricao`, `tipo` (`TIC` ou `SISTEMAS`), `urgente`, `tem_reserva`, `prioridade`, `solicitante_id`

Ao salvar, o DAO grava primeiro o solicitante, recupera o `id` gerado com `RETURNING id` e então grava o chamado com esse `id`. Ao listar, um `JOIN` traz o nome e a gerência, e o método `criar()` recria a classe filha certa a partir da coluna `tipo`.

<img src="docs/modelo-banco.png" alt="Modelo do banco de dados" width="220">

## Decisões e limitações

- A foto anexada ao chamado ficou de fora, para o sistema caber no prazo.
- O status "cancelado" e o chamado "fora da área" ficaram como melhoria futura.
- Cada chamado grava o solicitante de novo; a melhoria é escolher um já cadastrado.
- Os dois `INSERT` do salvar não estão em uma transação; a melhoria é usar uma.

## Origem do código

A conexão e a estrutura do DAO e da tela partiram do código da Aula 9 do professor ("Códigos da Aula 9"), adaptado ao tema.

## Documentos

- [Artigo (PDF)](docs/Artigo_Chamax_CaioAndrax.pdf) e [versão editável (DOCX)](docs/Artigo_Chamax_CaioAndrax.docx)
- [Slides da apresentação (PDF)](docs/Slides_Chamax_CaioAndrax.pdf)
- [Diagrama de classes](docs/diagrama-classes.png)
- [Modelo do banco](docs/modelo-banco.png)

## Uso de IA

Usei o Claude (Anthropic) como tutor durante o desenvolvimento: para explicar os conceitos, ajudar a modelar as classes a partir das regras que eu descrevi e gerar um roteiro com o esqueleto das classes e lacunas, que eu completei. A redação do artigo, dos slides e desta documentação também contou com o apoio do Claude. As regras de negócio (tipos, prazos e validações) foram decididas por mim. Revisei tudo compilando, rodando os testes e conferindo os dados gravados no banco.
