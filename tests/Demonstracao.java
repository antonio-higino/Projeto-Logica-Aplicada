import br.ufrn.imd.dao.Banco;
import br.ufrn.imd.modelo.Comanda;
import br.ufrn.imd.modelo.Pedido;

/** Cenário curto para a apresentação, executado em um processo novo. */
public final class Demonstracao {
    public static void main(String[] args) {
        Banco banco = Banco.getInstance();
        Comanda comanda = new Comanda(1, "Cliente da demonstração");
        banco.getBancoComandas().cadastrarComanda(comanda);
        Pedido pedido = new Pedido(1, comanda.getNomeDoCliente(), banco.getCardapio());
        pedido.adicionarItem(1);
        pedido.adicionarItem(5);
        comanda.adicionarPedido(pedido);
        banco.getFilaDaCozinha().adicionarPedidoNaFila(pedido);
        System.out.println(comanda.listarPedidos());
        comanda.pagar(banco);
        System.out.println("Caixa: " + banco.getSaldoEmCentavos() + " centavos");
        try {
            comanda.getPedidos().get(0).adicionarItem(5);
            throw new AssertionError("Deveria bloquear alteração de pedido encerrado");
        } catch (IllegalStateException esperado) {
            System.out.println("Pedido encerrado: alteração bloqueada");
        }
        System.out.println("Primeiro pedido da cozinha: " + banco.getFilaDaCozinha().retirarPedido().getId());
        System.out.println("Fila vazia: " + banco.getFilaDaCozinha().estaVazia());
        System.out.println("Comanda paga: " + comanda.isFoiPaga());
    }
}
