package br.ufrn.imd.dao;

import java.util.ArrayList;

import br.ufrn.imd.modelo.Funcionario;

public class FuncionarioDAO {

	//@ spec_public
	private final ArrayList<Funcionario> funcionarios;
	//@ spec_public
	private int contadorParaId = 0;

	//@ public invariant contadorParaId >= 0;

	public FuncionarioDAO() {
		funcionarios = new ArrayList<Funcionario>();
	}

	//@ public normal_behavior
	//@   assigns funcionarios.objectState;
	//@   ensures funcionarios.size() == \old(funcionarios.size()) + 1;
	//@   ensures buscarFuncionario(funcionario.getNome());
	public void cadastrarFuncionario(Funcionario funcionario) {
		funcionarios.add(funcionario);
	}

	/**
	 * Gera o próximo id de funcionário (antes: getContadorParaId, que parecia um getter mas alterava o estado).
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

	//@ ensures \result <==> (\exists int i; 0 <= i < funcionarios.size(); funcionarios.get(i).getNome().equals(nome));
	public /*@ pure @*/ boolean buscarFuncionario(String nome) {
		//@ maintaining 0 <= i <= funcionarios.size();
		//@ maintaining (\forall int k; 0 <= k < i; !funcionarios.get(k).getNome().equals(nome));
		//@ loop_writes i;
		//@ decreases funcionarios.size() - i;
		for(int i = 0; i < funcionarios.size(); i++) {
			if(funcionarios.get(i).getNome().equals(nome)) {
				return true;
			}
		}
		return false;
	}
}
