package br.ufrn.dimap.glc_simplifier;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import br.ufrn.dimap.glc_simplifier.models.ContextFreeGrammar;
import br.ufrn.dimap.glc_simplifier.models.Production;
import br.ufrn.dimap.glc_simplifier.models.Terminal;
import br.ufrn.dimap.glc_simplifier.models.Variable;
import br.ufrn.dimap.glc_simplifier.services.ContextFreeGrammarService;
import br.ufrn.dimap.glc_simplifier.services.SymbolService;

@SpringBootTest
public class GlcLhsRecurrenceRemovalTest {

    @Test
    @Tag("Teste_01_remocao_recursao_esq_SIMPLES")
    void testsSimpleRecurrenceRemoval() {
        Variable S = new Variable("S");
        Variable A = new Variable("A");
        Terminal a = new Terminal("a");
        Terminal b = new Terminal("b");
        Variable A_1 = new Variable("A_1");

        // Set.of() e LinkedHashSet para garantir ordem de inserção.
        Set<Variable> variables = new LinkedHashSet<>();
        variables.add(S);
        variables.add(A);

        Set<Terminal> terminals = new LinkedHashSet<>();
        terminals.add(a);
        terminals.add(b);

        Set<Production> productions = new LinkedHashSet<>();
        productions.add(new Production(S, Arrays.asList(b)));
        productions.add(new Production(S, Arrays.asList(a, A)));
        productions.add(new Production(A, Arrays.asList(A, a)));
        productions.add(new Production(A, Arrays.asList(b)));

        Set<Production> pros = new LinkedHashSet<>();
        pros.add(new Production(S, Arrays.asList(b)));
        pros.add(new Production(S, Arrays.asList(a, A)));
        pros.add(new Production(A, Arrays.asList(b)));
        pros.add(new Production(A, Arrays.asList(b, A_1)));
        pros.add(new Production(A_1, Arrays.asList(a)));
        pros.add(new Production(A_1, Arrays.asList(a, A_1)));

        ContextFreeGrammar cfg = new ContextFreeGrammar(variables, terminals, productions, S);

        ContextFreeGrammarService service = new ContextFreeGrammarService();
        SymbolService symbolService = new SymbolService();

        ContextFreeGrammar reality = service.removeLeftSideRecurrence(cfg);
        variables.add(A_1);

        ContextFreeGrammar expected = new ContextFreeGrammar(variables, terminals, pros, S);

        // System.out.println(cfg.toString());
        // System.out.println(expected.toString());

        assertEquals(A_1.getLabel(), symbolService.find_next_variable(A));
        assertEquals(expected, reality);
    }

    @Test
    @Tag("Teste_01_remocao_recursao_esq_SIMPLES")
    void testMidRecurrenceRemoval() {
        Variable B = new Variable("B");
        Variable A = new Variable("A");
        Terminal a = new Terminal("a");
        Terminal b = new Terminal("b");
        Terminal c = new Terminal("c");
        Terminal and = new Terminal("&");
        Variable A_1 = new Variable("A_1");
        Variable B_1 = new Variable("B_1");

        // Set.of() e LinkedHashSet para garantir ordem de inserção.
        Set<Variable> variables = new LinkedHashSet<>();
        variables.add(B);
        variables.add(A);

        Set<Terminal> terminals = new LinkedHashSet<>();
        terminals.add(a);
        terminals.add(b);
        terminals.add(c);
        terminals.add(and);

        Set<Production> productions = new LinkedHashSet<>();
        productions.add(new Production(A, Arrays.asList(A, a)));
        productions.add(new Production(A, Arrays.asList(a, B, c)));
        productions.add(new Production(A, Arrays.asList(and)));
        productions.add(new Production(B, Arrays.asList(B, b)));
        productions.add(new Production(B, Arrays.asList(b, a)));

        Set<Production> pros = new LinkedHashSet<>();
        // produções de A
        pros.add(new Production(A, Arrays.asList(a, B, c)));
        pros.add(new Production(A, Arrays.asList(and)));
        pros.add(new Production(A, Arrays.asList(a, B, c, A_1)));
        pros.add(new Production(A, Arrays.asList(and, A_1)));

        // produções de B
        pros.add(new Production(B, Arrays.asList(b, a)));
        pros.add(new Production(B, Arrays.asList(b, a, B_1)));

        // produções de A_1
        pros.add(new Production(A_1, Arrays.asList(a)));
        pros.add(new Production(A_1, Arrays.asList(a, A_1)));

        // produções de B_1
        pros.add(new Production(B_1, Arrays.asList(b)));
        pros.add(new Production(B_1, Arrays.asList(b, B_1)));

        ContextFreeGrammar cfg = new ContextFreeGrammar(variables, terminals, productions, A);

        ContextFreeGrammarService service = new ContextFreeGrammarService();

        ContextFreeGrammar reality = service.removeLeftSideRecurrence(cfg);
        variables.add(A_1);
        variables.add(B_1);

        ContextFreeGrammar expected = new ContextFreeGrammar(variables, terminals, pros, A);

        // System.out.println(cfg.toString());
        // System.out.println(expected.toString());

        // assertEquals(A_1, service.find_next_variable(A));
        assertEquals(expected, reality);
    }

    @Test
    @Tag("Teste_01_remocao_recursao_esq_SIMPLES")
    void testHardcoreRecurrenceRemoval() {
        Variable A = new Variable("A");
        Variable B = new Variable("B");
        Variable C = new Variable("C");
        Variable D = new Variable("D");
        Variable A_1 = new Variable("A_1");
        Variable B_1 = new Variable("B_1");
        Variable C_1 = new Variable("C_1");
        Variable D_1 = new Variable("D_1");
        Terminal a = new Terminal("a");
        Terminal b = new Terminal("b");
        Terminal c = new Terminal("c");
        Terminal d = new Terminal("d");

        // Set.of() e LinkedHashSet para garantir ordem de inserção.
        Set<Variable> variables = new LinkedHashSet<>();
        variables.add(A);
        variables.add(B);
        variables.add(C);
        variables.add(D);

        Set<Terminal> terminals = new LinkedHashSet<>();
        terminals.add(a);
        terminals.add(b);
        terminals.add(c);
        terminals.add(d);

        Set<Production> productions = new LinkedHashSet<>();
        // A
        productions.add(new Production(A, Arrays.asList(A, b, c)));
        productions.add(new Production(A, Arrays.asList(B, d)));
        productions.add(new Production(A, Arrays.asList(A, c)));
        productions.add(new Production(A, Arrays.asList(a)));

        // B
        productions.add(new Production(B, Arrays.asList(B, d)));
        productions.add(new Production(B, Arrays.asList(B, C)));
        productions.add(new Production(B, Arrays.asList(a, d)));
        productions.add(new Production(B, Arrays.asList(C, a)));

        // C
        productions.add(new Production(C, Arrays.asList(C, c)));
        productions.add(new Production(C, Arrays.asList(C, d)));
        productions.add(new Production(C, Arrays.asList(D, b)));
        productions.add(new Production(C, Arrays.asList(c)));

        // D
        productions.add(new Production(D, Arrays.asList(D, c)));
        productions.add(new Production(D, Arrays.asList(d)));
        productions.add(new Production(D, Arrays.asList(b)));

        Set<Production> pros = new LinkedHashSet<>();
        // produções de A
        pros.add(new Production(A, Arrays.asList(B, d)));
        pros.add(new Production(A, Arrays.asList(a)));
        pros.add(new Production(A, Arrays.asList(B, d, A_1)));
        pros.add(new Production(A, Arrays.asList(a, A_1)));

        // produções de A_1
        pros.add(new Production(A_1, Arrays.asList(b, c)));
        pros.add(new Production(A_1, Arrays.asList(c)));
        pros.add(new Production(A_1, Arrays.asList(b, c, A_1)));
        pros.add(new Production(A_1, Arrays.asList(c, A_1)));

        // produções de B
        pros.add(new Production(B, Arrays.asList(a, d)));
        pros.add(new Production(B, Arrays.asList(C, a)));
        pros.add(new Production(B, Arrays.asList(a, d, B_1)));
        pros.add(new Production(B, Arrays.asList(C, a, B_1)));

        // produções de B_1
        pros.add(new Production(B_1, Arrays.asList(d)));
        pros.add(new Production(B_1, Arrays.asList(C)));
        pros.add(new Production(B_1, Arrays.asList(d, B_1)));
        pros.add(new Production(B_1, Arrays.asList(C, B_1)));

        // produções de C
        pros.add(new Production(C, Arrays.asList(D, b)));
        pros.add(new Production(C, Arrays.asList(c)));
        pros.add(new Production(C, Arrays.asList(D, b, C_1)));
        pros.add(new Production(C, Arrays.asList(c, C_1)));

        // produções de C_1
        pros.add(new Production(C_1, Arrays.asList(c)));
        pros.add(new Production(C_1, Arrays.asList(d)));
        pros.add(new Production(C_1, Arrays.asList(c, C_1)));
        pros.add(new Production(C_1, Arrays.asList(d, C_1)));

        // produções de D
        pros.add(new Production(D, Arrays.asList(d)));
        pros.add(new Production(D, Arrays.asList(b)));
        pros.add(new Production(D, Arrays.asList(d, D_1)));
        pros.add(new Production(D, Arrays.asList(b, D_1)));

        // produções de D_1
        pros.add(new Production(D_1, Arrays.asList(c)));
        pros.add(new Production(D_1, Arrays.asList(c, D_1)));

        ContextFreeGrammar cfg = new ContextFreeGrammar(variables, terminals, productions, A);

        ContextFreeGrammarService service = new ContextFreeGrammarService();

        ContextFreeGrammar reality = service.removeLeftSideRecurrence(cfg);
        variables.add(A_1);
        variables.add(B_1);
        variables.add(C_1);
        variables.add(D_1);

        ContextFreeGrammar expected = new ContextFreeGrammar(variables, terminals, pros, A);

        // System.out.println(cfg.toString());
        // System.out.println(expected.toString());

        // assertEquals(A_1, service.find_next_variable(A));
        assertEquals(expected, reality);
    }

}
