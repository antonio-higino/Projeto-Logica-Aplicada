package br.ufrn.imd.modelo;

/**
 * Funcionário do restaurante. Imutável: id e nome definidos no construtor.
 */
//@ pure
public class Funcionario {

	//@ spec_public
	private final int id;
	//@ spec_public
	private final String nome;

	//@ public invariant id >= 1;

	//@ public normal_behavior
	//@   requires id >= 1;
	//@   ensures this.id == id && this.nome == nome;
	public Funcionario(int id, String nome) {
		this.id = id;
		this.nome = nome;
	}

	//@ public normal_behavior
	//@   ensures \result == id;
	public int getId() {
		return id;
	}

	//@ public normal_behavior
	//@   ensures \result == nome;
	public String getNome() {
		return nome;
	}
}
