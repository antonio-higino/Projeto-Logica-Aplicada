import br.ufrn.imd.dao.FilaDaCozinha;
import br.ufrn.imd.modelo.Pedido;

/** Fora das pré-condições JML: confere as defesas do bytecode Java comum. */
public final class EntradaInvalidaJavaTest {
    public static void main(String[] args) {
        FilaDaCozinha fila = new FilaDaCozinha();
        try {
            fila.adicionarPedidoNaFila(null);
            throw new AssertionError("Aceitou pedido nulo");
        } catch (IllegalArgumentException esperado) {
            if (!fila.estaVazia()) throw new AssertionError("Pedido nulo corrompeu a fila");
        }
        try {
            new Pedido(1, "Cliente", null);
            throw new AssertionError("Aceitou cardápio nulo");
        } catch (IllegalArgumentException esperado) {
            System.out.println("PASSOU: 2 defesas Java para entradas fora das pré-condições");
        }
    }
}
