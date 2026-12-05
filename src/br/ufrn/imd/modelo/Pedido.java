package br.ufrn.imd.modelo;

import java.util.ArrayList;
import br.ufrn.imd.dao.Cardapio;

/** Um pedido é montado e depois encerrado, sem possibilidade de reabertura. */
public final class Pedido implements CalculoValorTotal {
    //@ public model long valorEmCentavos;
    private final /*@ spec_public @*/ int id;
    private final /*@ spec_public @*/ String nomeDoCliente;
    private final /*@ spec_public @*/ Cardapio cardapio;
    private /*@ spec_public nullable @*/ Item /*@ non_null @*/ [] itens;
    private /*@ spec_public @*/ long totalCentavos = 0; //@ in valorEmCentavos;
    private /*@ spec_public @*/ boolean encerrado = false;
    //@ public represents valorEmCentavos = totalCentavos;

    //@ public invariant id > 0 && nomeDoCliente.length() > 0;
    //@ public invariant totalCentavos >= 0;
    //@ public invariant (\forall int i; 0 <= i < itens.length; itens[i] != null);
    //@ public initially itens.length == 0 && totalCentavos == 0 && !encerrado;
    //@ public constraint \old(encerrado) ==> encerrado;
    //@ public constraint \old(encerrado) ==> totalCentavos == \old(totalCentavos);

    //@ public normal_behavior
    //@ requires id > 0 && nomeDoCliente.length() > 0;
    //@ assigns \nothing;
    //@ ensures this.id == id && this.nomeDoCliente == nomeDoCliente && this.cardapio == cardapio;
    //@ ensures itens.length == 0 && totalCentavos == 0 && !encerrado;
    public Pedido(int id, String nomeDoCliente, Cardapio cardapio) {
        if (id <= 0 || nomeDoCliente.isEmpty()) throw new IllegalArgumentException("Pedido inválido");
        if (cardapio == null) throw new IllegalArgumentException("Cardápio obrigatório");
        this.id = id;
        this.nomeDoCliente = nomeDoCliente;
        this.cardapio = cardapio;
        itens = new Item[0];
    }

    //@ public normal_behavior
    //@ ensures \result == id;
    public /*@ spec_pure helper @*/ int getId() { return id; }

    //@ public normal_behavior
    //@ ensures \result == nomeDoCliente;
    public /*@ spec_pure helper @*/ String getNomeDoCliente() { return nomeDoCliente; }

    //@ public normal_behavior
    //@ ensures \result == encerrado;
    public /*@ spec_pure helper @*/ boolean isEncerrado() { return encerrado; }

    //@ public normal_behavior
    //@ ensures \result == itens.length;
    public /*@ spec_pure helper @*/ int getQuantidadeDeItens() { return itens.length; }

    //@ also public normal_behavior
    //@ ensures \result == valorEmCentavos;
    public /*@ spec_pure @*/ long getTotalEmCentavos() { return totalCentavos; }

    // Contrato herdado de CalculoValorTotal.
    public /*@ spec_pure @*/ double calcularValorTotal() { return getTotalEmCentavos() / 100.0; }

    //@ public normal_behavior
    //@ ensures \result == totalCentavos / 100.0;
    public /*@ spec_pure @*/ double getValorTotal() { return totalCentavos / 100.0; }

    /** Cópia da coleção. Seus elementos são produtos imutáveis. */
    //@ public normal_behavior
    //@ assigns \nothing;
    //@ ensures \result.size() == itens.length;
    //@ ensures (\forall int i; 0 <= i < itens.length; \result.get(i) == itens[i]);
    public ArrayList<Item> getItens() {
        ArrayList<Item> copia = new ArrayList<Item>();
        //@ maintaining 0 <= i <= itens.length;
        //@ maintaining copia.size() == i;
        //@ maintaining (\forall int k; 0 <= k < i; copia.get(k) == itens[k]);
        //+ESC@ loop_writes i, copia.objectState;
        //@ decreases itens.length - i;
        for (int i = 0; i < itens.length; i++) copia.add(itens[i]);
        return copia;
    }

    //@ public normal_behavior
    //@ assigns encerrado;
    //@ ensures encerrado;
    public void encerrar() { encerrado = true; }

    //@ public normal_behavior
    //@ requires !encerrado && itens.length < Integer.MAX_VALUE;
    //@ requires cardapio.existeItem(id);
    //@ requires totalCentavos <= Long.MAX_VALUE - cardapio.getItemEspecifico(id).precoEmCentavos;
    //@ assigns itens, totalCentavos;
    //@ ensures itens.length == \old(itens.length) + 1;
    //@ ensures itens[itens.length - 1] == cardapio.getItemEspecifico(id);
    //@ ensures (\forall int i; 0 <= i < \old(itens.length); itens[i] == \old(itens[i]));
    //@ ensures totalCentavos == \old(totalCentavos) + cardapio.getItemEspecifico(id).precoEmCentavos;
    //@ also public exceptional_behavior
    //@ requires encerrado || itens.length == Integer.MAX_VALUE || !cardapio.existeItem(id)
    //@     || totalCentavos > Long.MAX_VALUE - cardapio.getItemEspecifico(id).precoEmCentavos;
    //@ assigns \nothing;
    //@ signals_only IllegalStateException, IllegalArgumentException, ArithmeticException;
    public void adicionarItem(int id) {
        if (encerrado || itens.length == Integer.MAX_VALUE) throw new IllegalStateException("Pedido encerrado ou sem capacidade");
        Item item = cardapio.getItemEspecifico(id);
        long preco = item.getPrecoEmCentavos();
        if (totalCentavos > Long.MAX_VALUE - preco) throw new ArithmeticException("Total excede long");
        /*@ nullable @*/ Item[] novos = new Item[itens.length + 1];
        //@ maintaining 0 <= i <= itens.length;
        //@ maintaining (\forall int k; 0 <= k < i; novos[k] == itens[k]);
        //+ESC@ loop_writes i, novos[*];
        //@ decreases itens.length - i;
        for (int i = 0; i < itens.length; i++) novos[i] = itens[i];
        novos[itens.length] = item;
        itens = novos;
        totalCentavos += preco;
        //@ assert totalCentavos >= 0;
    }

    //@ public normal_behavior
    //@ assigns \nothing;
    public String listarItens() {
        String output = "--Pedido número " + id + "--\nCliente: " + nomeDoCliente + "\n  Itens:\n";
        for (/*@ nullable @*/ Item item : itens) output += "   ->" + item.getNome() + "\n";
        return output + "\n";
    }
}
