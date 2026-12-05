package br.ufrn.imd.dao;

/** Repositório em memória e caixa do restaurante. */
public final class Banco {
    private final ComandaDAO bancoComandas;
    private final FuncionarioDAO bancoFuncionarios;
    private final Cardapio cardapio;
    private final FilaDaCozinha filaDaCozinha;
    private /*@ spec_public @*/ long saldoEmCentavos = 0;
    private final String senhaDoSistema = "dupla";
    private static /*@ spec_public nullable @*/ Banco banco;
    //@ public invariant saldoEmCentavos >= 0;

    //@ private normal_behavior
    //@ assigns \nothing;
    //@ ensures saldoEmCentavos == 0;
    private Banco() {
        bancoComandas = new ComandaDAO();
        bancoFuncionarios = new FuncionarioDAO();
        cardapio = new Cardapio();
        filaDaCozinha = new FilaDaCozinha();
    }

    //@ public normal_behavior
    //@ assigns banco;
    //@ ensures \result == banco;
    public static Banco getInstance() {
        if (banco == null) banco = new Banco();
        return banco;
    }

    //@ public normal_behavior
    //@ assigns \nothing;
    public ComandaDAO getBancoComandas() { return bancoComandas; }
    //@ public normal_behavior
    //@ assigns \nothing;
    public FuncionarioDAO getBancoFuncionarios() { return bancoFuncionarios; }
    //@ public normal_behavior
    //@ assigns \nothing;
    public Cardapio getCardapio() { return cardapio; }
    //@ public normal_behavior
    //@ assigns \nothing;
    public FilaDaCozinha getFilaDaCozinha() { return filaDaCozinha; }

    //@ public normal_behavior
    //@ ensures \result == saldoEmCentavos;
    public /*@ spec_pure helper @*/ long getSaldoEmCentavos() { return saldoEmCentavos; }

    //@ public normal_behavior
    //@ ensures \result == saldoEmCentavos / 100.0;
    public /*@ spec_pure helper @*/ double getSaldoDoCaixa() { return saldoEmCentavos / 100.0; }

    //@ public normal_behavior
    //@ requires pagamento >= 0 && saldoEmCentavos <= Long.MAX_VALUE - pagamento;
    //@ assigns saldoEmCentavos;
    //@ ensures saldoEmCentavos == \old(saldoEmCentavos) + pagamento;
    //@ also public exceptional_behavior
    //@ requires pagamento < 0 || saldoEmCentavos > Long.MAX_VALUE - pagamento;
    //@ assigns \nothing;
    //@ signals_only IllegalArgumentException, ArithmeticException;
    //@ signals (IllegalArgumentException e) pagamento < 0;
    //@ signals (ArithmeticException e) pagamento >= 0 && saldoEmCentavos > Long.MAX_VALUE - pagamento;
    public void adicionarSaldo(long pagamento) {
        if (pagamento < 0) throw new IllegalArgumentException("Pagamento negativo");
        if (saldoEmCentavos > Long.MAX_VALUE - pagamento) throw new ArithmeticException("Saldo excede long");
        saldoEmCentavos += pagamento;
    }

    //@ public normal_behavior
    //@ assigns \nothing;
    public String getSenhaDoSistema() { return senhaDoSistema; }
}
