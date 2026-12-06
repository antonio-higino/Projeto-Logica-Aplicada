package br.ufrn.imd.modelo;

import java.util.ArrayList;

import br.ufrn.imd.dao.Cardapio;

public class Pedido implements CalculoValorTotal {

	//@ spec_public
	private final int id;
	//@ spec_public
	private final String nomeDoCliente;
	//@ spec_public
	private final Cardapio cardapio;
	//@ spec_public
	private final ArrayList<Item> itens;

	//@ public invariant id >= 1;

	//@ public normal_behavior
	//@   requires id >= 1;
	//@   assigns \nothing;
	//@   ensures this.id == id && this.nomeDoCliente == nomeDoCliente && this.cardapio == cardapio;
	//@   ensures itens.size() == 0;
	public Pedido(int id, String nomeDoCliente, Cardapio cardapio) {
		this.id = id;
		this.nomeDoCliente = nomeDoCliente;
		this.cardapio = cardapio;
		this.itens = new ArrayList<Item>();
	}

	//@ public normal_behavior
	//@   ensures \result == id;
	public /*@ pure @*/ int getId() {
		return id;
	}

	/**
	 * Devolve uma cópia da lista de itens: alterar a cópia não altera o pedido.
	 */
	//@ assigns \nothing;
	//@ ensures \fresh(\result);
	//@ ensures \result.size() == itens.size();
	public ArrayList<Item> getItens() {
		return new ArrayList<Item>(itens);
	}

	//@ public normal_behavior
	//@   ensures \result == nomeDoCliente;
	public /*@ pure @*/ String getNomeDoCliente() {
		return nomeDoCliente;
	}

	//@ ensures \result == calcularValorTotal();
	//@ ensures \result >= 0;
	public /*@ pure @*/ double getValorTotal() {
		return calcularValorTotal();
	}

	/**
	 * Adiciona uma unidade do item do cardápio com o id informado.
	 * Lança IllegalArgumentException se o id não existe no cardápio.
	 */
	//@ public normal_behavior
	//@   requires cardapio.existeItem(id);
	//@   assigns itens.objectState;
	//@   ensures itens.size() == \old(itens.size()) + 1;
	//@   ensures itens.get(itens.size() - 1).getId() == id;
	//@ also
	//@ public exceptional_behavior
	//@   requires !cardapio.existeItem(id);
	//@   assigns \nothing;
	//@   signals_only IllegalArgumentException;
	public void adicionarItem(int id) {
		itens.add(cardapio.getItemEspecifico(id));
	}

	// Método de apresentação: apenas formata texto; fora do escopo da verificação estática.
	//@ skipesc
	public String listarItens() {
		String output = "";
		output += "--Pedido número " + getId() + "--" + "\n";
		output += "Cliente: " + getNomeDoCliente() + "\n";
		output += "  Itens:" + "\n";
		for(Item item : itens) {
			output += "   ->" + item.getNome() + "\n";
		}
		output += "\n";
		return output;
	}

	@Override
	public double calcularValorTotal() {
		double soma = 0;
		//@ maintaining 0 <= i <= itens.size();
		//@ maintaining soma >= 0;
		//@ loop_writes i, soma;
		//@ decreases itens.size() - i;
		for(int i = 0; i < itens.size(); i++) {
			soma += itens.get(i).getPreco();
		}
		return soma;
	}
}
