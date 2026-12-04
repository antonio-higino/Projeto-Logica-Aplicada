package br.ufrn.imd.modelo;

//@ pure
public class Prato extends Item {

	//@ spec_public
	private final int quantidadeDePessoasServida;
	//@ spec_public
	private final String descricao;
	//@ spec_public
	private final boolean contemGluten;

	//@ public invariant quantidadeDePessoasServida >= 1;

	//@ public normal_behavior
	//@   requires id >= 1;
	//@   requires !nome.isEmpty();
	//@   requires preco >= 0;
	//@   requires quantidadeDePessoasServida >= 1;
	//@   ensures getId() == id && getNome() == nome && getPreco() == preco;
	//@   ensures this.quantidadeDePessoasServida == quantidadeDePessoasServida;
	//@   ensures this.descricao == descricao && this.contemGluten == contemGluten;
	public Prato(int id, String nome, double preco, int quantidadeDePessoasServida,
			String descricao, boolean contemGluten) {
		super(id, nome, preco);
		this.quantidadeDePessoasServida = quantidadeDePessoasServida;
		this.descricao = descricao;
		this.contemGluten = contemGluten;
	}

	public int getQuantidadeDePessoasServida() {
		return quantidadeDePessoasServida;
	}

	public String getDescricao() {
		return descricao;
	}

	public boolean isContemGluten() {
		return contemGluten;
	}

	public String booleanToString() {
		String output = "";
		if(isContemGluten()) {
			output += "CONTÉM GLÚTEN";
		}else {
			output += "NÃO CONTÉM GLÚTEN";
		}
		return output;
	}
}
