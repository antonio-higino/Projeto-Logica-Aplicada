import br.ufrn.imd.modelo.Funcionario;

/** Executado somente contra bytecode RAC, com -ea. A falha é intencional. */
public final class ContratoNegativoTest {
    public static void main(String[] args) {
        try {
            new Funcionario(0, "Id inválido");
        } catch (AssertionError erro) {
            System.out.println("PASSOU: RAC detectou violação intencional de pré-condição");
            return;
        }
        throw new AssertionError("O RAC não detectou a pré-condição violada");
    }
}
