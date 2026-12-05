package br.ufrn.imd.modelo;

/** Funcionário imutável, identificado por um id positivo. */
//@ pure
public final class Funcionario {
    private final /*@ spec_public @*/ int id;
    private final /*@ spec_public @*/ String nome;
    //@ public invariant id > 0 && nome.length() > 0;

    //@ public normal_behavior
    //@ requires id > 0 && nome.length() > 0;
    //@ ensures this.id == id && this.nome == nome;
    public Funcionario(int id, String nome) {
        if (id <= 0 || nome.isEmpty()) throw new IllegalArgumentException("Funcionário inválido");
        this.id = id;
        this.nome = nome;
    }

    //@ public normal_behavior
    //@ ensures \result == id;
    public /*@ spec_pure helper @*/ int getId() { return id; }

    //@ public normal_behavior
    //@ ensures \result == nome;
    public /*@ spec_pure helper @*/ String getNome() { return nome; }
}
