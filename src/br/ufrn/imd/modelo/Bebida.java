package br.ufrn.imd.modelo;

//@ pure
public final class Bebida extends Item {
    private final /*@ spec_public @*/ int quantidadeDeMl;
    private final /*@ spec_public @*/ boolean diet;
    private final /*@ spec_public @*/ boolean light;
    //@ public invariant quantidadeDeMl > 0;

    //@ public normal_behavior
    //@ requires id > 0 && nome.length() > 0 && precoEmCentavos >= 0;
    //@ requires quantidadeDeMl > 0;
    //@ ensures getId() == id && getNome() == nome && getPrecoEmCentavos() == precoEmCentavos;
    //@ ensures this.quantidadeDeMl == quantidadeDeMl && this.diet == diet && this.light == light;
    public Bebida(int id, String nome, long precoEmCentavos, int quantidadeDeMl, boolean diet, boolean light) {
        super(id, nome, precoEmCentavos);
        if (!(quantidadeDeMl > 0)) throw new IllegalArgumentException("Quantidade inválida");
        this.quantidadeDeMl = quantidadeDeMl;
        this.diet = diet;
        this.light = light;
    }

    //@ public normal_behavior
    //@ ensures \result == quantidadeDeMl;
    public /*@ spec_pure helper @*/ int getQuantidadeDeMl() { return quantidadeDeMl; }

    //@ public normal_behavior
    //@ ensures \result == diet;
    public /*@ spec_pure helper @*/ boolean isDiet() { return diet; }

    //@ public normal_behavior
    //@ ensures \result == light;
    public /*@ spec_pure helper @*/ boolean isLight() { return light; }

    //@ public normal_behavior
    //@ ensures \result.length() > 0;
    public String booleanToString() { return (diet ? "É DIET " : "NÃO É DIET ") + (light ? "/ É LIGHT" : "/ NÃO É LIGHT"); }
}
