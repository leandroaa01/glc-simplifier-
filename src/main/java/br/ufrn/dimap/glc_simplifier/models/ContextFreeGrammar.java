package br.ufrn.dimap.glc_simplifier.models;

import java.util.Set;
import java.util.stream.Collectors;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;

@AllArgsConstructor
@EqualsAndHashCode
@Getter
public class ContextFreeGrammar {

    /// V: Conjunto de Variáveis (Não-Terminais),
    @NonNull
    private final Set<Variable> variables;

    /// Σ: Conjunto de Terminais.
    @NonNull
    private final Set<Terminal> terminals;

    /// P: Conjunto de Regras de Produção.
    @NonNull
    private final Set<Production> productions;

    /// S: Símbolo Inicial.
    @NonNull
    private final Variable startVariable;

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("[variaveis]\n");
        sb.append(variables.stream()
                .map(Variable::getLabel)
                .collect(Collectors.joining("\n")))
                .append("\n");

        sb.append("\n[terminais]\n");
        sb.append(terminals.stream()
                .map(Terminal::getLabel)
                .collect(Collectors.joining("\n")))
                .append("\n");

        sb.append("\n[inicial]\n");
        sb.append(startVariable.getLabel()).append("\n");

        sb.append("\n[regras]\n");
        sb.append(productions.stream()
                .map(Production::toString)
                .collect(Collectors.joining("\n")))
                .append("\n");

        return sb.toString();
    }

}
