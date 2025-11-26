package br.ufrn.dimap.glc_simplifier;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.security.spec.DSAGenParameterSpec;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import br.ufrn.dimap.glc_simplifier.models.ContextFreeGrammar;
import br.ufrn.dimap.glc_simplifier.models.Production;
import br.ufrn.dimap.glc_simplifier.models.Terminal;
import br.ufrn.dimap.glc_simplifier.models.Variable;
import br.ufrn.dimap.glc_simplifier.services.ContextFreeGrammarService;

@SpringBootTest
public class ContextFreeGrammarTest {

    @Test
    @Tag("Teste_01_da_leitura_da_GLC")
    void testCFGToString() {
        Variable S = new Variable("S");
        Variable A = new Variable("A");
        Terminal a = new Terminal("a");
        Terminal b = new Terminal("b");

        // Set.of() e LinkedHashSet para garantir ordem de inserção.
        Set<Variable> variables = new LinkedHashSet<>();
        variables.add(S);
        variables.add(A);

        Set<Terminal> terminals = new LinkedHashSet<>();
        terminals.add(a);
        terminals.add(b);

        Set<Production> productions = new LinkedHashSet<>();
        productions.add(new Production(S, Arrays.asList(a, S, b)));
        productions.add(new Production(S, Arrays.asList(a, A)));
        productions.add(new Production(A, Arrays.asList(b)));

        ContextFreeGrammar cfg = new ContextFreeGrammar(variables, terminals, productions, S);

        // resultado esperado:
        String expected = "[variaveis]\n" + //
                "S\n" + //
                "A\n" + //
                "\n" + //
                "[terminais]\n" + //
                "a\n" + //
                "b\n" + //
                "\n" + //
                "[inicial]\n" + //
                "S\n" + //
                "\n" + //
                "[regras]\n" + //
                "S -> aSb\n" + //
                "S -> aA\n" + //
                "A -> b\n";

        String reality = cfg.toString();
        assertEquals(expected, reality);
    }

    @Test
    @Tag("Teste_02_da_remocao_lambda")
    void testRemovalOfLambdaProduction() {
        Variable S = new Variable("S");
        Variable A = new Variable("A");
        Variable B = new Variable("B");
        Variable C = new Variable("C");
        Variable D = new Variable("D");

        Terminal a = new Terminal("a");
        Terminal b = new Terminal("b");
        Terminal c = new Terminal("c");
        Terminal d = new Terminal("d");
        Terminal lambda = new Terminal("&");

        Set<Variable> variables = new LinkedHashSet<>();
        variables.add(S);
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
        productions.add(new Production(S, Arrays.asList(A, B, a, C)));
        // productions.add(new Production(S, Arrays.asList(lambda)));
        productions.add(new Production(A, Arrays.asList(B, C)));
        productions.add(new Production(B, Arrays.asList(b)));
        productions.add(new Production(B, Arrays.asList(lambda)));
        productions.add(new Production(C, Arrays.asList(D)));
        productions.add(new Production(C, Arrays.asList(lambda)));
        productions.add(new Production(D, Arrays.asList(d)));

        ContextFreeGrammar cfg = new ContextFreeGrammar(variables, terminals, productions, S);
        ContextFreeGrammarService service = new ContextFreeGrammarService();
        ContextFreeGrammar newCfg = service.removeLambdaProductions(cfg);

        // resultado esperado:
        Set<Production> resultProctions = new LinkedHashSet<>();
        resultProctions.add(new Production(C, Arrays.asList(D)));
        resultProctions.add(new Production(B, Arrays.asList(b)));
        resultProctions.add(new Production(A, Arrays.asList(B)));
        resultProctions.add(new Production(A, Arrays.asList(C)));
        resultProctions.add(new Production(S, Arrays.asList(a)));
        resultProctions.add(new Production(A, Arrays.asList(B, C)));
        resultProctions.add(new Production(S, Arrays.asList(A, B, a)));
        resultProctions.add(new Production(S, Arrays.asList(A, a, C)));
        resultProctions.add(new Production(S, Arrays.asList(B, a, C)));
        resultProctions.add(new Production(S, Arrays.asList(B, a)));
        resultProctions.add(new Production(S, Arrays.asList(A, a)));
        resultProctions.add(new Production(S, Arrays.asList(a, C)));
        resultProctions.add(new Production(D, Arrays.asList(d)));
        resultProctions.add(new Production(S, Arrays.asList(A, B, a, C)));

        ContextFreeGrammar resultCfg = new ContextFreeGrammar(variables, terminals, resultProctions, S);

        assertEquals(resultCfg, newCfg);
    }

    @Test
    @Tag("Teste_03_da_remocao_inuteis")
    void testRemovalOfProductionUseless() {
        // Estou usando exemplo do slide:
        // https://joaofmari.github.io/ensino/sin131_2021_1/slides/Aula12.LLC.SimplificacaoDeGLC(PER-3).2x1.pdf

        Variable S = new Variable("S");
        Variable A = new Variable("A");
        Variable B = new Variable("B");
        Variable C = new Variable("C");

        Terminal a = new Terminal("a");
        Terminal b = new Terminal("b");
        Terminal c = new Terminal("c");
        Set<Variable> variables = new LinkedHashSet<>();
        variables.add(S);
        variables.add(A);
        variables.add(B);
        variables.add(C);

        Set<Terminal> terminals = new LinkedHashSet<>();
        terminals.add(a);
        terminals.add(b);
        terminals.add(c);

        Set<Production> productions = new LinkedHashSet<>();
        productions.add(new Production(S, Arrays.asList(a, A, a)));
        productions.add(new Production(S, Arrays.asList(b, B, b)));
        productions.add(new Production(A, Arrays.asList(a)));
        productions.add(new Production(A, Arrays.asList(S)));
        productions.add(new Production(C, Arrays.asList(c)));

        ContextFreeGrammar cfg = new ContextFreeGrammar(variables, terminals, productions, S);

        ContextFreeGrammarService service = new ContextFreeGrammarService();
        ContextFreeGrammar newCfg = service.removeProductionsUseless(cfg);
        /*
         * System.out.println("CFG original:\n" + cfg.toString());
         * System.out.println("CFG simplificada:\n" + newCfg.toString());
         */

        // resultado esperado:
        Set<Variable> variablesResult = new LinkedHashSet<>();
        variablesResult.add(S);
        variablesResult.add(A);

        Set<Terminal> terminalsResult = new LinkedHashSet<>();
        terminalsResult.add(a);

        Set<Production> resultProctions = new LinkedHashSet<>();
        resultProctions.add(new Production(A, Arrays.asList(a)));
        resultProctions.add(new Production(A, Arrays.asList(S)));
        resultProctions.add(new Production(S, Arrays.asList(a, A, a)));

        ContextFreeGrammar resultCfg = new ContextFreeGrammar(variablesResult, terminalsResult, resultProctions,
                S);

        assertEquals(resultCfg, newCfg);

    }

    @Test
    @Tag("Teste_04_da_substituicao_de_variaveis")
    void testVariableSubstitution01() {

        Variable A = new Variable("A");
        Variable B = new Variable("B");

        Terminal a = new Terminal("a");
        Terminal b = new Terminal("b");
        Terminal c = new Terminal("c");

        Set<Variable> variables = new LinkedHashSet<>();

        variables.add(A);
        variables.add(B);

        Set<Terminal> terminals = new LinkedHashSet<>();
        terminals.add(a);
        terminals.add(b);
        terminals.add(c);

        Set<Production> productions = new LinkedHashSet<>();
        productions.add(new Production(A, Arrays.asList(a)));
        productions.add(new Production(A, Arrays.asList(a, a, A)));
        productions.add(new Production(A, Arrays.asList(a, b, B, c)));
        productions.add(new Production(B, Arrays.asList(a, b, b, A)));
        productions.add(new Production(B, Arrays.asList(b)));

        // resultado esperado:
        Set<Production> resultProctions = new LinkedHashSet<>();
        resultProctions.add(new Production(A, Arrays.asList(a)));
        resultProctions.add(new Production(A, Arrays.asList(a, a, A)));
        resultProctions.add(new Production(B, Arrays.asList(a, b, b, A)));
        resultProctions.add(new Production(B, Arrays.asList(b)));
        resultProctions.add(new Production(A, Arrays.asList(a, b, a, b, b, A, c)));
        resultProctions.add(new Production(A, Arrays.asList(a, b, b, c)));
        ContextFreeGrammar resultCfg = new ContextFreeGrammar(variables, terminals, resultProctions, A);

        ContextFreeGrammar cfg = new ContextFreeGrammar(variables, terminals, productions, A);
        ContextFreeGrammarService service = new ContextFreeGrammarService();
        ContextFreeGrammar newCfg = service.variableSubstitution(cfg, new Production(A, Arrays.asList(A)),
                new Production(B, Arrays.asList(B)));

        assertEquals(resultCfg, newCfg);
    }

    @Test
    @Tag("Teste_05_da_substituicao_de_variaveis")
    void testVariableSubstitution02() {
        Variable S = new Variable("S");
        Variable A = new Variable("A");
        Variable B = new Variable("B");
        Variable C = new Variable("C");

        Terminal a = new Terminal("a");
        Terminal b = new Terminal("b");
        Terminal c = new Terminal("c");
        Terminal lambda = new Terminal("&");

        Set<Variable> variables = new LinkedHashSet<>();

        variables.add(S);
        variables.add(A);
        variables.add(B);
        variables.add(C);

        Set<Terminal> terminals = new LinkedHashSet<>();
        terminals.add(a);
        terminals.add(b);
        terminals.add(c);
        terminals.add(lambda);

        Set<Production> productions = new LinkedHashSet<>();
        productions.add(new Production(S, Arrays.asList(A, B, C)));
        productions.add(new Production(S, Arrays.asList(C)));
        productions.add(new Production(A, Arrays.asList(a, a, A)));
        productions.add(new Production(A, Arrays.asList(lambda)));
        productions.add(new Production(A, Arrays.asList(a, a)));
        productions.add(new Production(B, Arrays.asList(B, b)));
        productions.add(new Production(B, Arrays.asList(lambda)));
        productions.add(new Production(B, Arrays.asList(b)));
        productions.add(new Production(C, Arrays.asList(a, A, B)));
        productions.add(new Production(C, Arrays.asList(a, S)));
        productions.add(new Production(C, Arrays.asList(b, S)));
        ContextFreeGrammar cfg = new ContextFreeGrammar(variables, terminals, productions, S);
        ContextFreeGrammarService service = new ContextFreeGrammarService();
        ContextFreeGrammar newCfg = service.variableSubstitution(cfg, new Production(S, Arrays.asList(S)),
                new Production(C, Arrays.asList(C)));
        // System.out.println("Substituição C na CFG original:\n" + cfg.toString());
        // System.out.println("CFG simplificada:\n" + newCfg.toString());

    }

    @Test
    @Tag("Teste_06_da_remocao_de_regras_unitarias")
    void testRemoveUnitProductions01() {
        Variable S = new Variable("S");
        Variable X = new Variable("X");

        Terminal a = new Terminal("a");
        Terminal b = new Terminal("b");
        Terminal lambda = new Terminal("&");

        Set<Variable> variables = new LinkedHashSet<>();
        variables.add(S);
        variables.add(X);

        Set<Terminal> terminals = new LinkedHashSet<>();
        terminals.add(a);
        terminals.add(b);
        terminals.add(lambda);

        Set<Production> productions = new LinkedHashSet<>();
        productions.add(new Production(S, Arrays.asList(a, X, a)));
        productions.add(new Production(S, Arrays.asList(b, X, b)));
        productions.add(new Production(X, Arrays.asList(a)));
        productions.add(new Production(X, Arrays.asList(b)));
        productions.add(new Production(X, Arrays.asList(S)));
        productions.add(new Production(X, Arrays.asList(lambda)));

        ContextFreeGrammar cfg = new ContextFreeGrammar(variables, terminals, productions, S);
        ContextFreeGrammarService service = new ContextFreeGrammarService();
        ContextFreeGrammar newCFG = service.removeProductionsUnit(cfg);

        // resultado esperado
        Set<Production> newProductions = new LinkedHashSet<>();
        newProductions.add(new Production(S, Arrays.asList(a, X, a)));
        newProductions.add(new Production(S, Arrays.asList(b, X, b)));
        newProductions.add(new Production(X, Arrays.asList(a)));
        newProductions.add(new Production(X, Arrays.asList(b)));
        newProductions.add(new Production(X, Arrays.asList(lambda)));
        newProductions.add(new Production(X, Arrays.asList(a, X, a)));
        newProductions.add(new Production(X, Arrays.asList(b, X, b)));

        ContextFreeGrammar resultCFG = new ContextFreeGrammar(variables, terminals, newProductions, S);

        assertEquals(resultCFG, newCFG);
    }

    @Test
    @Tag("Teste_07_da_remocao_de_regras_unitarias")
    void testRemoveUnitProductions02() {
        Variable S = new Variable("S");
        Variable X = new Variable("X");
        Variable Y = new Variable("Y");
        Variable Z = new Variable("Z");
        Variable M = new Variable("M");
        Variable N = new Variable("N");

        Terminal a = new Terminal("a");
        Terminal b = new Terminal("b");

        Set<Variable> variables = new LinkedHashSet<>();
        variables.add(S);
        variables.add(X);
        variables.add(Y);
        variables.add(Z);
        variables.add(M);
        variables.add(N);

        Set<Terminal> terminals = new LinkedHashSet<>();
        terminals.add(a);
        terminals.add(b);

        Set<Production> productions = new LinkedHashSet<>();
        productions.add(new Production(S, Arrays.asList(X, Y)));
        productions.add(new Production(X, Arrays.asList(a)));
        productions.add(new Production(Y, Arrays.asList(Z)));
        productions.add(new Production(Y, Arrays.asList(b)));
        productions.add(new Production(Z, Arrays.asList(M)));
        productions.add(new Production(M, Arrays.asList(N)));
        productions.add(new Production(N, Arrays.asList(a)));

        ContextFreeGrammar cfg = new ContextFreeGrammar(variables, terminals, productions, S);
        ContextFreeGrammarService service = new ContextFreeGrammarService();
        ContextFreeGrammar newCFG = service.removeProductionsUnit(cfg);

        // resultado esperado
        Set<Production> newProductions = new LinkedHashSet<>();
        newProductions.add(new Production(S, Arrays.asList(X, Y)));
        newProductions.add(new Production(X, Arrays.asList(a)));
        newProductions.add(new Production(Y, Arrays.asList(a)));
        newProductions.add(new Production(Y, Arrays.asList(b)));
        newProductions.add(new Production(Z, Arrays.asList(a))); // variável inútil
        newProductions.add(new Production(M, Arrays.asList(a))); // variável inútil
        newProductions.add(new Production(N, Arrays.asList(a))); // variável inútil

        ContextFreeGrammar resultCFG = new ContextFreeGrammar(variables, terminals, newProductions, S);

        assertEquals(resultCFG, newCFG);
    }

    @Test
    @Tag("Substituindo variaveis.")
    void replacingVariable() {
        ContextFreeGrammarService cfgs = new ContextFreeGrammarService();

        // !< Variáveis
        Set<Variable> V = new LinkedHashSet<>();
        Set<Terminal> T = new LinkedHashSet<>();

        // Conjunto de variaveis da CFG que vamos usar para comparar o resultado.
        Set<Variable> VF = new LinkedHashSet<>();

        Variable S = new Variable("S");
        Variable A = new Variable("A");

        // Variável que vamos chamar como terceio argumento da função (produção que vai
        // substituir)
        Variable Z = new Variable("Z");

        V.add(S);
        V.add(A);

        VF.add(S);
        VF.add(A);
        VF.add(Z);

        Terminal a = new Terminal("a");

        T.add(a);

        // !< Produções da primeira CFG.
        Set<Production> P = new LinkedHashSet<>();

        // S -> a | aA
        Production p1 = new Production(S, Arrays.asList(a));
        Production p2 = new Production(S, Arrays.asList(a, A));

        // A -> AS | a
        Production p3 = new Production(A, Arrays.asList(A, S));
        Production p4 = new Production(A, Arrays.asList(a));

        // Z -> a (nova produção que a função vai adicionar.)
        Production Za = new Production(Z, Arrays.asList(a));

        // S -> ZA (Produção que vai substituir S -> aA)
        Production subs = new Production(S, Arrays.asList(Z, A));

        /*
         * P antes e depois passando (cfg1, S -> aA, Z -> a).
         * Before:
         * S -> a | aA
         * A -> AS | a
         *
         * After:
         * S -> a | ZA
         * A -> AS | a
         * Z -> a
         */

        P.add(p1);
        P.add(p2);
        P.add(p3);
        P.add(p4);

        Set<Production> PF = new LinkedHashSet<>();
        PF.add(p1);
        PF.add(subs);
        PF.add(Za);
        PF.add(p3);
        PF.add(p4);

        ContextFreeGrammar cfgi = new ContextFreeGrammar(V, T, P, S);
        ContextFreeGrammar cfgf = new ContextFreeGrammar(VF, T, PF, S);

        ContextFreeGrammar c = cfgs.replacingVariable(cfgi, p2, Za);

        assertEquals(cfgf, c);
    }

    @Test
    void toQuasiNormalFormTest() {
        // <!-- Context free grammar not quasi-normal -->

        Variable S = new Variable("S");
        Variable A = new Variable("A");
        Variable B = new Variable("B");
        Variable C = new Variable("C");

        Terminal a = new Terminal("a");
        Terminal b = new Terminal("b");
        Terminal lambda = new Terminal("&");

        // V = { S, A, B, C }
        Set<Variable> V = new LinkedHashSet<>();
        V.add(S);
        V.add(A);
        V.add(B);
        V.add(C);

        // Σ = { a, b }
        Set<Terminal> Σ = new LinkedHashSet<>();
        Σ.add(a);
        Σ.add(b);

        Set<Production> P = new LinkedHashSet<>();
        // S -> abAS | BaA | BCabS | a | b
        P.add(new Production(S, Arrays.asList(a, b, A, S)));
        P.add(new Production(S, Arrays.asList(B, a, A)));
        P.add(new Production(S, Arrays.asList(B, C, a, b, S)));
        P.add(new Production(S, Arrays.asList(a)));
        P.add(new Production(S, Arrays.asList(b)));
        // A -> B | Aa | bAC | baC
        P.add(new Production(A, Arrays.asList(B)));
        P.add(new Production(A, Arrays.asList(A, a)));
        P.add(new Production(A, Arrays.asList(b, A, C)));
        P.add(new Production(A, Arrays.asList(b, a, C)));
        // B -> aB | & | CCabS
        P.add(new Production(B, Arrays.asList(a, B)));
        P.add(new Production(B, Arrays.asList(lambda)));
        P.add(new Production(B, Arrays.asList(C, C, a, b, S)));
        // C -> a | b | CB
        P.add(new Production(C, Arrays.asList(a)));
        P.add(new Production(C, Arrays.asList(b)));
        P.add(new Production(C, Arrays.asList(C, B)));

        ContextFreeGrammar cfgNotQuasiNormal = new ContextFreeGrammar(V, Σ, P, S);

        // <!-- Context free grammar quasi-normal -->

        Variable Z_a = new Variable("Z_a");
        Variable Z_b = new Variable("Z_b");

        // V = { S, A, B, C, Z_a, Z_b }
        Set<Variable> V1 = new LinkedHashSet<>();
        V1.add(Z_a);
        V1.add(Z_b);
        V1.add(S);
        V1.add(A);
        V1.add(B);
        V1.add(C);

        Set<Production> P1 = new LinkedHashSet<>();
        // Z_a -> a
        P1.add(new Production(Z_a, Arrays.asList(a)));
        // Z_b -> b
        P1.add(new Production(Z_b, Arrays.asList(b)));
        // S -> Z_aZ_bAS | BZ_aA | BCZ_aZ_bS | a | b | Z_aZ_bS | Z_aA | BZ_a | CZ_aZ_bS
        P1.add(new Production(S, Arrays.asList(Z_a, Z_b, A, S)));
        P1.add(new Production(S, Arrays.asList(B, Z_a, A)));
        P1.add(new Production(S, Arrays.asList(B, C, Z_a, Z_b, S)));
        P1.add(new Production(S, Arrays.asList(a)));
        P1.add(new Production(S, Arrays.asList(b)));
        P1.add(new Production(S, Arrays.asList(Z_a, Z_b, S)));
        P1.add(new Production(S, Arrays.asList(Z_a, A)));
        P1.add(new Production(S, Arrays.asList(B, Z_a)));
        P1.add(new Production(S, Arrays.asList(C, Z_a, Z_b, S)));
        // A -> AZ_a | Z_bAC | Z_bZ_aC | a | Z_bC | Z_aB | CCZ_aZ_bS
        P1.add(new Production(A, Arrays.asList(A, Z_a)));
        P1.add(new Production(A, Arrays.asList(Z_b, A, C)));
        P1.add(new Production(A, Arrays.asList(Z_b, Z_a, C)));
        P1.add(new Production(A, Arrays.asList(a)));
        P1.add(new Production(A, Arrays.asList(Z_b, C)));
        P1.add(new Production(A, Arrays.asList(Z_a, B)));
        P1.add(new Production(A, Arrays.asList(C, C, Z_a, Z_b, S)));
        // B -> Z_aB | CCZ_aZ_bS | a
        P1.add(new Production(B, Arrays.asList(Z_a, B)));
        P1.add(new Production(B, Arrays.asList(C, C, Z_a, Z_b, S)));
        P1.add(new Production(B, Arrays.asList(a)));
        // C -> a | b | CB
        P1.add(new Production(C, Arrays.asList(a)));
        P1.add(new Production(C, Arrays.asList(b)));
        P1.add(new Production(C, Arrays.asList(C, B)));

        ContextFreeGrammarService cfgServ = new ContextFreeGrammarService();
        ContextFreeGrammar cfgQuasiNormal = new ContextFreeGrammar(V1, Σ, P1, S);
        ContextFreeGrammar cfgMaybeQuasiNormal = cfgServ.toQuasiNormalForm(cfgNotQuasiNormal);

        assertEquals(cfgMaybeQuasiNormal, cfgQuasiNormal);
    }

    @Test
    void toChomskyFormTest() {
        // <!-- Context free grammar not chomsky form -->

        Variable E = new Variable("E");

        Terminal add = new Terminal("+");
        Terminal ast = new Terminal("*");
        Terminal open = new Terminal("[");
        Terminal close = new Terminal("]");
        Terminal x = new Terminal("x");

        // V = { E }
        Set<Variable> V = new LinkedHashSet<>();
        V.add(E);

        // Σ = { +, *, [, ], x }
        Set<Terminal> Σ = new LinkedHashSet<>();
        Σ.add(add);
        Σ.add(ast);
        Σ.add(close);
        Σ.add(open);
        Σ.add(x);

        Set<Production> P = new LinkedHashSet<>();
        // E -> E+E | E*E | [E] | x
        P.add(new Production(E, Arrays.asList(E, add, E)));
        P.add(new Production(E, Arrays.asList(E, ast, E)));
        P.add(new Production(E, Arrays.asList(open, E, close)));
        P.add(new Production(E, Arrays.asList(x)));

        ContextFreeGrammar cfgNotChomskyForm = new ContextFreeGrammar(V, Σ, P, E);

        // <!-- Context free grammar chomsky form -->

        Variable Z_add = new Variable("Z_+");
        Variable Z_ast = new Variable("Z_*");
        Variable Z_open = new Variable("Z_[");
        Variable Z_close = new Variable("Z_]");
        Variable Y_1 = new Variable("Y_1");
        Variable Y_2 = new Variable("Y_2");
        Variable Y_3 = new Variable("Y_3");

        Set<Variable> V1 = new LinkedHashSet<>();
        V1.add(E);
        V1.add(Z_add);
        V1.add(Z_ast);
        V1.add(Z_open);
        V1.add(Z_close);
        V1.add(Y_1);
        V1.add(Y_2);
        V1.add(Y_3);

        Set<Production> P1 = new LinkedHashSet<>();
        P1.add(new Production(E, Arrays.asList(E, Y_1)));
        P1.add(new Production(E, Arrays.asList(E, Y_2)));
        P1.add(new Production(E, Arrays.asList(Z_open, Y_3)));
        P1.add(new Production(E, Arrays.asList(x)));
        P1.add(new Production(Y_1, Arrays.asList(Z_add, E)));
        P1.add(new Production(Y_2, Arrays.asList(Z_ast, E)));
        P1.add(new Production(Y_3, Arrays.asList(E, Z_close)));
        P1.add(new Production(Z_add, Arrays.asList(add)));
        P1.add(new Production(Z_ast, Arrays.asList(ast)));
        P1.add(new Production(Z_open, Arrays.asList(open)));
        P1.add(new Production(Z_close, Arrays.asList(close)));

        ContextFreeGrammarService cfgServ = new ContextFreeGrammarService();
        ContextFreeGrammar cfgChomskyForm = new ContextFreeGrammar(V1, Σ, P1, E);
        ContextFreeGrammar cfgMaybeChomskyForm = cfgServ.toChomskyForm(cfgNotChomskyForm);

        assertEquals(cfgMaybeChomskyForm, cfgChomskyForm);
    }

}
