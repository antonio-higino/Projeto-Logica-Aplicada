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

	//@ public normal_behavior
	//@   ensures \result == quantidadeDePessoasServida;
	public int getQuantidadeDePessoasServida() {
		return quantidadeDePessoasServida;
	}

	//@ public normal_behavior
	//@   ensures \result == descricao;
	public String getDescricao() {
		return descricao;
	}

	//@ public normal_behavior
	//@   ensures \result == contemGluten;
	public boolean isContemGluten() {
		return contemGluten;
	}

	// Método de apresentação: apenas formata texto; fora do escopo da verificação estática.
	//@ skipesc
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
