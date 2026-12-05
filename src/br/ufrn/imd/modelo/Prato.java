package br.ufrn.imd.modelo;

//@ pure
public final class Prato extends Item {
    private final /*@ spec_public @*/ int quantidadeDePessoasServida;
    private final /*@ spec_public @*/ String descricao;
    private final /*@ spec_public @*/ boolean contemGluten;
    //@ public invariant quantidadeDePessoasServida >= 1;

    //@ public normal_behavior
    //@ requires id > 0 && nome.length() > 0 && precoEmCentavos >= 0;
    //@ requires quantidadeDePessoasServida >= 1;
    //@ ensures getId() == id && getNome() == nome && getPrecoEmCentavos() == precoEmCentavos;
    //@ ensures this.quantidadeDePessoasServida == quantidadeDePessoasServida && this.descricao == descricao && this.contemGluten == contemGluten;
    public Prato(int id, String nome, long precoEmCentavos, int quantidadeDePessoasServida, String descricao, boolean contemGluten) {
        super(id, nome, precoEmCentavos);
        if (!(quantidadeDePessoasServida >= 1)) throw new IllegalArgumentException("Quantidade inválida");
        this.quantidadeDePessoasServida = quantidadeDePessoasServida;
        this.descricao = descricao;
        this.contemGluten = contemGluten;
    }

    //@ public normal_behavior
    //@ ensures \result == quantidadeDePessoasServida;
    public /*@ spec_pure helper @*/ int getQuantidadeDePessoasServida() { return quantidadeDePessoasServida; }

    //@ public normal_behavior
    //@ ensures \result == descricao;
    public /*@ spec_pure helper @*/ String getDescricao() { return descricao; }

    //@ public normal_behavior
    //@ ensures \result == contemGluten;
    public /*@ spec_pure helper @*/ boolean isContemGluten() { return contemGluten; }

    //@ public normal_behavior
    //@ ensures \result.length() > 0;
    public String booleanToString() { return contemGluten ? "CONTÉM GLÚTEN" : "NÃO CONTÉM GLÚTEN"; }
}
