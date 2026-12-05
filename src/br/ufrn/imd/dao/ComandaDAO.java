package br.ufrn.imd.dao;

import br.ufrn.imd.modelo.Comanda;

/** Cadastro em memória com ids únicos e contador sincronizado com registros manuais. */
public final class ComandaDAO {
    private /*@ spec_public nullable @*/ Comanda /*@ non_null @*/ [] comandas;
    private /*@ spec_public @*/ int contadorParaId = 0;
    //@ public invariant contadorParaId >= 0;
    //@ public invariant (\forall int i; 0 <= i < comandas.length; comandas[i] != null && 0 < comandas[i].id <= contadorParaId);
    //@ public invariant (\forall int i; 0 <= i < comandas.length; (\forall int j; i < j < comandas.length; comandas[i].id != comandas[j].id));

    //@ public normal_behavior
    //@ assigns \nothing;
    //@ ensures comandas.length == 0 && contadorParaId == 0;
    public ComandaDAO() { comandas = new Comanda[0]; }

    //@ public normal_behavior
    //@ requires !buscarComanda(comanda.id) && comandas.length < Integer.MAX_VALUE;
    //@ assigns comandas, contadorParaId;
    //@ ensures comandas.length == \old(comandas.length) + 1;
    //@ ensures comandas[comandas.length - 1] == comanda;
    //@ ensures (\forall int i; 0 <= i < \old(comandas.length); comandas[i] == \old(comandas[i]));
    //@ ensures contadorParaId == (\old(contadorParaId) < comanda.id ? comanda.id : \old(contadorParaId));
    //@ ensures buscarComanda(comanda.id);
    //@ also public exceptional_behavior
    //@ requires buscarComanda(comanda.id) || comandas.length == Integer.MAX_VALUE;
    //@ assigns \nothing;
    //@ signals_only IllegalArgumentException, IllegalStateException;
    public void cadastrarComanda(Comanda comanda) {
        if (buscarComanda(comanda.getId())) throw new IllegalArgumentException("Id duplicado");
        if (comandas.length == Integer.MAX_VALUE) throw new IllegalStateException("Capacidade excedida");
        /*@ nullable @*/ Comanda[] novos = new Comanda[comandas.length + 1];
        //@ maintaining 0 <= i <= comandas.length;
        //@ maintaining (\forall int k; 0 <= k < i; novos[k] == comandas[k]);
        //+ESC@ loop_writes i, novos[*];
        //@ decreases comandas.length - i;
        for (int i = 0; i < comandas.length; i++) novos[i] = comandas[i];
        novos[comandas.length] = comanda;
        comandas = novos;
        if (contadorParaId < comanda.getId()) contadorParaId = comanda.getId();
    }

    //@ public normal_behavior
    //@ requires contadorParaId < Integer.MAX_VALUE;
    //@ assigns contadorParaId;
    //@ ensures contadorParaId == \old(contadorParaId) + 1 && \result == contadorParaId;
    //@ ensures !buscarComanda(\result);
    //@ also public exceptional_behavior
    //@ requires contadorParaId == Integer.MAX_VALUE;
    //@ assigns \nothing;
    //@ signals_only IllegalStateException;
    public int gerarProximoId() {
        if (contadorParaId == Integer.MAX_VALUE) throw new IllegalStateException("Ids esgotados");
        return ++contadorParaId;
    }

    //@ public normal_behavior
    //@ ensures \result <==> (\exists int i; 0 <= i < comandas.length; comandas[i].id == id);
    public /*@ spec_pure @*/ boolean buscarComanda(int id) {
        //@ maintaining 0 <= i <= comandas.length;
        //@ maintaining (\forall int k; 0 <= k < i; comandas[k].id != id);
        //+ESC@ loop_writes i;
        //@ decreases comandas.length - i;
        for (int i = 0; i < comandas.length; i++) {
            if (comandas[i].getId() == id) return true;
        }
        return false;
    }

    //@ public normal_behavior
    //@ requires buscarComanda(id);
    //@ ensures \result.id == id;
    //@ also public exceptional_behavior
    //@ requires !buscarComanda(id);
    //@ signals_only IllegalArgumentException;
    public /*@ spec_pure @*/ Comanda getComandaEspecifica(int id) {
        //@ maintaining 0 <= i <= comandas.length;
        //@ maintaining (\forall int k; 0 <= k < i; comandas[k].id != id);
        //+ESC@ loop_writes i;
        //@ decreases comandas.length - i;
        for (int i = 0; i < comandas.length; i++) {
            if (comandas[i].getId() == id) return comandas[i];
        }
        throw new IllegalArgumentException("Comanda inexistente");
    }

}
