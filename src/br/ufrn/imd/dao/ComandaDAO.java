package br.ufrn.imd.dao;

import java.util.ArrayList;

import br.ufrn.imd.modelo.Comanda;

public class ComandaDAO {

	//@ spec_public
	private final ArrayList<Comanda> comandas;
	//@ spec_public
	private int contadorParaId = 0;

	//@ public invariant contadorParaId >= 0;
	// Não existem duas comandas com o mesmo id.
	//@ public invariant (\forall int i, j; 0 <= i < j < comandas.size(); comandas.get(i).getId() != comandas.get(j).getId());

	public ComandaDAO() {
		comandas = new ArrayList<Comanda>();
	}

	/**
	 * Cadastra a comanda. Lança IllegalArgumentException se já existe comanda com o mesmo id.
	 */
	//@ public normal_behavior
	//@   requires !buscarComanda(comanda.getId());
	//@   assigns comandas.objectState;
	//@   ensures buscarComanda(comanda.getId());
	//@ also
	//@ public exceptional_behavior
	//@   requires buscarComanda(comanda.getId());
	//@   assigns \nothing;
	//@   signals_only IllegalArgumentException;
	public void cadastrarComanda(Comanda comanda) {
		if(buscarComanda(comanda.getId())) {
			throw new IllegalArgumentException("Já existe comanda com id " + comanda.getId());
		}
		comandas.add(comanda);
	}

	/**
	 * Gera o próximo id de comanda (antes: getContadorParaId, que parecia um getter mas alterava o estado).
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

	/**
	 * Devolve a comanda com o id informado.
	 * Lança IllegalArgumentException se não existe (use buscarComanda antes).
	 */
	//@ public normal_behavior
	//@   requires buscarComanda(id);
	//@   assigns \nothing;
	//@   ensures \result.getId() == id;
	//@ also
	//@ public exceptional_behavior
	//@   requires !buscarComanda(id);
	//@   assigns \nothing;
	//@   signals_only IllegalArgumentException;
	public Comanda getComandaEspecifica(int id) {
		//@ maintaining 0 <= i <= comandas.size();
		//@ maintaining (\forall int k; 0 <= k < i; comandas.get(k).getId() != id);
		//@ loop_writes i;
		//@ decreases comandas.size() - i;
		for(int i = 0; i < comandas.size(); i++) {
			if(comandas.get(i).getId() == id) {
				return comandas.get(i);
			}
		}
		throw new IllegalArgumentException("Não existe comanda com id " + id);
	}

	//@ ensures \result <==> (\exists int i; 0 <= i < comandas.size(); comandas.get(i).getId() == id);
	public /*@ pure @*/ boolean buscarComanda(int id) {
		//@ maintaining 0 <= i <= comandas.size();
		//@ maintaining (\forall int k; 0 <= k < i; comandas.get(k).getId() != id);
		//@ loop_writes i;
		//@ decreases comandas.size() - i;
		for(int i = 0; i < comandas.size(); i++) {
			if(comandas.get(i).getId() == id) {
				return true;
			}
		}
		return false;
	}
}
