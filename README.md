# Restaurante com contratos JML (Java 21)

Projeto final de Lógica Aplicada à Engenharia de Software. O núcleo gerencia produtos, pedidos, comandas, funcionários, fila da cozinha e caixa em memória. O problema é manter consistentes os itens solicitados, o total cobrado e o valor creditado ao restaurante.

Esta revisão parte da `gustavo-feature`. A `main` preserva o sistema original. A interface JavaFX está fora do escopo: os scripts compilam somente `modelo` e `dao`. O Eclipse está configurado para Java 21 e exclui `controle`, `visao` e `MainApp`.

## Execução

Pré-requisitos: **JDK 21**, **OpenJML da série 21** e PowerShell. Ambiente utilizado: Java/javac 21.0.9, OpenJML 21.0.29 e provador padrão identificado como `z3-5.1.0` nos logs. Não é necessário JavaFX, Maven, Gradle, JUnit ou rede para executar as verificações.

Na raiz do projeto:

```powershell
# Dispensável se openjml.bat já estiver no PATH.
$env:OPENJML_HOME = 'C:\Dev Stuff\openjml'
.\scripts\verificar.ps1 -Modo Tudo
.\scripts\verificar.ps1 -Modo Demo
```

| Modo | Execução |
|---|---|
| `Java` | Java 21 com `-Xlint:all -Werror`, regressões e defesas de entrada |
| `Sintaxe` | `openjml --check -Werror` no núcleo inteiro |
| `Estatico` | ESC nos métodos enumerados em `docs/esc-metodos.json` |
| `EstaticoCompleto` | ESC em todos os métodos, incluindo obrigações ainda abertas |
| `Dinamico` | Instrumentação RAC, execução com `java -ea` e teste negativo |
| `Contraprova` | Confirma que o ESC rejeita uma implementação propositalmente incorreta |
| `Tudo` | Java, sintaxe, seleção ESC, RAC e contraprova |
| `Demo` | Fluxo curto de pedido, pagamento e retirada da cozinha |

Os logs ficam em `build/logs`. Uma etapa positiva que falha faz o script retornar erro. A contraprova exige código de saída diferente de zero e diagnóstico de pós-condição. `EstaticoCompleto` não integra `Tudo`, pois ainda há obrigações não demonstradas. Para ampliar o limite do provador, use `-LimitePorMetodo 60`.

O script alinha o console, a captura da saída nativa e as ferramentas Java/OpenJML em UTF-8 durante a execução. As configurações anteriores do terminal são restauradas ao terminar, inclusive em caso de erro. Não é necessário alterar o perfil do PowerShell para exibir os acentos.

## Resultados e alcance

- **2.419 verificações de comportamento** passam no Java comum e novamente no código instrumentado por RAC. Incluem 100 cenários com semente fixa e somas independentes dos totais internos.
- **Duas defesas Java** adicionais cobrem pedido nulo na fila e cardápio nulo no construtor. Esses argumentos violam pré-condições de não nulidade e são testados separadamente da suíte de chamadas válidas para JML.
- A checagem JML do núcleo termina **sem avisos**.
- A seleção ESC demonstra **66 métodos**, sem avisos, erros ou timeouts na execução registrada. Há **75 métodos/construtores declarados**, incluindo dois abstratos sem corpo. Os **sete métodos com corpo restantes** estão identificados em [docs/VERIFICACAO.md](docs/VERIFICACAO.md).
- O RAC detecta uma pré-condição intencionalmente falsa. O ESC rejeita o depósito errado em `tests/negativos/ContratoIncorreto.java`.

**Não se trata de uma prova estática integral.** O RAC verifica estados alcançados pelos testes. As provas locais dependem dos contratos dos métodos chamados, inclusive daqueles que ainda têm obrigações abertas. Consulte os logs preservados em `docs/evidencias`.

## Regras e implementação

1. Produtos e funcionários têm id positivo e nome não vazio. Produtos são imutáveis. Pratos servem pelo menos uma pessoa; bebidas têm volume positivo.
2. Preços, totais e saldo usam `long` **em centavos**. O construtor recebe `2250` para R$ 22,50. Getters em `double` servem à exibição e não participam dos cálculos financeiros. Em valores extremos, a exibição pode perder precisão sem alterar o saldo inteiro.
3. Cada inclusão em um pedido adiciona uma unidade. O total começa em zero e cada incremento exato está especificado no contrato da inclusão.
4. A inclusão na comanda encerra o pedido. Ele não recebe mais itens nem pode ser incorporado novamente. Isso protege referências compartilhadas pela comanda, pela fila e pelos chamadores.
5. Comanda paga não reabre, não recebe pedidos e preserva seu total. O pagamento credita uma vez. Estouro do caixa mantém o saldo e o estado de pagamento inalterados.
6. Cadastros rejeitam ids repetidos e sincronizam contadores com registros manuais. Esgotamento de `int` e overflow monetário geram exceções.
7. A fila é FIFO. Arrays internos são substituídos por cópias nas alterações, permitindo contratos de preservação de prefixos. Essas operações custam O(n), uma escolha didática. Os getters de listas retornam novas `ArrayList`.
8. O modelo permite pedidos vazios e pagamento de total zero. Não foi acrescentado consumo mínimo.

O padrão JML é `non_null`, salvo indicação `nullable`. Cumprir as pré-condições é obrigação do chamador. O RAC verifica essas obrigações antes do corpo, mesmo quando também existe validação defensiva em Java.

## Arquivos da entrega

| Item | Local |
|---|---|
| Núcleo Java anotado e testes | `src`, `tests` e `scripts/verificar.ps1` |
| Planilha do professor preenchida | `entrega/Planilha_com_Quantitativos.xlsx` |
| Slides editáveis e cópia para projeção | `entrega/Apresentacao.pptx` e `entrega/Apresentacao.pdf` |
| Diagramas atualizados | `entrega/Diagrama_de_Classes.pdf` e `docs/diagrama.mmd` |
| Roteiro de demonstração | `docs/ROTEIRO_APRESENTACAO.md` |
| Estratégia e evidências | `docs/VERIFICACAO.md` e `docs/evidencias` |

Os PDFs antigos e o `README.txt` da raiz descrevem a versão histórica e não entram no ZIP novo. A interface permanece sem mudanças no repositório. O pacote contém apenas o núcleo da entrega.

`python scripts/quantitativos.py` recalcula os números com Python 3 e biblioteca padrão, gerando JSON e CSV por classe. Classes exclui a interface e inclui `Item` abstrata; métodos inclui construtores e métodos abstratos; `pure` reúne `pure` e `spec_pure`; laços especificados conta os 14 laços com `decreases`. JavaFX, testes e código gerado não entram nos números.

`python scripts/empacotar.py` remonta o ZIP com os artefatos existentes e valida sua integridade, sem incluir `.git`, `build`, `bin` ou temporários. A compactação não envia o trabalho ao SIGAA.

## Referências

- Material fornecido: *Aula 18 - JML / OpenJML*, 2026. Contratos, invariantes, pureza, histórico, laços, aliasing, aritmética e verificação modular.
- [Tutorial oficial do OpenJML](https://www.openjml.org/tutorial/).
- [Métodos em especificações](https://www.openjml.org/tutorial/MethodsInSpecifications).
- [Compilação e execução RAC](https://www.openjml.org/tutorial/RACCompilation).
- [Model fields e represents](https://www.openjml.org/tutorial/ModelFields).
