package br.ufrn.imd.modelo;

/** Produto imutável. Os preços do domínio são expressos em centavos. */
//@ pure
public abstract class Item {
    private final /*@ spec_public @*/ int id;
    private final /*@ spec_public @*/ String nome;
    private final /*@ spec_public @*/ long precoEmCentavos;

    //@ public invariant id > 0;
    //@ public invariant nome.length() > 0;
    //@ public invariant precoEmCentavos >= 0;

    //@ public normal_behavior
    //@ requires id > 0 && nome.length() > 0 && precoEmCentavos >= 0;
    //@ ensures this.id == id && this.nome == nome && this.precoEmCentavos == precoEmCentavos;
    public Item(int id, String nome, long precoEmCentavos) {
        if (id <= 0 || nome.isEmpty() || precoEmCentavos < 0) {
            throw new IllegalArgumentException("Produto inválido");
        }
        this.id = id;
        this.nome = nome;
        this.precoEmCentavos = precoEmCentavos;
    }

    //@ public normal_behavior
    //@ ensures \result == id;
    public final /*@ spec_pure helper @*/ int getId() { return id; }

    //@ public normal_behavior
    //@ ensures \result == nome;
    public final /*@ spec_pure helper @*/ String getNome() { return nome; }

    //@ public normal_behavior
    //@ ensures \result == precoEmCentavos;
    public final /*@ spec_pure helper @*/ long getPrecoEmCentavos() { return precoEmCentavos; }

    /** Conversão para exibição. Os cálculos financeiros usam getPrecoEmCentavos(). */
    //@ public normal_behavior
    //@ ensures \result == precoEmCentavos / 100.0;
    public final /*@ spec_pure helper @*/ double getPreco() { return precoEmCentavos / 100.0; }
}
