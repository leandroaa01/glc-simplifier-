package br.ufrn.dimap.glc_simplifier.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

// import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.ufrn.dimap.glc_simplifier.models.Production;
import br.ufrn.dimap.glc_simplifier.models.Symbol;
import br.ufrn.dimap.glc_simplifier.models.Terminal;
import br.ufrn.dimap.glc_simplifier.models.Variable;

@Service
public class ProductionService {

    // @Autowired
    // SymbolService symbolService;

    /**
     * Normalizes the right-hand side (RHS) of each production in the given set.
     *
     * <p>
     * This transformation is part of the conversion of a context-free grammar
     * into Chomsky Normal Form (CNF). In CNF, any production whose RHS has
     * length greater than 1 may contain <b>only variables</b>. Terminals are
     * allowed only in rules of the form {@code A → a}.
     * </p>
     * 
     * <p>
     * This method scans each production in the set {@code P} and applies the
     * following normalization:
     * </p>
     * 
     * <ul>
     * <li>If the RHS has length 1, the production is left unchanged.</li>
     * 
     * <li>If the RHS has length greater than 1, then every terminal symbol
     * appearing in the RHS is replaced by a newly introduced variable.
     * A corresponding production {@code A → a} is created for each such
     * replacement, unless an equivalent mapping already exists.</li>
     * 
     * <li>All newly created variables are guaranteed to be unique and not
     * conflict with the existing variable set {@code V}, nor with variables
     * created earlier in this normalization process.</li>
     * </ul>
     * 
     * Terminals that appear multiple times across productions are mapped
     * to the <b>same</b> auxiliary variable, ensuring determinism:
     * a terminal {@code a} always maps to the same variable {@code A_1}.
     *
     * @param P the set of original productions to be normalized
     * @param V the set of variables already present in the grammar, used to ensure
     *          no conflicts when generating new auxiliary variables
     * @return a new set of productions where all RHS terminals appearing in
     *         multi-symbol productions have been replaced by auxiliary variables
     */
    public Set<Production> normalizeRhs(Set<Production> P, Set<Variable> V) {
        SymbolService symbolService = new SymbolService();
        Set<Production> newProductions = new LinkedHashSet<>();
        Map<Terminal, Variable> terminalToVariable = new HashMap<>();

        for (Production production : P) {

            List<Symbol> rhs = production.getRhs();

            if (rhs.size() == 1) {

                newProductions.add(production);

            } else if (rhs.size() > 1) {

                List<Symbol> newRhs = new ArrayList<>();

                for (Symbol s : rhs) {

                    if (!s.isTerminal()) {

                        newRhs.add(s);

                    } else if (s.isTerminal()) {

                        Terminal t = (Terminal) s;

                        Variable v = terminalToVariable.get(t);

                        if (v == null) {

                            v = new Variable("Z_" + t.getLabel());

                            while (V.contains(v) || terminalToVariable.containsValue(v)
                                    || containsVariable(newProductions, v)) {

                                v = new Variable(symbolService.find_next_variable(v));

                            }

                            terminalToVariable.put(t, v);

                            newProductions.add(new Production(v, List.of(t)));

                        }

                        newRhs.add(v);

                    }

                }

                newProductions.add(new Production(production.getLhs(), newRhs));

            }

        }

        return newProductions;
    }

    /**
     * Extracts all variables that appear as the left-hand side (LHS) of productions
     * in the given set {@code P}.
     *
     * @param P the set of productions from which LHS variables will be extracted
     * @return a set containing all variables that appear as the LHS of any
     *         production in {@code P}
     */
    protected Set<Variable> extractVariables(Set<Production> P) {
        return P.stream().map(Production::getLhs).collect(Collectors.toCollection(LinkedHashSet::new));
    }

    /**
     * Checks whether the set of productions {@code P} contains any
     * <em>lambda-production</em>, i.e., a production whose right-hand side (RHS)
     * corresponds to the empty string.
     *
     * @param P the set of productions to inspect
     * @return {@code true} if any production in {@code P} produces {@code "&"},
     *         {@code false} otherwise
     */
    protected boolean containsLambdaProductions(Set<Production> P) {
        return P.stream().anyMatch((Production production) -> {
            return production.getRhs().contains(new Terminal("&"));
        });
    }

    /**
     * Determines whether the set of productions {@code P} contains any
     * <em>unit production</em>.
     *
     * <p>
     * A unit production is a production of the form:
     * </p>
     *
     * <pre>
     *     A → B
     * </pre>
     *
     * <p>
     * where both {@code A} and {@code B} are variables, and the RHS has exactly
     * one symbol that is <b>not a terminal</b>.
     *
     * @param P the set of productions to be analyzed
     * @return {@code true} if at least one unit production exists in {@code P},
     *         {@code false} otherwise
     */
    protected boolean containsProductionsUnit(Set<Production> P) {
        return P.stream().anyMatch((Production production) -> {
            return production.getRhs().size() == 1 && !production.getRhs().get(0).isTerminal();
        });
    }

    /**
     * Checks if the set of productions {@code P} contains any production
     * whose left-hand side (LHS) is the variable {@code A}.
     *
     * @param P the set of productions to be examined
     * @param A the variable to be checked for associated productions
     * @return {@code true} if there is any production with LHS equal to {@code A},
     *         {@code false} otherwise
     */
    private boolean containsVariable(Set<Production> P, Variable A) {
        return P.stream().anyMatch(production -> production.getLhs().equals(A));
    }

}
