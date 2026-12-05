# Adequação para Java 21 e OpenJML

Esta revisão sucede as alterações iniciais da `gustavo-feature`. A `main` permanece como referência histórica. Os fontes JavaFX não foram modificados.

## Alterações

- Projeto Eclipse para Java 21, núcleo UTF-8 e telas excluídas da compilação acadêmica. Bytecode antigo removido do versionamento.
- Dinheiro em `long`, em centavos. Os construtores de produtos e `Banco.adicionarSaldo(long)` recebem centavos. Getters em reais permanecem para exibição.
- Pedido encerrado ao entrar na comanda. Restrições de histórico preservam o fechamento, o estado pago e o total encerrado. Reutilização e alteração são rejeitadas.
- Cópias de arrays internos com contratos de tamanho, posição acrescentada e preservação do prefixo. Getters públicos retornam novas `ArrayList`.
- Contadores sincronizados com ids manuais; duplicidade, esgotamento e overflow tratados.
- Consultas usadas em especificações com pureza e `normal_behavior` explícitos. Getters de referências existentes usam `spec_pure`; helpers retornam campos sem depender dos invariantes.
- Model field `valorEmCentavos` em `Pedido` e `Comanda`, ligado ao cache privado por `represents`. As implementações herdam os contratos de `CalculoValorTotal`.
- Pré-condições e guardas de overflow sem alterar a aritmética padrão do OpenJML. Não foram usados `assume`, axiomas adicionais ou supressão global de avisos para obter as provas.
- Suíte versionada, contraprovas, comandos reproduzíveis, quantitativos, diagramas e slides atualizados.

## Compatibilidade com a distribuição instalada

O OpenJML 21.0.29 do ambiente apresentou erro interno ao instrumentar `loop_writes` no RAC. Essas cláusulas usam `//+ESC@` e são ativadas por `--keys=ESC` no modo estático. Invariantes, variantes, pré e pós-condições continuam instrumentados pelo RAC. As condições de quadro dos métodos não foram desativadas.

A distribuição Windows não inclui todos os tipos matemáticos de JML em `jmlruntime.jar`. O script gera `build/jml-lang.jar` a partir dos tipos já existentes no JDK expandido do OpenJML. Os testes rodam no **Java 21 do PATH**. A instalação não é modificada, e esse JAR gerado não entra no ZIP.

O caminho RAC usado também não suporta `\fresh`. A frescura das listas vem de alocação explícita e regressões; os contratos especificam tamanho e identidade dos elementos. Não foi mantida cláusula `\fresh` que o RAC deixaria de verificar.

## Verificação efetiva

`Tudo` compila o núcleo, checa JML sem avisos, demonstra a seleção pública de 66 métodos, executa 2.419 verificações no Java comum e no RAC e confirma as contraprovas. O ESC integral ainda tem sete métodos com corpo não demonstrados. A verificação modular depende dos contratos desses métodos; não se afirma uma prova integral. Consulte `docs/VERIFICACAO.md` e as evidências.
