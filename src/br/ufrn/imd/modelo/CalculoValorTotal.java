package br.ufrn.imd.modelo;

/** Abstração monetária compartilhada por Pedido e Comanda. */
public interface CalculoValorTotal {
    //@ public normal_behavior
    //@ ensures \result >= 0;
    /*@ spec_pure @*/ long getTotalEmCentavos();

    //@ public normal_behavior
    //@ ensures \result == getTotalEmCentavos() / 100.0;
    /*@ spec_pure @*/ double calcularValorTotal();
}
