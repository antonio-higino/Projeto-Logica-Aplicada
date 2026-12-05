package br.ufrn.imd.dao;

import br.ufrn.imd.modelo.Pedido;

/** Fila FIFO em memória. Remover o primeiro preserva a ordem dos demais. */
public final class FilaDaCozinha {
    private /*@ spec_public nullable @*/ Pedido /*@ non_null @*/ [] fila;
    private /*@ spec_public @*/ int contadorParaId = 0;
    //@ public invariant contadorParaId >= 0;
    //@ public invariant (\forall int i; 0 <= i < fila.length; fila[i] != null && 0 < fila[i].id <= contadorParaId);

    //@ public normal_behavior
    //@ assigns \nothing;
    //@ ensures fila.length == 0 && contadorParaId == 0;
    public FilaDaCozinha() { fila = new Pedido[0]; }

    //@ public normal_behavior
    //@ requires fila.length < Integer.MAX_VALUE;
    //@ assigns fila, contadorParaId;
    //@ ensures fila.length == \old(fila.length) + 1 && fila[fila.length - 1] == pedido;
    //@ ensures (\forall int i; 0 <= i < \old(fila.length); fila[i] == \old(fila[i]));
    //@ ensures contadorParaId == (\old(contadorParaId) < pedido.id ? pedido.id : \old(contadorParaId));
    //@ also public exceptional_behavior
    //@ requires fila.length == Integer.MAX_VALUE;
    //@ assigns \nothing;
    //@ signals_only IllegalStateException;
    public void adicionarPedidoNaFila(Pedido pedido) {
        if (pedido == null) throw new IllegalArgumentException("Pedido obrigatório");
        if (fila.length == Integer.MAX_VALUE) throw new IllegalStateException("Capacidade excedida");
        /*@ nullable @*/ Pedido[] nova = new Pedido[fila.length + 1];
        //@ maintaining 0 <= i <= fila.length;
        //@ maintaining (\forall int k; 0 <= k < i; nova[k] == fila[k]);
        //+ESC@ loop_writes i, nova[*];
        //@ decreases fila.length - i;
        for (int i = 0; i < fila.length; i++) nova[i] = fila[i];
        nova[fila.length] = pedido;
        fila = nova;
        if (contadorParaId < pedido.getId()) contadorParaId = pedido.getId();
    }

    //@ public normal_behavior
    //@ ensures \result <==> fila.length == 0;
    public /*@ spec_pure helper @*/ boolean estaVazia() { return fila.length == 0; }

    //@ public normal_behavior
    //@ requires fila.length > 0;
    //@ assigns fila;
    //@ ensures \result == \old(fila[0]);
    //@ ensures fila.length == \old(fila.length) - 1;
    //@ ensures (\forall int i; 0 <= i < fila.length; fila[i] == \old(fila[i + 1]));
    //@ also public exceptional_behavior
    //@ requires fila.length == 0;
    //@ assigns \nothing;
    //@ signals_only IllegalStateException;
    public Pedido retirarPedido() {
        if (fila.length == 0) throw new IllegalStateException("Fila vazia");
        Pedido primeiro = fila[0];
        /*@ nullable @*/ Pedido[] nova = new Pedido[fila.length - 1];
        //@ maintaining 0 <= i <= nova.length;
        //@ maintaining (\forall int k; 0 <= k < i; nova[k] == fila[k + 1]);
        //+ESC@ loop_writes i, nova[*];
        //@ decreases nova.length - i;
        for (int i = 0; i < nova.length; i++) nova[i] = fila[i + 1];
        fila = nova;
        return primeiro;
    }

    //@ public normal_behavior
    //@ requires contadorParaId < Integer.MAX_VALUE;
    //@ assigns contadorParaId;
    //@ ensures contadorParaId == \old(contadorParaId) + 1 && \result == contadorParaId;
    //@ also public exceptional_behavior
    //@ requires contadorParaId == Integer.MAX_VALUE;
    //@ assigns \nothing;
    //@ signals_only IllegalStateException;
    public int gerarProximoId() {
        if (contadorParaId == Integer.MAX_VALUE) throw new IllegalStateException("Ids esgotados");
        return ++contadorParaId;
    }

    //@ public normal_behavior
    //@ assigns \nothing;
    public String listarPedidos() {
        String output = "--Historico da Cozinha--\n";
        for (/*@ nullable @*/ Pedido pedido : fila) output += pedido.listarItens();
        return output + "\n";
    }
}
