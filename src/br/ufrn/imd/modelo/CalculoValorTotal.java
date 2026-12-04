package br.ufrn.imd.modelo;

public interface CalculoValorTotal {

	/**
	 * Calcula o valor total sem alterar o estado do objeto.
	 */
	//@ public normal_behavior
	//@   assigns \nothing;
	//@   ensures \result >= 0;
	/*@ pure @*/ double calcularValorTotal();
}
