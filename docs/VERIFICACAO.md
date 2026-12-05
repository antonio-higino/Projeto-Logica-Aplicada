# Estratégia e resultados da verificação

## Escopo

O núcleo tem 11 classes e uma interface. Os 75 métodos/construtores declarados incluem dois métodos abstratos de `CalculoValorTotal`; há 73 corpos Java. As telas JavaFX, os testes e o bytecode gerado não entram nos quantitativos do núcleo.

O ambiente registrado usa Java/javac 21.0.9, OpenJML 21.0.29 e o provador padrão identificado como `z3-5.1.0`. Fontes em UTF-8 e `--release 21`. Os scripts não dependem de JavaFX nem de downloads.

## Checagens executadas

| Etapa | Resultado | Evidência |
|---|---|---|
| Java 21, `-Xlint:all -Werror` | Sem avisos ou erros | `evidencias/javac.log` |
| Regressões Java | 2.419 verificações aprovadas | `evidencias/testes-java.log` |
| Defesas Java fora das pré-condições | Dois cenários aprovados | `evidencias/entradas-invalidas-java.log` |
| Checagem JML, `--check -Werror` | Sem avisos ou erros | `evidencias/sintaxe.log` |
| ESC selecionado | 66 válidos, zero inválidos, zero timeouts | `evidencias/esc.log` |
| Compilação RAC, `-Werror` | Sem avisos ou erros | `evidencias/rac-compilacao.log` |
| Regressões sobre bytecode RAC | 2.419 verificações aprovadas | `evidencias/rac-testes.log` |
| Violação intencional de pré-condição | Detectada pelo RAC | `evidencias/rac-contrato-negativo.log` |
| Implementação intencionalmente errada | Pós-condição rejeitada pelo ESC | `evidencias/contraprova-esc.log` |
| ESC integral | 66 válidos, 5 com obrigações não estabelecidas, 2 timeouts | `evidencias/esc-completo.log` |

A execução integral foi concluída com limite de 30 segundos por método. `with warnings` não é evidência de execução defeituosa: identifica uma obrigação que o provador não estabeleceu sob as especificações disponíveis. Um timeout também não demonstra um erro do programa.

## Obrigações ainda abertas

| Método | Resultado no ESC integral |
|---|---|
| `dao.Cardapio.listarBebidas` | Limite de 30 segundos por método |
| `dao.Cardapio.listarPratos` | Limite de 30 segundos por método |
| `dao.FilaDaCozinha.retirarPedido` | Obrigação não estabelecida pelo provador |
| `modelo.Pedido.getItens` | Obrigação não estabelecida pelo provador |
| `modelo.Pedido.listarItens` | Obrigação não estabelecida pelo provador |
| `modelo.Comanda.getPedidos` | Obrigação não estabelecida pelo provador |
| `modelo.Comanda.listarPedidos` | Obrigação não estabelecida pelo provador |

Os dois métodos abstratos são ignorados pelo ESC por não terem corpo; seus contratos são usados nas implementações. A seleção positiva está enumerada publicamente em `esc-metodos.json`. `EstaticoCompleto` não aplica esse filtro.

O método de retirada ainda exige uma prova suficiente dos invariantes do `Pedido` retornado. Os demais casos envolvem cópias `ArrayList`, listagens de texto e chamadas às especificações da biblioteca. Os diagnósticos completos permanecem no log, sem serem convertidos em sucesso por supressão de avisos.

As 66 provas são **modulares**. Cada uma depende dos contratos dos métodos chamados, mesmo quando um chamado tem prova aberta. Por isso não se afirma correção estática integral nem que os testes provem todos os estados possíveis.

## Cenários e oráculos

`RestauranteTest` confere o catálogo original, unidades repetidas, totais, cópias defensivas, erros sem alteração de estado, fechamento e pagamento repetido, proibição de alteração por referência compartilhada, ids manuais, duplicidades, `Integer.MAX_VALUE`, ordem FIFO, estouro do caixa e atomicidade de pagamento falho.

Há 100 cenários gerados com `Random(20261204L)`, três pedidos por comanda e de uma a doze unidades por pedido. O valor esperado é calculado em uma tabela de preços independente dos totais internos. A mesma suíte roda em processos separados no Java comum e no RAC, evitando contaminação pelo singleton.

As defesas para argumentos nulos são executadas separadamente no Java comum. O teste negativo RAC é compilado com `javac` contra o núcleo instrumentado e faz uma chamada que viola uma pré-condição. Ele precisa receber `AssertionError`; sem instrumentação, não passa. A contraprova ESC permanece fora de `src` e deve falhar por somar um centavo indevido.

## Recursos da aula aplicados

| Recurso | Uso |
|---|---|
| `requires`, `ensures`, `\old` | Inclusões, geração de ids e pagamento |
| `invariant` e herança | Produtos válidos, contadores, ids únicos e subclasses |
| `initially`, `constraint` | Estado inicial e fechamento/pagamento irreversíveis |
| `assigns`, `pure`, `spec_pure`, `helper` | Memória alterável e consultas determinísticas |
| Quantificadores e laços | Busca, preservação de prefixos e deslocamento FIFO |
| Casos normais/excepcionais | Consultas inválidas, duplicidades, overflow e estados encerrados |
| `model`, `represents` | Abstração do total em centavos em Pedido e Comanda |
| Ghost e `assert` | Crédito exato do pagamento |
| Aliasing e encapsulamento | Cópias de listas e pedidos encerrados antes do compartilhamento |

O cache monetário começa em zero e tem transições exatas por inclusão. Produtos são imutáveis e pedidos incorporados ficam encerrados. A suíte compara o cache a somas independentes. Não foi formalizada no ESC uma igualdade global com `\sum`, cujo suporte estático limitado é discutido no material da aula.

## Compatibilidade e reprodução

As cláusulas `//+ESC@ loop_writes` são ativadas por `--keys=ESC`. No RAC, a distribuição 21.0.29 apresenta erro interno nessa construção. As demais condições de quadro dos métodos e os invariantes, variantes, pré e pós-condições permanecem ativos. Não há `assume`, novos axiomas ou troca global do modo aritmético para mascarar overflow.

`--rac-compile-to-java-assert` e `java -ea` fazem falhas contratuais encerrarem a suíte. O script obtém os tipos matemáticos que faltam no `jmlruntime.jar` desta distribuição a partir do JDK expandido do OpenJML, gerando apenas um JAR local em `build`. O Java executado é o 21 do PATH; a instalação do OpenJML não é modificada.

`\fresh` não é suportado no caminho RAC utilizado e foi retirado. As novas listas são criadas explicitamente, possuem contratos de tamanho e conteúdo e são testadas por alteração das cópias. A planilha conta somente ocorrências explícitas no núcleo; detalhes por arquivo em `quantitativos.json` e `quantitativos.csv`.

Use `scripts/verificar.ps1 -Modo Tudo` para reproduzir a execução positiva e `-Modo EstaticoCompleto` para conferir todas as obrigações. Os hashes SHA-256 dos 12 fontes verificados estão em `evidencias/resumo.json`.
