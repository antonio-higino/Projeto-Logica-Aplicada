package br.ufrn.imd.modelo;

//@ pure
public class Bebida extends Item {

	//@ spec_public
	private final int quantidadeDeMl;
	//@ spec_public
	private final boolean light;
	//@ spec_public
	private final boolean diet;

	//@ public invariant quantidadeDeMl > 0;

	//@ public normal_behavior
	//@   requires id >= 1;
	//@   requires preco >= 0;
	//@   requires quantidadeDeMl > 0;
	//@   ensures getId() == id && getNome() == nome && getPreco() == preco;
	//@   ensures this.quantidadeDeMl == quantidadeDeMl;
	//@   ensures this.diet == diet && this.light == light;
	public Bebida(int id, String nome, double preco, int quantidadeDeMl,
			boolean diet, boolean light) {
		super(id, nome, preco);
		this.quantidadeDeMl = quantidadeDeMl;
		this.diet = diet;
		this.light = light;
	}

	//@ public normal_behavior
	//@   ensures \result == quantidadeDeMl;
	public int getQuantidadeDeMl() {
		return quantidadeDeMl;
	}

	//@ public normal_behavior
	//@   ensures \result == light;
	public boolean isLight() {
		return light;
	}

	//@ public normal_behavior
	//@   ensures \result == diet;
	public boolean isDiet() {
		return diet;
	}

	// Método de apresentação: apenas formata texto; fora do escopo da verificação estática.
	//@ skipesc
	public String booleanToString() {
		String output = "";
		if(isDiet()) {
			output += "É DIET ";
		}else {
			output += "NÃO É DIET ";
		}
		if(isLight()) {
			output += "/ É LIGHT";
		}else {
			output += "/ NÃO É LIGHT";
		}
		return output;
	}
}
