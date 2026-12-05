import br.ufrn.imd.dao.*;
import br.ufrn.imd.modelo.*;
import java.util.Random;

/** Regressões executadas no bytecode normal e no bytecode instrumentado por JML. */
public final class RestauranteTest {
    private static int verificacoes;

    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) throw new AssertionError(descricao);
        verificacoes++;
    }

    private static void esperar(Class<? extends RuntimeException> tipo, Runnable acao) {
        try {
            acao.run();
        } catch (RuntimeException erro) {
            verificar(tipo.isInstance(erro), "Exceção esperada: " + tipo + ", recebida: " + erro);
            return;
        }
        throw new AssertionError("Não lançou " + tipo.getSimpleName());
    }

    public static void main(String[] args) {
        Banco banco = Banco.getInstance();
        Cardapio cardapio = banco.getCardapio();
        verificar(banco == Banco.getInstance(), "Singleton");
        verificar(banco.getSaldoEmCentavos() == 0, "Caixa inicial vazio");
        long[] precos = {2250, 2700, 5350, 1800, 350, 550, 450, 500};
        for (int id = 1; id <= 8; id++) {
            Item item = cardapio.getItemEspecifico(id);
            verificar(cardapio.existeItem(id), "Produto cadastrado");
            verificar(item.getId() == id && item.getPrecoEmCentavos() == precos[id - 1], "Catálogo original");
            verificar(item.getPreco() == precos[id - 1] / 100.0, "Exibição em reais");
        }
        verificar(!cardapio.existeItem(0) && !cardapio.existeItem(9), "Limites do catálogo");
        esperar(IllegalArgumentException.class, () -> cardapio.getItemEspecifico(0));
        esperar(IllegalArgumentException.class, () -> cardapio.getItemEspecifico(Integer.MAX_VALUE));
        verificar(cardapio.listarPratos().contains("Salmão"), "Codificação UTF-8");
        verificar(cardapio.listarBebidas().contains("Guaraná"), "Listagem de bebidas");

        Pedido pedido = new Pedido(1, "Cliente", cardapio);
        verificar(pedido.getTotalEmCentavos() == 0 && !pedido.isEncerrado(), "Pedido inicial");
        pedido.adicionarItem(1);
        pedido.adicionarItem(5);
        verificar(pedido.getTotalEmCentavos() == 2600 && pedido.getQuantidadeDeItens() == 2, "Unidades e total");
        esperar(IllegalArgumentException.class, () -> pedido.adicionarItem(99));
        verificar(pedido.getQuantidadeDeItens() == 2 && pedido.getTotalEmCentavos() == 2600, "Erro não muda pedido");
        pedido.getItens().clear();
        verificar(pedido.getQuantidadeDeItens() == 2, "Cópia defensiva dos itens");

        Comanda comanda = new Comanda(1, "Cliente");
        verificar(!comanda.isFoiPaga() && comanda.getTotalEmCentavos() == 0, "Comanda inicial");
        comanda.adicionarPedido(pedido);
        verificar(pedido.isEncerrado(), "Inserção encerra pedido");
        esperar(IllegalStateException.class, () -> pedido.adicionarItem(5));
        comanda.getPedidos().clear();
        verificar(comanda.getQuantidadeDePedidos() == 1, "Cópia defensiva dos pedidos");
        esperar(IllegalStateException.class, () -> comanda.adicionarPedido(pedido));
        comanda.pagar(banco);
        verificar(comanda.isFoiPaga() && banco.getSaldoEmCentavos() == 2600, "Pagamento exato");
        esperar(IllegalStateException.class, () -> comanda.pagar(banco));
        esperar(IllegalStateException.class, () -> comanda.adicionarPedido(new Pedido(2, "Cliente", cardapio)));
        esperar(IllegalStateException.class, () -> comanda.getPedidos().get(0).adicionarItem(5));
        verificar(comanda.getTotalEmCentavos() == 2600 && banco.getSaldoEmCentavos() == 2600,
                "Regressão: referência compartilhada não altera comanda paga");
        CalculoValorTotal abstracao = comanda;
        verificar(abstracao.getTotalEmCentavos() == 2600 && abstracao.calcularValorTotal() == 26.0, "Contrato da interface");

        ComandaDAO comandas = new ComandaDAO();
        comandas.cadastrarComanda(new Comanda(20, "Manual"));
        verificar(comandas.gerarProximoId() == 21, "Id após cadastro manual");
        verificar(comandas.getComandaEspecifica(20).getNomeDoCliente().equals("Manual"), "Busca por id");
        esperar(IllegalArgumentException.class, () -> comandas.cadastrarComanda(new Comanda(20, "Repetida")));
        esperar(IllegalArgumentException.class, () -> comandas.getComandaEspecifica(-1));
        comandas.cadastrarComanda(new Comanda(Integer.MAX_VALUE, "Limite"));
        esperar(IllegalStateException.class, () -> comandas.gerarProximoId());
        verificar(comandas.buscarComanda(Integer.MAX_VALUE), "Último id representável");

        FuncionarioDAO funcionarios = new FuncionarioDAO();
        verificar(!funcionarios.buscarFuncionario("Ana"), "Cadastro vazio");
        funcionarios.cadastrarFuncionario(new Funcionario(10, "Ana"));
        verificar(funcionarios.buscarFuncionario("Ana") && !funcionarios.buscarFuncionario("ana"), "Busca exata de nome");
        verificar(funcionarios.gerarProximoId() == 11, "Contador de funcionários");
        esperar(IllegalArgumentException.class, () -> funcionarios.cadastrarFuncionario(new Funcionario(10, "Outra")));
        funcionarios.cadastrarFuncionario(new Funcionario(Integer.MAX_VALUE, "Limite"));
        esperar(IllegalStateException.class, () -> funcionarios.gerarProximoId());

        FilaDaCozinha fila = new FilaDaCozinha();
        verificar(fila.estaVazia(), "Fila inicialmente vazia");
        esperar(IllegalStateException.class, () -> fila.retirarPedido());
        Pedido segundo = new Pedido(30, "Cliente", cardapio);
        fila.adicionarPedidoNaFila(pedido);
        fila.adicionarPedidoNaFila(segundo);
        verificar(fila.gerarProximoId() == 31, "Contador de pedidos sincronizado");
        verificar(fila.retirarPedido() == pedido && fila.retirarPedido() == segundo && fila.estaVazia(), "Ordem FIFO");
        fila.adicionarPedidoNaFila(new Pedido(Integer.MAX_VALUE, "Limite", cardapio));
        esperar(IllegalStateException.class, () -> fila.gerarProximoId());

        Random aleatorio = new Random(20261204L);
        long caixaEsperado = 2600;
        for (int caso = 0; caso < 100; caso++) {
            Comanda conta = new Comanda(caso + 100, "Cenário " + caso);
            long totalConta = 0;
            for (int numero = 0; numero < 3; numero++) {
                Pedido p = new Pedido(numero + 1, "Cenário " + caso, cardapio);
                long totalPedido = 0;
                int quantidade = aleatorio.nextInt(12) + 1;
                for (int unidade = 0; unidade < quantidade; unidade++) {
                    int id = aleatorio.nextInt(8) + 1;
                    p.adicionarItem(id);
                    totalPedido += precos[id - 1];
                    verificar(p.getTotalEmCentavos() == totalPedido, "Soma independente a cada inclusão");
                }
                conta.adicionarPedido(p);
                totalConta += totalPedido;
                verificar(conta.getTotalEmCentavos() == totalConta, "Soma independente da comanda");
            }
            conta.pagar(banco);
            caixaEsperado += totalConta;
            verificar(banco.getSaldoEmCentavos() == caixaEsperado, "Crédito de cada comanda");
        }

        // Os casos extremos vêm por último porque o Banco mantém estado singleton.
        esperar(IllegalArgumentException.class, () -> banco.adicionarSaldo(-1));
        verificar(banco.getSaldoEmCentavos() == caixaEsperado, "Crédito negativo preserva saldo");
        banco.adicionarSaldo(Long.MAX_VALUE - caixaEsperado);
        verificar(banco.getSaldoEmCentavos() == Long.MAX_VALUE, "Maior saldo representável");
        esperar(ArithmeticException.class, () -> banco.adicionarSaldo(1));
        Comanda excedente = new Comanda(999, "Excesso");
        Pedido p = new Pedido(999, "Excesso", cardapio);
        p.adicionarItem(5);
        excedente.adicionarPedido(p);
        esperar(ArithmeticException.class, () -> excedente.pagar(banco));
        verificar(!excedente.isFoiPaga() && banco.getSaldoEmCentavos() == Long.MAX_VALUE, "Pagamento falho é atômico");
        System.out.println("PASSOU: " + verificacoes + " verificações de comportamento");
    }
}
