package br.ufrn.imd.modelo;

/**
 * Item do cardápio. Imutável: id, nome e preço são definidos no construtor.
 */
//@ pure
public abstract class Item {

	//@ spec_public
	private final int id;
	//@ spec_public
	private final String nome;
	//@ spec_public
	private final double preco;

	//@ public invariant id >= 1;
	//@ public invariant preco >= 0;

	//@ public normal_behavior
	//@   requires id >= 1;
	//@   requires preco >= 0;
	//@   ensures this.id == id && this.nome == nome && this.preco == preco;
	public Item(int id, String nome, double preco) {
		this.id = id;
		this.nome = nome;
		this.preco = preco;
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

	//@ public normal_behavior
	//@   ensures \result == preco;
	//@   ensures \result >= 0;
	public double getPreco() {
		return preco;
	}
}
