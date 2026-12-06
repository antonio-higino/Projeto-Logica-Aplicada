package br.ufrn.imd.dao;

import java.util.ArrayList;

import br.ufrn.imd.modelo.Pedido;

public class FilaDaCozinha {

	//@ spec_public
	private final ArrayList<Pedido> fila;
	//@ spec_public
	private int contadorParaId = 0;

	//@ public invariant contadorParaId >= 0;

	public FilaDaCozinha() {
		fila = new ArrayList<Pedido>();
	}

	//@ public normal_behavior
	//@   assigns fila.objectState;
	//@   ensures fila.size() == \old(fila.size()) + 1;
	//@   ensures fila.get(fila.size() - 1) == pedido;
	public void adicionarPedidoNaFila(Pedido pedido) {
		fila.add(pedido);
	}

	//@ ensures \result <==> fila.size() == 0;
	public /*@ pure @*/ boolean estaVazia() {
		return fila.size() == 0;
	}

	/**
	 * Retira o pedido mais antigo da fila (FIFO).
	 * Lança IllegalStateException se a fila está vazia.
	 * Obs.: ainda não é usado pela interface gráfica.
	 */
	//@ public normal_behavior
	//@   requires !estaVazia();
	//@   assigns fila.objectState;
	//@   ensures \result == \old(fila.get(0));
	//@   ensures fila.size() == \old(fila.size()) - 1;
	//@ also
	//@ public exceptional_behavior
	//@   requires estaVazia();
	//@   assigns \nothing;
	//@   signals_only IllegalStateException;
	public Pedido retirarPedido() {
		if(estaVazia()) {
			throw new IllegalStateException("A fila da cozinha está vazia");
		}
		return fila.remove(0);
	}

	/**
	 * Gera o próximo id de pedido (antes: getContadorParaId, que parecia um getter mas alterava o estado).
	 */
	//@ public normal_behavior
	//@   requires contadorParaId < Integer.MAX_VALUE;
	//@   assigns contadorParaId;
	//@   ensures contadorParaId == \old(contadorParaId) + 1;
	//@   ensures \result == contadorParaId;
	public int gerarProximoId() {
		contadorParaId++;
		return contadorParaId;
	}

	// Método de apresentação: apenas formata texto; fora do escopo da verificação estática.
	//@ skipesc
	public String listarPedidos() {
		String output = "";
		output += "--Historico da Cozinha--";
		output += "\n";
		for (Pedido pedido : fila) {
			output += pedido.listarItens();
		}
		output += "\n";
		return output;
	}
}
