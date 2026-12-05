# Roteiro da apresentação

Antes da aula, execute o modo `Tudo` no mesmo JDK 21/OpenJML 21.0.29 e mantenha os logs disponíveis. Os slides estão em `entrega`. Os nomes dos integrantes não foram informados; a capa pode recebê-los antes da apresentação.

## Sequência

1. **Problema:** explicar a conta do restaurante e o caso de R$ 26,00 pagos com total posteriormente alterado para R$ 29,50 por uma referência compartilhada ao pedido.
2. **Classes:** mostrar o domínio e os serviços nos diagramas. Destacar `Item` abstrata, herança, interface de cálculo, singleton em memória e compartilhamento de pedidos entre comanda e cozinha.
3. **Invariantes:** abrir `Item`, `Prato` e `Bebida`. Explicar pré-condições dos construtores e propriedades herdadas.
4. **Aliasing:** mostrar `Pedido.encerrar` e `Comanda.adicionarPedido`. Copiar a lista não copia seus objetos; fechar o pedido impede a alteração indireta.
5. **Verificação modular:** ler os contratos de `Banco.adicionarSaldo` e `Comanda.pagar`, incluindo overflow, condições de quadro, `\old` e casos excepcionais. Mostrar o ghost e o `assert` do pagamento.
6. **Laços:** explicar prefixo, variante e conjunto de escrita das cópias de arrays. Na fila, a ordem FIFO passa na suíte, mas a prova integral da retirada permanece aberta.
7. **Quantitativos:** mostrar a planilha e o JSON por classe. Diferenciar os 75 métodos declarados das 66 provas concluídas.
8. **Execução:** rodar os comandos abaixo e explicar o alcance de cada resultado.

```powershell
.\scripts\verificar.ps1 -Modo Demo
.\scripts\verificar.ps1 -Modo Estatico
.\scripts\verificar.ps1 -Modo Dinamico
.\scripts\verificar.ps1 -Modo Contraprova
```

`Demo` mostra uma comanda de 2.600 centavos, o pagamento, o bloqueio da alteração e a retirada da cozinha. `Dinamico` instrumenta todo o núcleo e executa os testes. `Contraprova` rejeita um depósito que soma um centavo a mais do que o contrato permite.

Se solicitado, execute `EstaticoCompleto`. Esse modo inclui todas as obrigações e retorna erro quando não consegue demonstrar alguma. Seus logs também estão nas evidências. Não interpretar timeout como prova de erro de execução, nem a seleção aprovada como prova de todo o sistema.

## Pontos para defender

- Centavos permitem transições financeiras exatas e limites explícitos de `long`.
- Arrays tornam a ordem e a preservação de prefixos visíveis nos contratos, com custo O(n).
- O total parte de zero e cada inclusão especifica o incremento. A suíte usa uma soma independente. Não foi adicionada uma soma quantificada global ao ESC.
- Pré-condição é obrigação do chamador. Seu descumprimento no RAC é erro contratual, mesmo com uma guarda Java.
- As sete obrigações abertas estão listadas em `VERIFICACAO.md`; as afirmações de correção respeitam esse limite.
