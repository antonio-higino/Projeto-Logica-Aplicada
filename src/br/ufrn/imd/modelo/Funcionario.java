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
	//@ public invariant !nome.isEmpty();

	//@ public normal_behavior
	//@   requires id >= 1;
	//@   requires !nome.isEmpty();
	//@   ensures this.id == id && this.nome == nome;
	public Funcionario(int id, String nome) {
		this.id = id;
		this.nome = nome;
	}

	public int getId() {
		return id;
	}

	public String getNome() {
		return nome;
	}
}
