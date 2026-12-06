package br.ufrn.imd.dao;

import java.util.ArrayList;

import br.ufrn.imd.modelo.Item;
import br.ufrn.imd.modelo.Bebida;
import br.ufrn.imd.modelo.Prato;

public class Cardapio {

	//@ spec_public
	private final ArrayList<Item> menu;

	//@ public invariant (\forall int i, j; 0 <= i < j < menu.size(); menu.get(i).getId() != menu.get(j).getId());

	public Cardapio() {
		menu = new ArrayList<Item>();
		preencherCardapio();
	}

	/**
	 * Indica se existe um item com o id informado no cardápio.
	 */
	//@ ensures \result <==> (\exists int i; 0 <= i < menu.size(); menu.get(i).getId() == id);
	public /*@ pure @*/ boolean existeItem(int id) {
		//@ maintaining 0 <= i <= menu.size();
		//@ maintaining (\forall int k; 0 <= k < i; menu.get(k).getId() != id);
		//@ loop_writes i;
		//@ decreases menu.size() - i;
		for(int i = 0; i < menu.size(); i++) {
			if(menu.get(i).getId() == id) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Devolve o item com o id informado.
	 * Lança IllegalArgumentException se o id não existe no cardápio.
	 */
	//@ public normal_behavior
	//@   requires existeItem(id);
	//@   assigns \nothing;
	//@   ensures \result.getId() == id;
	//@ also
	//@ public exceptional_behavior
	//@   requires !existeItem(id);
	//@   assigns \nothing;
	//@   signals_only IllegalArgumentException;
	public Item getItemEspecifico(int id) {
		//@ maintaining 0 <= i <= menu.size();
		//@ maintaining (\forall int k; 0 <= k < i; menu.get(k).getId() != id);
		//@ loop_writes i;
		//@ decreases menu.size() - i;
		for(int i = 0; i < menu.size(); i++) {
			if(menu.get(i).getId() == id) {
				return menu.get(i);
			}
		}
		throw new IllegalArgumentException("Item inexistente no cardápio");
	}

	// Método de apresentação: apenas formata texto; fora do escopo da verificação estática.
	//@ skipesc
	public String listarBebidas() {
		String output = "";
		for (Item item : menu) {
			if(item instanceof Bebida) {
				output += "\n";
				output += item.getNome() + " (" + ((Bebida)item).getQuantidadeDeMl() + "ml)" + "\n";
				output += "Preço: R$ " + item.getPreco() + "\n";
				output += ((Bebida)item).booleanToString();
				output += "\n";
			}
		}
		return output;
	}

	// Método de apresentação: apenas formata texto; fora do escopo da verificação estática.
	//@ skipesc
	public String listarPratos() {
		String output = "";
		for (Item item : menu) {
			if(item instanceof Prato) {
				output += "\n";
				output += item.getNome() + " - " + ((Prato)item).getDescricao() + "\n";
				output += "Preço: R$ " + item.getPreco() + " - Serve " + ((Prato)item).getQuantidadeDePessoasServida() + " pessoa(s)" + "\n";
				output += ((Prato)item).booleanToString();
				output += "\n";
			}
		}
		return output;
	}

	private void preencherCardapio() {
		menu.add(new Prato(1, "Frango Grelhado", 22.50, 1,
				"Acompanha arroz branco e purê de batata.", false));

		menu.add(new Prato(2, "Filé Mignon", 27, 1,
				"Acompanha feijão preto e arroz branco.", false));

		menu.add(new Prato(3, "Salmão com Alcaparras", 53.50, 2,
				"Acompanha arroz branco e batata doce.", false));

		menu.add(new Prato(4, "Hamburger da Casa", 18, 1,
				"Acompanha batata frita e molho barbecue", true));

		// Bebida(id, nome, preco, quantidadeDeMl, diet, light)
		menu.add(new Bebida(5, "Água Mineral Garrafa", 3.50, 500, false, false));

		menu.add(new Bebida(6, "Suco de Laranja Copo", 5.50, 300, false, false));

		menu.add(new Bebida(7, "Coca-Cola Lata", 4.50, 350, false, false));

		menu.add(new Bebida(8, "Guaraná Diet Lata", 5, 350, true, false));
	}
}
