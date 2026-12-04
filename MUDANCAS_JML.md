# Projeto-LP2 com especificações JML: mudanças e verificação

Cópia do Projeto-LP2 (restaurante, JavaFX) com refatorações para permitir especificação com JML/OpenJML (Aula 18).
O projeto original não foi alterado. Todas as mudanças estão nesta cópia.

## 1. O que mudou

### Modelo e DAO (reescritos, com contratos JML)

| Arquivo | Mudança |
|---|---|
| `modelo/Item`, `Prato`, `Bebida` | Imutáveis: construtor com parâmetros, sem setters. Invariantes `id >= 1`, `nome` não vazio, `preco >= 0` (`Prato`: `>= 1` pessoa; `Bebida`: `ml > 0`). Classes `pure`. |
| `modelo/Funcionario` | Imutável, construtor `(id, nome)`, `nome` obrigatório. |
| `modelo/CalculoValorTotal` | `calcularValorTotal()` passa a **devolver** o valor e ser `pure` (antes: `void`, gravava `valorTotal`). |
| `modelo/Pedido` | Recebe `id`, `nome` e o `Cardapio` no construtor (antes: `new Cardapio()` a cada item). `getValorTotal()` puro. `getItens()` devolve cópia. `adicionarItem` lança `IllegalArgumentException` para id inexistente (antes: entrava `null` na lista). |
| `modelo/Comanda` | Construtor `(id, nomeDoCliente)`. `getValorTotal()` puro. `getPedidos()` devolve cópia. `adicionarPedido` exige comanda não paga (`IllegalStateException`). **Novo `pagar(Banco)`**: credita o total no caixa e marca como paga. `constraint`: comanda paga continua paga. `setFoiPaga` e `setValorTotal` removidos. |
| `dao/Cardapio` | Novo `existeItem(id)` puro. `getItemEspecifico` lança `IllegalArgumentException` (antes: `null`). Itens criados com construtores. |
| `dao/ComandaDAO` | `getContadorParaId()` renomeado para `gerarProximoId()` (tinha efeito colateral). Invariante de ids únicos. `cadastrarComanda` rejeita id repetido. `getComandaEspecifica` lança exceção se não existe (antes: `null`). |
| `dao/FuncionarioDAO` | `gerarProximoId()`. `buscarFuncionario` seguro (nome nunca nulo). |
| `dao/FilaDaCozinha` | `gerarProximoId()`. **Novos** `estaVazia()` e `retirarPedido()` (FIFO). Ainda não usados pela interface. |
| `dao/Banco` | `adicionarSaldo` exige `pagamento >= 0` e é o único modo de alterar o saldo (`setSaldoDoCaixa` removido). Invariante `saldoDoCaixa >= 0`. `banco` estático declarado `nullable`. |

### Controllers (só adaptação às novas assinaturas, mesmo comportamento)

- `TelaCardapioController`: `new Pedido(id, nome, banco.getCardapio())`; usa o cardápio do `Banco` na exibição.
- `TelaPagamentoController`: `comanda.pagar(banco)` no lugar de somar, `adicionarSaldo` e `setFoiPaga`.
- `TelaIdentificacaoClienteController`, `TelaIdentificacaoFuncionarioController`: construtores com parâmetros e `gerarProximoId()`.

A pasta `bin/` (classes compiladas do original) foi removida da cópia; o Eclipse a regenera.

## 2. Bugs do original que deixam de existir

1. `Pedido.adicionarItem(idInexistente)` inseria `null` na lista e o total depois dava `NullPointerException`. Agora falha na hora, com `IllegalArgumentException`.
2. `Funcionario` sem nome (`nome == null`) quebrava `buscarFuncionario`. Agora o nome é obrigatório.
3. Getters com efeito colateral (`getValorTotal`, `getContadorParaId`) deixam de existir; os métodos que alteram estado têm nome e contrato próprios.
4. `getPedidos()` e `getItens()` expunham as listas internas; agora devolvem cópias.
5. O modelo aceitava pedido em comanda já paga e pagamento duplo (só o controller impedia). Agora o próprio modelo recusa.

## 3. Mapa para os tópicos da aula

| Tópico | Onde aparece |
|---|---|
| `requires` / `ensures` / `\old` | `Banco.adicionarSaldo`, `Comanda.pagar`, `FilaDaCozinha`, `gerarProximoId` |
| Invariantes | `Item`, `Funcionario`, `Comanda`, `Banco` (saldo), `ComandaDAO` (ids únicos), `Cardapio` |
| `initially` / `constraint` | `Comanda` (`!foiPaga` ao nascer; `\old(foiPaga) ==> foiPaga`) |
| `nullable` / `non_null` | `Banco.banco` (`nullable`); demais referências não nulas por padrão |
| `pure` / `assigns` | classes `Item`, `Prato`, `Bebida`, `Funcionario`; `existeItem`, `buscarComanda`, `getValorTotal` |
| Laços (`maintaining`, `loop_writes`, `decreases`) | `existeItem`, `getItemEspecifico`, `buscarComanda`, `getComandaEspecifica`, `buscarFuncionario`, `calcularValorTotal` (Pedido e Comanda) |
| `normal_behavior` / `exceptional_behavior` / `also` / `signals_only` | `adicionarItem`, `adicionarPedido`, `pagar`, `cadastrarComanda`, `getItemEspecifico`, `getComandaEspecifica`, `retirarPedido` |
| Exposição de representação / `\fresh` | `getItens()` e `getPedidos()` |
| Verificação modular | `Comanda.pagar` usa só o contrato de `Banco.adicionarSaldo` |
| Aliasing | `Pedido` e `Banco` compartilham o mesmo `Cardapio`, agora de forma explícita |

## 4. O que foi verificado e o que não foi

**Feito (executado aqui):**
- `javac` compila `modelo` e `dao` sem erros nem avisos (`-Xlint:all`).
- Todo o código, incluindo controllers e `MainApp`, compila contra stubs mínimos do JavaFX (o JavaFX real não está disponível no ambiente). Isso valida as chamadas ao modelo nos controllers.
- Regressão: um cenário completo (cardápio, comanda, dois pedidos, pagamento, fila, funcionário) rodou no código original e no refatorado. As 77 linhas de saída são **idênticas**.
- 22 testes de comportamento novos passaram (exceções, cópias defensivas, pagamento, fila FIFO, ids).

**Não feito:**
- **O OpenJML não foi executado** (não está instalado e o ambiente não tem rede). Os contratos JML foram escritos seguindo a aula e a sintaxe do OpenJML, mas **não foram verificados**. Podem aparecer avisos ou falhas ao rodar, em especial:
  - `assigns itens.objectState` / `fila.objectState` sobre `ArrayList` (a forma exata depende das especificações da biblioteca no OpenJML);
  - invariantes quantificados sobre `ArrayList` (`menu.get(i)`, `comandas.get(i)`);
  - provas com `double` (`\result >= 0` nos totais), cujo suporte no OpenJML é limitado.
- As telas JavaFX não foram executadas, só compiladas contra stubs.
- Não aplicado: preços em `long` (centavos), método abstrato em `Item`, array no lugar de `ArrayList`, `model field` em `CalculoValorTotal`.
- `Relatorio_Tecnico.pdf` e `Diagrama_de_Classes_Final.pdf` descrevem o projeto original e estão desatualizados.

## 5. Como rodar o OpenJML (na sua máquina)

Os fontes estão em ISO-8859-1, como no original. Verifique só `modelo` e `dao` (os controllers precisam do JavaFX 16):

```
openjml --esc --progress -encoding ISO-8859-1 -sourcepath src \
  $(find src/br/ufrn/imd/modelo src/br/ufrn/imd/dao -name '*.java')
```

Para a checagem dinâmica, troque `--esc` por `--rac`. Se alguma cláusula for rejeitada, mande a saída para ajustarmos as especificações.
