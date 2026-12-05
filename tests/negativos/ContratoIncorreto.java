/** Contraprova didática: este arquivo deve FALHAR na verificação, fora do núcleo. */
public final class ContratoIncorreto {
    private /*@ spec_public @*/ int saldo = 0;
    //@ public invariant saldo >= 0;

    //@ public normal_behavior
    //@ requires valor >= 0 && saldo + (\bigint) valor < Integer.MAX_VALUE;
    //@ assigns saldo;
    //@ ensures saldo == \old(saldo) + valor;
    public void depositar(int valor) {
        saldo += valor + 1; // Erro proposital, detectável pela pós-condição.
    }
}
