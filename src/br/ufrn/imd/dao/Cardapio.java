package br.ufrn.imd.dao;

import br.ufrn.imd.modelo.Item;
import br.ufrn.imd.modelo.Prato;
import br.ufrn.imd.modelo.Bebida;

/** Cardápio fixo com quatro pratos e quatro bebidas. Não expõe seu array. */
public final class Cardapio {
    private final /*@ spec_public @*/ Item[] menu;
    //@ public invariant menu.length == 8;
    //@ public invariant (\forall int i; 0 <= i < menu.length; menu[i] != null && menu[i].id == i + 1);
    //@ public invariant (\forall int i; 0 <= i < menu.length; menu[i].precoEmCentavos >= 0);

    //@ public normal_behavior
    //@ assigns \nothing;
    //@ ensures menu.length == 8;
    public Cardapio() {
        menu = new Item[] {
            new Prato(1, "Frango Grelhado", 2250, 1, "Acompanha arroz branco e purê de batata.", false),
            new Prato(2, "Filé Mignon", 2700, 1, "Acompanha feijão preto e arroz branco.", false),
            new Prato(3, "Salmão com Alcaparras", 5350, 2, "Acompanha arroz branco e batata doce.", false),
            new Prato(4, "Hamburger da Casa", 1800, 1, "Acompanha batata frita e molho barbecue", true),
            new Bebida(5, "Água Mineral Garrafa", 350, 500, false, false),
            new Bebida(6, "Suco de Laranja Copo", 550, 300, false, false),
            new Bebida(7, "Coca-Cola Lata", 450, 350, false, false),
            new Bebida(8, "Guaraná Diet Lata", 500, 350, true, false)
        };
    }

    //@ public normal_behavior
    //@ ensures \result <==> (\exists int i; 0 <= i < menu.length; menu[i].id == id);
    public /*@ spec_pure @*/ boolean existeItem(int id) {
        //@ maintaining 0 <= i <= menu.length;
        //@ maintaining (\forall int k; 0 <= k < i; menu[k].id != id);
        //+ESC@ loop_writes i;
        //@ decreases menu.length - i;
        for (int i = 0; i < menu.length; i++) {
            if (menu[i].getId() == id) return true;
        }
        return false;
    }

    //@ public normal_behavior
    //@ requires existeItem(id);
    //@ ensures \result.id == id && \result.precoEmCentavos >= 0;
    //@ ensures (\exists int i; 0 <= i < menu.length; \result == menu[i]);
    //@ also public exceptional_behavior
    //@ requires !existeItem(id);
    //@ signals_only IllegalArgumentException;
    public /*@ spec_pure @*/ Item getItemEspecifico(int id) {
        //@ maintaining 0 <= i <= menu.length;
        //@ maintaining (\forall int k; 0 <= k < i; menu[k].id != id);
        //+ESC@ loop_writes i;
        //@ decreases menu.length - i;
        for (int i = 0; i < menu.length; i++) {
            if (menu[i].getId() == id) return menu[i];
        }
        throw new IllegalArgumentException("Item inexistente no cardápio");
    }

    //@ public normal_behavior
    //@ assigns \nothing;
    public String listarBebidas() {
        String output = "";
        for (Item item : menu) {
            if (item instanceof Bebida bebida) {
                output += "\n" + item.getNome() + " (" + bebida.getQuantidadeDeMl() + "ml)\n";
                output += "Preço: R$ " + item.getPreco() + "\n" + bebida.booleanToString() + "\n";
            }
        }
        return output;
    }

    //@ public normal_behavior
    //@ assigns \nothing;
    public String listarPratos() {
        String output = "";
        for (Item item : menu) {
            if (item instanceof Prato prato) {
                output += "\n" + item.getNome() + " - " + prato.getDescricao() + "\n";
                output += "Preço: R$ " + item.getPreco() + " - Serve " + prato.getQuantidadeDePessoasServida() + " pessoa(s)\n";
                output += prato.booleanToString() + "\n";
            }
        }
        return output;
    }
}
