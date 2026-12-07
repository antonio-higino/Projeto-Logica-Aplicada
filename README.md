# Restaurante com contratos JML (Java 21)

Projeto final de Lógica Aplicada à Engenharia de Software. O núcleo gerencia produtos, pedidos, comandas, funcionários, fila da cozinha e caixa em memória. O problema é manter consistentes os itens solicitados, o total cobrado e o valor creditado ao restaurante.

A interface JavaFX está fora do escopo: os scripts compilam somente `modelo` e `dao`.

## Execução

Pré-requisitos: **JDK 21**, **OpenJML 21.0.25** (build `ubuntu-22.04`) e bash. Ambiente da apresentação: Ubuntu 22.04, `scripts/verificar.sh`, OpenJML 21.0.25 instalado em `~/openjml21` e provador `z3_4_3`. A versão 21.0.29 (Windows, `scripts/verificar.ps1`, provador `z3-5.1.0`) foi usada pelo Antonio das anotações e tem evidências separadas. Não é necessário JavaFX, Maven, Gradle, JUnit ou rede para executar as verificações.

Na raiz do projeto:

```bash
# Dispensável se o OpenJML estiver em ~/openjml21/openjml.
export OPENJML=~/openjml21/openjml
chmod +x scripts/verificar.sh
./scripts/verificar.sh tudo
./scripts/verificar.sh demo
```

No Windows, com o OpenJML 21.0.29, use `.\scripts\verificar.ps1 -Modo Tudo` (veja a seção de versões abaixo).

| Modo (`verificar.sh`) | Execução                                                                                |
| --------------------- | --------------------------------------------------------------------------------------- |
| `java`                | Java 21 com `-Xlint:all -Werror`, regressões e defesas de entrada                       |
| `sintaxe`             | `openjml --check -Werror` no núcleo inteiro                                             |
| `estatico`            | ESC nos métodos enumerados em `docs/esc-metodos.json`, menos os da variável `EXCLUIR`   |
| `dinamico`            | Instrumentação RAC, execução com `java -ea` e teste negativo (não executado na 21.0.25) |
| `contraprova`         | Confirma que o ESC rejeita uma implementação propositalmente incorreta                  |
| `tudo`                | Java, sintaxe, seleção ESC, RAC e contraprova                                           |
| `demo`                | Fluxo curto de pedido, pagamento e retirada da cozinha                                  |

Os logs ficam em `build/logs`. Uma etapa positiva que falha faz o script retornar erro. A contraprova exige código de saída diferente de zero e diagnóstico de pós-condição. A variável `EXCLUIR` tem como padrão `br.ufrn.imd.dao.FilaDaCozinha.listarPedidos`. O modo `EstaticoCompleto` (todos os métodos, com limite por método) existe apenas no `verificar.ps1`, porque a 21.0.25 não aceita `--timeout-method`.

## Versões do OpenJML

|                 | 21.0.25 (apresentação)               | 21.0.29 (autor das anotações) |
| --------------- | ------------------------------------ | ----------------------------- |
| Sistema         | Ubuntu 22.04, `verificar.sh`         | Windows, `verificar.ps1`      |
| Provador        | `z3_4_3`                             | `z3-5.1.0`                    |
| ESC selecionado | **65 válidos, 0 inválidos** (78,6 s) | 66 válidos, 0 inválidos       |
| Evidências      | `docs/evidencias-21.0.25`            | `docs/evidencias-21.0.29`     |

A diferença de um método é `dao.FilaDaCozinha.listarPedidos`: o ESC da 21.0.25 não o valida (ele contém o laço `for` com elemento `nullable` sobre a fila) e ele passa na 21.0.29. Ele foi retirado da seleção de forma explícita, sem alterar o contrato, e consta nas obrigações abertas de `docs/VERIFICACAO.md`. O RAC e o ESC integral só foram executados na 21.0.29.

## Resultados e alcance

- **2.419 verificações de comportamento** passam no Java comum e novamente no código instrumentado por RAC. Incluem 100 cenários com semente fixa e somas independentes dos totais internos.
- **Duas defesas Java** adicionais cobrem pedido nulo na fila e cardápio nulo no construtor. Esses argumentos violam pré-condições de não nulidade e são testados separadamente da suíte de chamadas válidas para JML.
- A checagem JML do núcleo termina **sem avisos**.
- A seleção ESC demonstra **65 métodos** na 21.0.25 (Ubuntu 22.04), com zero inválidos (66 na 21.0.29). Há **75 métodos/construtores declarados**, incluindo dois abstratos sem corpo. Os **oito métodos com corpo restantes** (sete que o ESC integral da 21.0.29 não fechou, mais `FilaDaCozinha.listarPedidos`) estão identificados em [docs/VERIFICACAO.md](docs/VERIFICACAO.md).
- O RAC detecta uma pré-condição intencionalmente falsa. O ESC rejeita o depósito errado em `tests/negativos/ContratoIncorreto.java`.

**Não se trata de uma prova estática integral.** O RAC verifica estados alcançados pelos testes. As provas locais dependem dos contratos dos métodos chamados, inclusive daqueles que ainda têm obrigações abertas. Consulte os logs preservados em `docs/evidencias-21.0.25` e `docs/evidencias-21.0.29`.

## Regras e implementação

1. Produtos e funcionários têm id positivo e nome não vazio. Produtos são imutáveis. Pratos servem pelo menos uma pessoa; bebidas têm volume positivo.
2. Preços, totais e saldo usam `long` **em centavos**. O construtor recebe `2250` para R$ 22,50. Getters em `double` servem à exibição e não participam dos cálculos financeiros. Em valores extremos, a exibição pode perder precisão sem alterar o saldo inteiro.
3. Cada inclusão em um pedido adiciona uma unidade. O total começa em zero e cada incremento exato está especificado no contrato da inclusão.
4. A inclusão na comanda encerra o pedido. Ele não recebe mais itens nem pode ser incorporado novamente. Isso protege referências compartilhadas pela comanda, pela fila e pelos chamadores.
5. Comanda paga não reabre, não recebe pedidos e preserva seu total. O pagamento credita uma vez. Estouro do caixa mantém o saldo e o estado de pagamento inalterados.
6. Cadastros rejeitam ids repetidos e sincronizam contadores com registros manuais. Esgotamento de `int` e overflow monetário geram exceções.
7. A fila é FIFO. Arrays internos são substituídos por cópias nas alterações, permitindo contratos de preservação de prefixos. Essas operações custam O(n), uma escolha didática. Os getters de listas retornam novas `ArrayList`.
8. O modelo permite pedidos vazios e pagamento de total zero. Não foi acrescentado consumo mínimo.

## Referências

- Material fornecido: _Aula 18 - JML / OpenJML_, 2026. Contratos, invariantes, pureza, histórico, laços, aliasing, aritmética e verificação modular.
- [Tutorial oficial do OpenJML](https://www.openjml.org/tutorial/).
- [Métodos em especificações](https://www.openjml.org/tutorial/MethodsInSpecifications).
- [Compilação e execução RAC](https://www.openjml.org/tutorial/RACCompilation).
- [Model fields e represents](https://www.openjml.org/tutorial/ModelFields).

## Autores

GUSTAVO SOUSA BERNARDES
ANTONIO HIGINO BISNETO LEITE MEDEIROS
