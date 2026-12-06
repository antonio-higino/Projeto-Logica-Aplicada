package br.ufrn.imd.modelo;

import java.util.ArrayList;

import br.ufrn.imd.dao.Banco;

public class Comanda implements CalculoValorTotal {

	//@ spec_public
	private final int id;
	//@ spec_public
	private final String nomeDoCliente;
	//@ spec_public
	private final ArrayList<Pedido> pedidos;
	//@ spec_public
	private boolean foiPaga = false;

	//@ public invariant id >= 1;
	//@ public initially !foiPaga;
	// Uma comanda paga continua paga (restrição de história).
	//@ public constraint \old(foiPaga) ==> foiPaga;

	//@ public normal_behavior
	//@   requires id >= 1;
	//@   assigns \nothing;
	//@   ensures this.id == id && this.nomeDoCliente == nomeDoCliente;
	//@   ensures pedidos.size() == 0 && !foiPaga;
	public Comanda(int id, String nomeDoCliente) {
		this.id = id;
		this.nomeDoCliente = nomeDoCliente;
		this.pedidos = new ArrayList<Pedido>();
	}

	//@ public normal_behavior
	//@   ensures \result == id;
	public /*@ pure @*/ int getId() {
		return id;
	}

	//@ public normal_behavior
	//@   ensures \result == nomeDoCliente;
	public /*@ pure @*/ String getNomeDoCliente() {
		return nomeDoCliente;
	}

	/**
	 * Devolve uma cópia da lista de pedidos: alterar a cópia não altera a comanda.
	 */
	//@ assigns \nothing;
	//@ ensures \fresh(\result);
	//@ ensures \result.size() == pedidos.size();
	public ArrayList<Pedido> getPedidos() {
		return new ArrayList<Pedido>(pedidos);
	}

	//@ ensures \result == calcularValorTotal();
	//@ ensures \result >= 0;
	public /*@ pure @*/ double getValorTotal() {
		return calcularValorTotal();
	}

	//@ public normal_behavior
	//@   ensures \result == foiPaga;
	public /*@ pure @*/ boolean isFoiPaga() {
		return foiPaga;
	}

	/**
	 * Só é possível adicionar pedidos a uma comanda que ainda não foi paga.
	 */
	//@ public normal_behavior
	//@   requires !foiPaga;
	//@   assigns pedidos.objectState;
	//@   ensures pedidos.size() == \old(pedidos.size()) + 1;
	//@   ensures !foiPaga;
	//@ also
	//@ public exceptional_behavior
	//@   requires foiPaga;
	//@   assigns \nothing;
	//@   signals_only IllegalStateException;
	public void adicionarPedido(Pedido pedido) {
		if(foiPaga) {
			throw new IllegalStateException("A comanda já foi paga");
		}
		pedidos.add(pedido);
	}

	/**
	 * Paga a comanda: credita o total no caixa e marca a comanda como paga.
	 */
	//@ public normal_behavior
	//@   requires !foiPaga;
	//@   assigns foiPaga, banco.saldoDoCaixa;
	//@   ensures foiPaga;
	//@   ensures banco.getSaldoDoCaixa() == \old(banco.getSaldoDoCaixa()) + \old(calcularValorTotal());
	//@ also
	//@ public exceptional_behavior
	//@   requires foiPaga;
	//@   assigns \nothing;
	//@   signals_only IllegalStateException;
	public void pagar(Banco banco) {
		if(foiPaga) {
			throw new IllegalStateException("A comanda já foi paga");
		}
		banco.adicionarSaldo(calcularValorTotal());
		foiPaga = true;
	}

	// Método de apresentação: apenas formata texto; fora do escopo da verificação estática.
	//@ skipesc
	public String listarPedidos() {
		String output = "";
		output += "Comanda número " + getId() + ":" + "\n";
		output += "Pedidos desta comanda: " + "\n";
		for(Pedido pedido : pedidos) {
			output += pedido.listarItens();
		}
		output += "Valor Total da comanda: R$ " + getValorTotal() + "\n";
		return output;
	}

	@Override
	public double calcularValorTotal() {
		double soma = 0;
		//@ maintaining 0 <= i <= pedidos.size();
		//@ maintaining soma >= 0;
		//@ loop_writes i, soma;
		//@ decreases pedidos.size() - i;
		for(int i = 0; i < pedidos.size(); i++) {
			soma += pedidos.get(i).getValorTotal();
		}
		return soma;
	}
}
