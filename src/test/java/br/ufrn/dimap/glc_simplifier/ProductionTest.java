package br.ufrn.dimap.glc_simplifier;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import br.ufrn.dimap.glc_simplifier.models.Production;
import br.ufrn.dimap.glc_simplifier.models.Terminal;
import br.ufrn.dimap.glc_simplifier.models.Variable;
import br.ufrn.dimap.glc_simplifier.services.ProductionService;

@SpringBootTest
public class ProductionTest {

    @Test
    void normalizeRhsTest() {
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

        Variable Z_a = new Variable("Z_a");
        Variable Z_b = new Variable("Z_b");

        // V = { S, A, B, C, Z_a, Z_b }
        Set<Variable> V1 = new LinkedHashSet<>();
        V1.add(S);
        V1.add(A);
        V1.add(B);
        V1.add(C);
        V1.add(Z_a);
        V1.add(Z_b);

        Set<Production> P1 = new LinkedHashSet<>();
        // S -> Z_aZ_bAS | BZ_aA | BCZ_aZ_bS | a | b
        P1.add(new Production(S, Arrays.asList(Z_a, Z_b, A, S)));
        P1.add(new Production(S, Arrays.asList(B, Z_a, A)));
        P1.add(new Production(S, Arrays.asList(B, C, Z_a, Z_b, S)));
        P1.add(new Production(S, Arrays.asList(a)));
        P1.add(new Production(S, Arrays.asList(b)));
        // A -> B | AZ_a | Z_bAC | Z_bZ_aC
        P1.add(new Production(A, Arrays.asList(B)));
        P1.add(new Production(A, Arrays.asList(A, Z_a)));
        P1.add(new Production(A, Arrays.asList(Z_b, A, C)));
        P1.add(new Production(A, Arrays.asList(Z_b, Z_a, C)));
        // B -> Z_aB | & | CCZ_aZ_bS
        P1.add(new Production(B, Arrays.asList(Z_a, B)));
        P1.add(new Production(B, Arrays.asList(lambda)));
        P1.add(new Production(B, Arrays.asList(C, C, Z_a, Z_b, S)));
        // C -> a | b | CB
        P1.add(new Production(C, Arrays.asList(a)));
        P1.add(new Production(C, Arrays.asList(b)));
        P1.add(new Production(C, Arrays.asList(C, B)));
        // Z_a -> a
        P1.add(new Production(Z_a, Arrays.asList(a)));
        // Z_b -> a
        P1.add(new Production(Z_b, Arrays.asList(b)));

        ProductionService productionService = new ProductionService();

        Set<Production> normalized = productionService.normalizeRhs(P, V);

        assertEquals(P1, normalized);

    }

}
