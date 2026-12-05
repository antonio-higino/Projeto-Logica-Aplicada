package br.ufrn.imd.modelo;

import java.util.ArrayList;
import br.ufrn.imd.dao.Banco;

/** Conta do cliente. Todo pedido incorporado é encerrado antes de ser compartilhado. */
public final class Comanda implements CalculoValorTotal {
    //@ public model long valorEmCentavos;
    private final /*@ spec_public @*/ int id;
    private final /*@ spec_public @*/ String nomeDoCliente;
    private /*@ spec_public nullable @*/ Pedido /*@ non_null @*/ [] pedidos;
    private /*@ spec_public @*/ long totalCentavos = 0; //@ in valorEmCentavos;
    private /*@ spec_public @*/ boolean foiPaga = false;
    //@ public represents valorEmCentavos = totalCentavos;

    //@ public invariant id > 0 && nomeDoCliente.length() > 0;
    //@ public invariant totalCentavos >= 0;
    //@ public invariant (\forall int i; 0 <= i < pedidos.length; pedidos[i] != null && pedidos[i].encerrado);
    //@ public initially pedidos.length == 0 && totalCentavos == 0 && !foiPaga;
    //@ public constraint \old(foiPaga) ==> foiPaga;
    //@ public constraint \old(foiPaga) ==> totalCentavos == \old(totalCentavos);

    //@ public normal_behavior
    //@ requires id > 0 && nomeDoCliente.length() > 0;
    //@ assigns \nothing;
    //@ ensures this.id == id && this.nomeDoCliente == nomeDoCliente;
    //@ ensures pedidos.length == 0 && totalCentavos == 0 && !foiPaga;
    public Comanda(int id, String nomeDoCliente) {
        if (id <= 0 || nomeDoCliente.isEmpty()) throw new IllegalArgumentException("Comanda inválida");
        this.id = id;
        this.nomeDoCliente = nomeDoCliente;
        pedidos = new Pedido[0];
    }

    //@ public normal_behavior
    //@ ensures \result == id;
    public /*@ spec_pure helper @*/ int getId() { return id; }

    //@ public normal_behavior
    //@ ensures \result == nomeDoCliente;
    public /*@ spec_pure helper @*/ String getNomeDoCliente() { return nomeDoCliente; }

    //@ public normal_behavior
    //@ ensures \result == pedidos.length;
    public /*@ spec_pure helper @*/ int getQuantidadeDePedidos() { return pedidos.length; }

    //@ public normal_behavior
    //@ ensures \result == foiPaga;
    public /*@ spec_pure helper @*/ boolean isFoiPaga() { return foiPaga; }

    //@ also public normal_behavior
    //@ ensures \result == valorEmCentavos;
    public /*@ spec_pure @*/ long getTotalEmCentavos() { return totalCentavos; }

    // Contrato herdado de CalculoValorTotal.
    public /*@ spec_pure @*/ double calcularValorTotal() { return getTotalEmCentavos() / 100.0; }

    //@ public normal_behavior
    //@ ensures \result == totalCentavos / 100.0;
    public /*@ spec_pure @*/ double getValorTotal() { return totalCentavos / 100.0; }

    /** Cópia da coleção. Pedidos já incorporados não podem receber novos itens. */
    //@ public normal_behavior
    //@ assigns \nothing;
    //@ ensures \result.size() == pedidos.length;
    //@ ensures (\forall int i; 0 <= i < pedidos.length; \result.get(i) == pedidos[i]);
    public ArrayList<Pedido> getPedidos() {
        ArrayList<Pedido> copia = new ArrayList<Pedido>();
        //@ maintaining 0 <= i <= pedidos.length;
        //@ maintaining copia.size() == i;
        //@ maintaining (\forall int k; 0 <= k < i; copia.get(k) == pedidos[k]);
        //+ESC@ loop_writes i, copia.objectState;
        //@ decreases pedidos.length - i;
        for (int i = 0; i < pedidos.length; i++) copia.add(pedidos[i]);
        return copia;
    }

    //@ public normal_behavior
    //@ requires !foiPaga && !pedido.encerrado && pedidos.length < Integer.MAX_VALUE;
    //@ requires totalCentavos <= Long.MAX_VALUE - pedido.totalCentavos;
    //@ assigns pedidos, totalCentavos, pedido.encerrado;
    //@ ensures pedido.encerrado;
    //@ ensures pedidos.length == \old(pedidos.length) + 1;
    //@ ensures pedidos[pedidos.length - 1] == pedido;
    //@ ensures (\forall int i; 0 <= i < \old(pedidos.length); pedidos[i] == \old(pedidos[i]));
    //@ ensures totalCentavos == \old(totalCentavos) + pedido.totalCentavos;
    //@ also public exceptional_behavior
    //@ requires foiPaga || pedido.encerrado || pedidos.length == Integer.MAX_VALUE
    //@     || totalCentavos > Long.MAX_VALUE - pedido.totalCentavos;
    //@ assigns \nothing;
    //@ signals_only IllegalStateException, ArithmeticException;
    public void adicionarPedido(Pedido pedido) {
        if (foiPaga || pedido.isEncerrado() || pedidos.length == Integer.MAX_VALUE) {
            throw new IllegalStateException("Comanda paga, pedido já encerrado ou capacidade excedida");
        }
        long valor = pedido.getTotalEmCentavos();
        if (totalCentavos > Long.MAX_VALUE - valor) throw new ArithmeticException("Total excede long");
        /*@ nullable @*/ Pedido[] novos = new Pedido[pedidos.length + 1];
        //@ maintaining 0 <= i <= pedidos.length;
        //@ maintaining (\forall int k; 0 <= k < i; novos[k] == pedidos[k]);
        //+ESC@ loop_writes i, novos[*];
        //@ decreases pedidos.length - i;
        for (int i = 0; i < pedidos.length; i++) novos[i] = pedidos[i];
        novos[pedidos.length] = pedido;
        pedido.encerrar();
        pedidos = novos;
        totalCentavos += valor;
        //@ assert totalCentavos >= 0;
    }

    //@ public normal_behavior
    //@ requires !foiPaga && banco.saldoEmCentavos <= Long.MAX_VALUE - totalCentavos;
    //@ assigns foiPaga, banco.saldoEmCentavos;
    //@ ensures foiPaga;
    //@ ensures banco.saldoEmCentavos == \old(banco.saldoEmCentavos) + totalCentavos;
    //@ also public exceptional_behavior
    //@ requires foiPaga || banco.saldoEmCentavos > Long.MAX_VALUE - totalCentavos;
    //@ assigns \nothing;
    //@ signals_only IllegalStateException, ArithmeticException;
    public void pagar(Banco banco) {
        if (foiPaga) throw new IllegalStateException("Comanda já paga");
        //@ ghost long saldoAnterior = banco.saldoEmCentavos;
        banco.adicionarSaldo(totalCentavos);
        //@ assert banco.saldoEmCentavos == saldoAnterior + totalCentavos;
        foiPaga = true;
    }

    //@ public normal_behavior
    //@ assigns \nothing;
    public String listarPedidos() {
        String output = "Comanda número " + id + ":\nPedidos desta comanda:\n";
        for (/*@ nullable @*/ Pedido pedido : pedidos) output += pedido.listarItens();
        return output + "Valor Total da comanda: R$ " + getValorTotal() + "\n";
    }
}
