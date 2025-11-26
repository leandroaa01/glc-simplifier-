package br.ufrn.dimap.glc_simplifier.services;

import java.util.List;

import org.springframework.stereotype.Service;

import br.ufrn.dimap.glc_simplifier.models.Symbol;
import br.ufrn.dimap.glc_simplifier.models.Variable;

@Service
public class SymbolService {

    public String find_next_variable(Variable var) {
        if (var.getLabel().length() > 1) { // nao eh so a letra maiuscula
            String s = new String(var.getLabel().substring(2)); // pego o número depois do nome e do underline
            int integer = Integer.parseInt(s);
            integer++;
            String maisuma = String.valueOf(integer);
            String outra = var.getLabel().charAt(0) + "_" + maisuma;

            // return new Variable(outra);
            return outra;

        }

        return new String(var.getLabel() + "_1");

        // return new Variable(var.getLabel() + "_1");
    }

    /**
     * Verifica se a lista de símbolos contém uma variável específica.
     */
    public boolean contemVariavel(List<Symbol> rhs, Variable alvo) {
        return rhs.stream().anyMatch(s -> s instanceof Variable && s.equals(alvo));
    }

}
