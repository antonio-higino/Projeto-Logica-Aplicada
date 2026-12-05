package br.ufrn.imd.dao;

import br.ufrn.imd.modelo.Funcionario;

/** Cadastro em memória com ids únicos e contador sincronizado com registros manuais. */
public final class FuncionarioDAO {
    private /*@ spec_public nullable @*/ Funcionario /*@ non_null @*/ [] funcionarios;
    private /*@ spec_public @*/ int contadorParaId = 0;
    //@ public invariant contadorParaId >= 0;
    //@ public invariant (\forall int i; 0 <= i < funcionarios.length; funcionarios[i] != null && 0 < funcionarios[i].id <= contadorParaId);
    //@ public invariant (\forall int i; 0 <= i < funcionarios.length; (\forall int j; i < j < funcionarios.length; funcionarios[i].id != funcionarios[j].id));

    //@ public normal_behavior
    //@ assigns \nothing;
    //@ ensures funcionarios.length == 0 && contadorParaId == 0;
    public FuncionarioDAO() { funcionarios = new Funcionario[0]; }

    //@ public normal_behavior
    //@ requires !buscarId(funcionario.id) && funcionarios.length < Integer.MAX_VALUE;
    //@ assigns funcionarios, contadorParaId;
    //@ ensures funcionarios.length == \old(funcionarios.length) + 1;
    //@ ensures funcionarios[funcionarios.length - 1] == funcionario;
    //@ ensures (\forall int i; 0 <= i < \old(funcionarios.length); funcionarios[i] == \old(funcionarios[i]));
    //@ ensures contadorParaId == (\old(contadorParaId) < funcionario.id ? funcionario.id : \old(contadorParaId));
    //@ ensures buscarId(funcionario.id);
    //@ also public exceptional_behavior
    //@ requires buscarId(funcionario.id) || funcionarios.length == Integer.MAX_VALUE;
    //@ assigns \nothing;
    //@ signals_only IllegalArgumentException, IllegalStateException;
    public void cadastrarFuncionario(Funcionario funcionario) {
        if (buscarId(funcionario.getId())) throw new IllegalArgumentException("Id duplicado");
        if (funcionarios.length == Integer.MAX_VALUE) throw new IllegalStateException("Capacidade excedida");
        /*@ nullable @*/ Funcionario[] novos = new Funcionario[funcionarios.length + 1];
        //@ maintaining 0 <= i <= funcionarios.length;
        //@ maintaining (\forall int k; 0 <= k < i; novos[k] == funcionarios[k]);
        //+ESC@ loop_writes i, novos[*];
        //@ decreases funcionarios.length - i;
        for (int i = 0; i < funcionarios.length; i++) novos[i] = funcionarios[i];
        novos[funcionarios.length] = funcionario;
        funcionarios = novos;
        if (contadorParaId < funcionario.getId()) contadorParaId = funcionario.getId();
    }

    //@ public normal_behavior
    //@ requires contadorParaId < Integer.MAX_VALUE;
    //@ assigns contadorParaId;
    //@ ensures contadorParaId == \old(contadorParaId) + 1 && \result == contadorParaId;
    //@ ensures !buscarId(\result);
    //@ also public exceptional_behavior
    //@ requires contadorParaId == Integer.MAX_VALUE;
    //@ assigns \nothing;
    //@ signals_only IllegalStateException;
    public int gerarProximoId() {
        if (contadorParaId == Integer.MAX_VALUE) throw new IllegalStateException("Ids esgotados");
        return ++contadorParaId;
    }

    //@ public normal_behavior
    //@ ensures \result <==> (\exists int i; 0 <= i < funcionarios.length; funcionarios[i].id == id);
    public /*@ spec_pure @*/ boolean buscarId(int id) {
        //@ maintaining 0 <= i <= funcionarios.length;
        //@ maintaining (\forall int k; 0 <= k < i; funcionarios[k].id != id);
        //+ESC@ loop_writes i;
        //@ decreases funcionarios.length - i;
        for (int i = 0; i < funcionarios.length; i++) {
            if (funcionarios[i].getId() == id) return true;
        }
        return false;
    }

    //@ public normal_behavior
    //@ ensures \result <==> (\exists int i; 0 <= i < funcionarios.length; funcionarios[i].getNome().equals(nome));
    public /*@ spec_pure @*/ boolean buscarFuncionario(String nome) {
        //@ maintaining 0 <= i <= funcionarios.length;
        //@ maintaining (\forall int k; 0 <= k < i; !funcionarios[k].getNome().equals(nome));
        //+ESC@ loop_writes i;
        //@ decreases funcionarios.length - i;
        for (int i = 0; i < funcionarios.length; i++) {
            if (funcionarios[i].getNome().equals(nome)) return true;
        }
        return false;
    }

}
