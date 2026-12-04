package br.ufrn.imd.dao;

public class Banco {

	private final ComandaDAO bancoComandas;
	private final FuncionarioDAO bancoFuncionarios;
	private final Cardapio cardapio;
	private final FilaDaCozinha filaDaCozinha;
	//@ spec_public
	private double saldoDoCaixa = 0;
	private final String senhaDoSistema = "dupla";

	//@ spec_public
	private static /*@ nullable @*/ Banco banco;

	//@ public invariant saldoDoCaixa >= 0;

	private Banco() {
		bancoComandas = new ComandaDAO();
		bancoFuncionarios = new FuncionarioDAO();
		cardapio = new Cardapio();
		filaDaCozinha = new FilaDaCozinha();
	}

	//@ assigns banco;
	//@ ensures \result == banco;
	public static Banco getInstance() {
		if(banco == null) {
			banco = new Banco();
		}
		return banco;
	}

	public ComandaDAO getBancoComandas() {
		return bancoComandas;
	}

	public FuncionarioDAO getBancoFuncionarios() {
		return bancoFuncionarios;
	}

	public Cardapio getCardapio() {
		return cardapio;
	}

	public FilaDaCozinha getFilaDaCozinha() {
		return filaDaCozinha;
	}

	//@ ensures \result == saldoDoCaixa;
	public /*@ pure @*/ double getSaldoDoCaixa() {
		return saldoDoCaixa;
	}

	/**
	 * Único meio de alterar o saldo (o antigo setSaldoDoCaixa foi removido).
	 */
	//@ public normal_behavior
	//@   requires pagamento >= 0;
	//@   assigns saldoDoCaixa;
	//@   ensures saldoDoCaixa == \old(saldoDoCaixa) + pagamento;
	public void adicionarSaldo(double pagamento) {
		saldoDoCaixa = saldoDoCaixa + pagamento;
	}

	public String getSenhaDoSistema() {
		return senhaDoSistema;
	}
}
