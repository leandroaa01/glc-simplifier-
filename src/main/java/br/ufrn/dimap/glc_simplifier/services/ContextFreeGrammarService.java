package br.ufrn.dimap.glc_simplifier.services;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

// import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.ufrn.dimap.glc_simplifier.models.*;
import br.ufrn.dimap.glc_simplifier.utils.*;

@Service
public class ContextFreeGrammarService {

    // @Autowired
    // SymbolService symbolService;

    public ContextFreeGrammar removeLambdaProductions(ContextFreeGrammar cfg) {
        // Print de debug...
        // System.out.println(cfg.toString());
        boolean lambdaIsGrammar = false; // <! variavel que indica se a gramatica gera lambda

        // [!] v_lambda := Conjunto de todas as variáveis que geram lambda.

        Set<Production> P = cfg.getProductions(); // ! Conjunto de regras de produção iniciais.

        // [!] Inicializa v_lambda com as variáveis que produzem lambda diretamente.
        Set<Variable> vLambda = P
                .stream()
                .filter(production -> production.getRhs()
                        .stream().anyMatch(symbol -> symbol.getLabel().equals("&")))
                .map(Production::getLhs)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        // [!] se lambda está na gramatica, então lambdaIsGrammar sera true
        if (vLambda.contains(cfg.getStartVariable())) {
            lambdaIsGrammar = true;
        }
        /*
         * if (lambdaIsGrammar) {
         * System.out.println("A gramática gera a cadeia vazia.");
         * }
         */

        // Print de debug...
        // System.out.println("Passo 1:");
        // vLambda.forEach(System.out::println);

        // [!] Preenche lambda com as variáveis que podem produzir lambda a partir de
        // derivação.
        int oldSize = 0;
        do {
            oldSize = vLambda.size();

            vLambda.addAll(P.stream()
                    .filter(production -> production.getRhs() // [!] Filtra produções cujo RHS é composto apenas por
                                                              // variáveis
                                                              // nulas
                            .stream().allMatch(symbol -> symbol instanceof Variable && vLambda.contains(symbol)))
                    .map(Production::getLhs)
                    .collect(Collectors.toCollection(LinkedHashSet::new)));

        } while (oldSize != vLambda.size());

        // Print de debug...
        // System.out.println("Passo 2:");
        // vLambda.forEach(System.out::println);

        /*
         * System.out.println("dsajfd:");
         * Set<Variable> P1 = cfg.getVariables();
         * P1.removeAll(vLambda);
         * P1.forEach(System.out::println);
         */

        // [!] Conjunto de regras de produção que não derivam lambda.
        Set<Production> P1 = P
                .stream()
                .filter(production -> production.getRhs()
                        .stream() // [!] Filtra produções cujo RHS é composto por não variáveis nulas
                        .allMatch(symbol -> !symbol.getLabel().equals("&")))
                .collect(Collectors.toCollection(LinkedHashSet::new));

        // Print de debug...
        // System.out.println("Passo 3:");
        // P1.forEach(System.out::println);
        // System.out.println("Passo 4 (início):");

        /*
         * Etapa 4: gerar produções retirando quaisquer variáveis que possam gerar
         * lambda.
         * Para cada produção, identificamos os índices onde há variáveis nulas e
         * geramos todas as combinações (subconjuntos não-vazios) de remoção dessas
         * variáveis. Não adicionamos produções com RHS vazia (as regras de remoção
         * de epsilon são tratadas separadamente, se necessário).
         */
        Set<Production> newProductionsAll = new LinkedHashSet<>();

        P1.stream()
                .forEach(p -> {
                    List<Symbol> rhs = p.getRhs(); // [!] lado direito da produção

                    // [!] coleta índices de símbolos que são variáveis nulas
                    List<Integer> nullableIndices = IntStream.range(0, rhs.size()) // [!] gera índices
                            // [!] filtra apenas índices de variáveis nulas
                            .filter(i -> rhs.get(i) instanceof Variable && vLambda.contains(rhs.get(i)))
                            .boxed() // transforma em uma lista de inteiros
                            .collect(Collectors.toList());

                    int n = nullableIndices.size();
                    if (n == 0)
                        return;

                    // [!] mapa índice-> posição no array nullableIndices para checar bits
                    Map<Integer, Integer> posMap = IntStream.range(0, n) // [Gera índices de 0 a n-1]
                            .boxed() // transforma em Integer
                            .collect(Collectors.toMap(j -> nullableIndices.get(j), j -> j));// mapeia índice original
                                                                                            // para posição no
                                                                                            // array

                    IntStream.range(1, 1 << n) // [!] gera números de 1 a 2^(n - 1)
                            .forEach(productions -> { // cada número representa um subconjunto de variáveis nulas a
                                                      // serem removidas
                                List<Symbol> candidate = IntStream.range(0, rhs.size()) // [!] gera índices do RHS
                                        .filter(i -> { // [!] filtra índices a serem mantidos
                                            Integer pos = posMap.get(i); // posição no array de variáveis nulas
                                            // se pos != null e o bit correspondente está ligado => remover
                                            return !(pos != null && (((productions >> pos) & 1) == 1));
                                        })
                                        .mapToObj(rhs::get) // mapeia para símbolo
                                        .collect(Collectors.toList());

                                if (!candidate.isEmpty()) { // [!] evita adicionar produção com RHS vazio
                                    Production newP = new Production(p.getLhs(), candidate);
                                    // if (!P1.contains(newP) && !newProductionsAll.contains(newP)) {
                                    // System.out.println("Gerando nova produção: " + newP);
                                    // }
                                    newProductionsAll.add(newP); // adiciona nova produção ao conjunto
                                }
                            });
                });

        // [!] Adiciona todas as novas produções encontradas a P1
        if (P1.addAll(newProductionsAll)) {
            // System.out.println("Produções atualizadas (adicionadas " +
            // newProductionsAll.size() + ")");
        } else {
            // System.out.println("Nenhuma nova produção gerada no passo 4.");
        }
        // Se a gramática original gerava lambda, adiciona a produção S -> &
        if (lambdaIsGrammar) {
            Production lambdaProduction = new Production(cfg.getStartVariable(), List.of(new Terminal("&")));
            if (P1.add(lambdaProduction)) {
                // System.out.println("Adicionando produção de lambda: " + lambdaProduction);
            }
        }

        // Debug
        // System.out.println("GLC final:");
        // P1.forEach(System.out::println);
        // Retorna nova gramática com as produções atualizadas
        // return null;
        return new ContextFreeGrammar(cfg.getVariables(), cfg.getTerminals(), P1, cfg.getStartVariable());
    }

    public ContextFreeGrammar removeProductionsUseless(ContextFreeGrammar cfg) {
        // [!] Conjunto de produções iniciais
        Set<Production> P = cfg.getProductions();

        // [!] Encontrar variáveis geradoras (que derivam alguma cadeia de terminais)
        Set<Variable> generating = P.stream()
                .filter(productions -> productions.getRhs().stream()
                        .allMatch(symbol -> symbol instanceof Terminal)) // [!] Filtra produções que têm apenas
                                                                         // terminais no RHS
                .map(Production::getLhs) // [!] Mapeia para o lado esquerdo da produção
                .collect(Collectors.toCollection(LinkedHashSet::new));
        // Print de debug...
        /*
         * System.out.println("passo 1:");
         * generating.forEach(System.out::println);
         */
        int oldSize;
        do {
            oldSize = generating.size();
            generating.addAll(P.stream() // [!] Adiciona variáveis geradoras
                    .filter(productions -> productions.getRhs()
                            .stream()
                            // [!] Filtra produções que têm apenas terminais ou variáveis geradoras no RHS
                            .allMatch(symbol -> (symbol instanceof Terminal) ||
                                    (symbol instanceof Variable
                                            && generating.contains(symbol))))
                    .map(Production::getLhs)
                    .collect(Collectors.toCollection(LinkedHashSet::new)));
        } while (oldSize != generating.size());

        /*
         * System.out.println("passo 2:");
         * generating.forEach(System.out::println);
         */

        // [!] filtar produções cuja LHS é geradora e cujo RHS contém apenas símbolos
        // geradores
        Set<Production> P1 = P.stream()
                .filter(productions -> generating.contains(productions.getLhs()) && productions.getRhs()
                        .stream()
                        .allMatch(symbol -> (symbol instanceof Terminal)
                                || (symbol instanceof Variable
                                        && generating.contains(symbol))))
                .collect(Collectors.toCollection(LinkedHashSet::new));

        /*
         * System.out.println("passo 3:");
         * P1.forEach(System.out::println);
         */

        // 2 Encontrar variáveis alcançáveis a partir da inicial, usando apenas P1
        Set<Variable> reachable = new LinkedHashSet<>();
        reachable.add(cfg.getStartVariable()); // Inicializa com a variável inicial
        do {
            oldSize = reachable.size();
            reachable.addAll(P1.stream() // [!] Adiciona variáveis alcançáveis
                    .filter(productions -> reachable.contains(productions.getLhs())) // [!] Filtra produções cujo LHS é
                                                                                     // alcançável
                    .flatMap(productions -> productions.getRhs().stream()) // [!] Extrai símbolos do RHS
                    .filter(symbol -> symbol instanceof Variable) // [!] Filtra apenas variáveis
                    .map(symbol -> (Variable) symbol) // [!] Mapeia para Variable
                    .collect(Collectors.toCollection(LinkedHashSet::new)));
        } while (oldSize != reachable.size());

        /*
         * System.out.println("passo 4:");
         * reachable.forEach(System.out::println);
         */

        // Filtra produções cuja LHS é alcançável
        Set<Production> P2 = P1.stream()
                .filter(productions -> reachable.contains(productions.getLhs())) // [!] Filtra produções cujo LHS é
                                                                                 // alcançável
                .collect(Collectors.toCollection(LinkedHashSet::new)); // [!] Mantém ordem

        /*
         * System.out.println("passo 5:");
         * P2.forEach(System.out::println);
         */

        // Conjunto final de variáveis: apenas as que são geradoras e alcançáveis
        Set<Variable> V2 = cfg.getVariables()
                .stream()
                .filter(generating::contains) // [!] Filtra variáveis geradoras
                .filter(reachable::contains) // [!] Filtra variáveis alcançáveis
                .collect(Collectors.toCollection(LinkedHashSet::new)); // [!] Mantém ordem

        /*
         * System.out.println("passo 6:");
         * V2.forEach(System.out::println);
         */

        // Conjunto final de terminais: aqueles que aparecem em P2
        Set<Terminal> T2 = P2.stream()
                .flatMap(productions -> productions.getRhs().stream()) // [!] Extrai símbolos do RHS
                .filter(symbol -> symbol instanceof Terminal) // [!] Filtra apenas terminais
                .map(symbol -> (Terminal) symbol) // [!] Mapeia para Terminal
                .collect(Collectors.toCollection(LinkedHashSet::new)); // [!] Mantém ordem

        /*
         * System.out.println("passo 7:");
         * T2.forEach(System.out::println);
         */

        return new ContextFreeGrammar(V2, T2, P2, cfg.getStartVariable());
    }

    public ContextFreeGrammar variableSubstitution(ContextFreeGrammar cfg,
            Production a,
            Production b) {
        SymbolService symbolService = new SymbolService();
        // Coleta todas as produções da gramática
        Set<Production> todasProducoes = cfg.getProductions();
        Variable varA = a.getLhs();
        Variable varB = b.getLhs();

        // 1. Coleta produções de B
        List<Production> producoesDeB = todasProducoes.stream()
                .filter(p -> p.getLhs().equals(varB))
                .collect(Collectors.toList());

        // Nada a fazer se B não possui produções
        if (producoesDeB.isEmpty()) {
            return cfg;
        }

        // 2. RHS possíveis de B
        List<List<Symbol>> alternativasDeB = producoesDeB.stream()
                .map(Production::getRhs)
                .collect(Collectors.toList());

        // 3. Produções de A que contêm B no RHS
        List<Production> producoesAComB = todasProducoes.stream()
                .filter(p -> p.getLhs().equals(varA))
                .filter(p -> symbolService.contemVariavel(p.getRhs(), varB))
                .collect(Collectors.toList());

        // Se A não contém B em nenhuma produção, retorna inalterado
        if (producoesAComB.isEmpty()) {
            return cfg;
        }

        // 4. Conjunto inicial com todas as produções
        Set<Production> novasProducoes = new LinkedHashSet<>(todasProducoes);

        // 5. Expande cada produção de A que contém B
        for (Production prodOriginal : producoesAComB) {
            List<List<Symbol>> expansoes = gerarExpansoesSubstituindo(prodOriginal.getRhs(), varB, alternativasDeB);

            Set<Production> geradas = expansoes.stream()
                    .map(novoRhs -> new Production(varA, novoRhs))
                    .collect(Collectors.toCollection(LinkedHashSet::new));

            novasProducoes.addAll(geradas);
            // Remove a produção original que contém B
            novasProducoes.remove(prodOriginal);
        }

        return new ContextFreeGrammar(cfg.getVariables(), cfg.getTerminals(),
                novasProducoes, cfg.getStartVariable());
    }

    public ContextFreeGrammar removeLeftSideRecurrence(ContextFreeGrammar cfg) {

        Set<Production> P = cfg.getProductions();

        // encontra as produções que são recursivas à esquerda
        Set<Production> l_recursive_productions = P.stream()
                .filter(productions -> productions.getRhs().getFirst().getLabel()
                        .equals(productions.getLhs().getLabel())) // [!]
                                                                  // filtra
                                                                  // as
                                                                  // produções
                                                                  // recursivas
                                                                  // à
                                                                  // esquerda
                .collect(Collectors.toCollection(LinkedHashSet::new)); // [!] transforma em set de novo

        // encontra as variáveis que são recursivas à esquerda
        Set<Variable> l_recursive_variables = l_recursive_productions.stream()
                .map(Production::getLhs).collect(Collectors.toCollection(LinkedHashSet::new));

        // inicializa um set que incluirá todas as produções com variáveis recursivas
        Set<Production> productions_rec_vars = new LinkedHashSet<>(P);
        productions_rec_vars.clear();

        // move todas as produções recursivas para um novo set para serem tratadas

        Iterator<Production> it = P.iterator();
        while (it.hasNext()) { // remove todas as produções não recursivas de variáveis recursivas do set final
            Production prod = it.next();
            if (l_recursive_variables.contains(prod.getLhs())) {
                productions_rec_vars.add(prod);
                it.remove();
            }

        }

        SymbolService symbolService = new SymbolService();

        // para cada variável recursiva, encontra suas produções no set
        for (Variable var : l_recursive_variables) {

            // usa a função find_next_variable para encontrar, em LaTeX, a variável seguinte
            Variable variable = new Variable(symbolService.find_next_variable(var));

            for (Production pro : productions_rec_vars) {

                if (pro.getLhs().equals(var)) {

                    List<Symbol> rhs = new ArrayList<>(pro.getRhs());

                    // caso seja uma produção recursiva
                    // 1 - retira a variável do lado esquerdo
                    // 2 - adiciona a produção restante ao grupo original de produções caso não seja
                    // vazia
                    // 3 - adiciona a nova variável ao lado direito da produção restante
                    // 4 - adiciona a nova produção ao grupo original de produções
                    if (pro.getRhs().getFirst().equals(var)) { // se é uma produção recursiva
                        rhs.remove(0);
                        if (!rhs.isEmpty()) {
                            P.add(new Production(variable, rhs));
                        }

                        List<Symbol> symbols = new ArrayList<>(rhs);
                        symbols.add(variable);
                        P.add(new Production(variable, symbols));
                    }

                    // caso não seja uma produção recursiva
                    // 1 - adiciona essa produção à lista original de produções
                    // 2 - concatena a nova variável ao fim
                    // 3 - adiciona essa produçãp à lista original de produções
                    else {
                        P.add(new Production(var, rhs));
                        List<Symbol> more = new ArrayList<>(rhs);
                        more.add(variable);
                        P.add(new Production(var, more));
                    }
                    // remove essa produção do set de tratamento para maior otimização
                    // productions_rec_vars.remove(pro);

                }
            }

        }

        Set<Variable> V = P.stream()
                .map(Production::getLhs).collect(Collectors.toCollection(LinkedHashSet::new));

        return new ContextFreeGrammar(V, cfg.getTerminals(), P, cfg.getStartVariable());
    }

    public ContextFreeGrammar removeProductionsUnit(ContextFreeGrammar cfg) {
        // remoção de regras unitárias é composta por duas etapas
        // a) construção do fecho de cada variável
        // b) exclusão das produções da forma A -> B

        // fecho de uma variável: conjunto de variáveis que podem substituí-la
        // transitivamente

        // a)
        // para toda variável A no conjunto V (1)
        // faça fecho_A = {B | A != B && A ->+ B} (2)
        // OBS: (2) é parecido com BFS...? ent implementei assi

        // b) G1 = <V, Σ, P1, S>, onde P1 é construído como segue:
        // P1 = {A -> a | a não pertence a V}; (i)
        // para toda A em V (ii) e B em fecho_A (iii)
        // faça se B -> a pertence a P && a não pertence a V (iv)
        // então P1 = P1 união {A -> a}; (v)
        // OBS: (i) = ou 'a' é terminal ou 'a' tem mais símbolos

        // parte a)
        HashMap<Variable, Set<Variable>> closure = new HashMap<>();
        // (1)
        for (Variable A : cfg.getVariables()) {
            Set<Variable> closureA = new LinkedHashSet<>();
            Deque<Variable> queue = new ArrayDeque<>();
            Set<Variable> visited = new LinkedHashSet<>();

            queue.push(A);
            visited.add(A);

            while (!queue.isEmpty()) {
                Variable curr = queue.pop();

                for (Production prod : cfg.getProductions()) {
                    // (2)
                    if (prod.getLhs().equals(curr) && prod.getRhs().size() == 1
                            && prod.getRhs().get(0) instanceof Variable) {
                        Variable B = (Variable) prod.getRhs().get(0);

                        if (!B.equals(A) && visited.add(B)) {
                            closureA.add(B);
                            queue.push(B);
                        }
                    }
                }
            }
            // agora cada variável tem um fecho associado
            closure.put(A, closureA);
        }

        // parte b)
        Set<Production> P1 = new LinkedHashSet<>();
        // (i)
        for (Production prod1 : cfg.getProductions()) {
            if (!(prod1.getRhs().size() == 1 && prod1.getRhs().get(0) instanceof Variable)) {
                P1.add(prod1);
            }
        }
        // (ii)
        for (Variable A : cfg.getVariables()) {
            // (iii)
            for (Variable B : closure.get(A)) {
                for (Production prod : cfg.getProductions()) {
                    // (iv)
                    if (prod.getLhs().equals(B)
                            && !(prod.getRhs().size() == 1 && prod.getRhs().get(0) instanceof Variable)) {
                        // (v)
                        P1.add(new Production(A, prod.getRhs()));
                    }
                }
            }
        }

        return new ContextFreeGrammar(cfg.getVariables(), cfg.getTerminals(), P1, cfg.getStartVariable());
    }

    public ContextFreeGrammar replacingVariable(ContextFreeGrammar cfg, Production A, Production B) {

        Set<Variable> newVariables = new LinkedHashSet<>(cfg.getVariables());
        newVariables.add(B.getLhs());

        Set<Production> newProductions = new LinkedHashSet<>();

        // Adiciona todas as produções originais, exceto a antiga A (será substituída)
        for (Production p : cfg.getProductions()) {
            if (!p.equals(A)) {
                newProductions.add(p);
            }
        }

        // Garante que a regra B -> beta exista
        newProductions.add(B);

        // 2. Lógica de Substituição
        List<Symbol> sourceRhs = A.getRhs();
        List<Symbol> pattern = B.getRhs();
        List<Symbol> newRhs = new ArrayList<>();

        int n = sourceRhs.size();
        int m = pattern.size();
        int i = 0;

        while (i < n) {
            // Verifica se temos espaço suficiente e se há match completo
            boolean match = true;
            if (i + m <= n) {
                for (int j = 0; j < m; j++) {
                    if (!sourceRhs.get(i + j).equals(pattern.get(j))) {
                        match = false;
                        break;
                    }
                }
            } else {
                match = false;
            }

            if (match) {
                // Se deu match completo:
                // 1. Adiciona a variável B
                newRhs.add(B.getLhs());
                // 2. Avança o índice pelo tamanho do padrão (beta)
                i += m;
            } else {
                // 1. Adiciona apenas o símbolo ATUAL
                newRhs.add(sourceRhs.get(i));
                // 2. Avança apenas UM passo para tentar match na próxima posição
                i++;
            }
        }

        // Adiciona a nova versão de A modificada
        newProductions.add(new Production(A.getLhs(), newRhs));

        return new ContextFreeGrammar(newVariables, cfg.getTerminals(), newProductions, cfg.getStartVariable());
    }

    /**
     * Gera todas as expansões substituindo TODAS as ocorrências de varB
     * pelas alternativas fornecidas em alternativasDeB.
     * Não expande recursivamente Bs que apareçam dentro das alternativas.
     *
     * Estratégia:
     * - Segmentar o RHS original em blocos entre ocorrências de B.
     * - Fazer produto cartesiano das alternativas sobre cada posição de B.
     */
    private List<List<Symbol>> gerarExpansoesSubstituindo(List<Symbol> rhsOriginal,
            Variable varB, List<List<Symbol>> alternativasDeB) {
        SymbolService symbolService = new SymbolService();
        if (!symbolService.contemVariavel(rhsOriginal, varB)) {
            return List.of(rhsOriginal);
        }

        // Segmenta: seg0 (antes da 1ª B), seg1 (entre B1 e B2), ..., segK (após última
        // B)
        List<List<Symbol>> segmentos = new ArrayList<>();
        List<Symbol> atual = new ArrayList<>();

        int ocorrenciasB = 0;
        for (Symbol s : rhsOriginal) {
            if (s instanceof Variable && s.equals(varB)) {
                segmentos.add(atual);
                atual = new ArrayList<>();
                ocorrenciasB++;
            } else {
                atual.add(s);
            }
        }
        segmentos.add(atual); // último segmento

        List<List<Symbol>> resultados = new ArrayList<>();
        // Backtracking para montar combinações
        combinarSegmentos(segmentos, alternativasDeB, 0, new ArrayList<>(), resultados);
        return resultados;
    }

    /**
     * Backtracking do produto cartesiano:
     * Entre cada par de segmentos entra uma alternativa de B.
     * segmentos tamanho = K+1; existem K posições para inserir RHS de B.
     */
    private void combinarSegmentos(List<List<Symbol>> segmentos, List<List<Symbol>> alternativasDeB, int indice,
            List<Symbol> acumulado, List<List<Symbol>> resultados) {

        // Último segmento: anexar e finalizar
        if (indice == segmentos.size() - 1) {
            List<Symbol> completo = new ArrayList<>(acumulado);
            completo.addAll(segmentos.get(indice));
            resultados.add(completo);
            return;
        }

        // Adiciona segmento corrente
        List<Symbol> base = new ArrayList<>(acumulado);
        base.addAll(segmentos.get(indice));

        // Para cada alternativa de B, avança
        for (List<Symbol> alternativa : alternativasDeB) {
            List<Symbol> prox = new ArrayList<>(base);
            prox.addAll(alternativa);
            combinarSegmentos(segmentos, alternativasDeB, indice + 1, prox, resultados);
        }

    }

    // <!-- NORMAL FORMS -->

    /**
     * Converts the given context-free grammar (CFG) into a <b>Quasi-Normal
     * Form</b>, as described in the literature on grammar simplification.
     *
     * <p>
     * A grammar is said to be in Quasi-Normal Form when all its productions
     * conform to one of the following shapes:
     * </p>
     *
     * <ul>
     * <li>{@code A_i -> A_j ... A_k}</li>
     * <li>{@code A_i -> a}</li>
     * </ul>
     *
     * <p>
     * with
     * {@code A_i, A_j, ..., A_k} belonging to the set of initial cfg
     * and
     * {@code a} belonging to the union beetween lambda-set and the grammar
     * alphabet.
     * </p>
     *
     * <p>
     * The resulting grammar satisfies all conditions required for Quasi-Normal
     * Form, making it suitable for subsequent transformations into stronger normal
     * forms such as <b>CNF (Chomsky Normal Form)</b> and <b>GNF (Greibech Normal
     * Form)</b>.
     * </p>
     *
     * @param cfg the context-free grammar to be transformed
     * @return a new {@link ContextFreeGrammar} instance equivalent to {@code cfg},
     *         but rewritten in Quasi-Normal Form
     */
    public ContextFreeGrammar toQuasiNormalForm(ContextFreeGrammar cfg) {
        ProductionService prodServ = new ProductionService();

        /*
         * We initially applied normalization to the body of the grammar productions in
         * order to remove all terminals between variables.
         */
        Set<Production> newP = prodServ.normalizeRhs(cfg.getProductions(), cfg.getVariables());

        /*
         * Since normalization generates new variables, we need to extract these
         * variables from the new set of productions. Thus, we create the first new
         * grammar.
         */
        Set<Variable> newV = prodServ.extractVariables(newP);
        ContextFreeGrammar newG = new ContextFreeGrammar(newV, cfg.getTerminals(), newP, cfg.getStartVariable());

        /*
         * Since removing lambda productions can generate unitary productions, we first
         * check for this first case.
         */
        if (prodServ.containsLambdaProductions(newG.getProductions())) {
            newG = removeLambdaProductions(newG);
        }

        if (prodServ.containsProductionsUnit(newG.getProductions())) {
            newG = removeProductionsUnit(newG);
        }

        /*
         * In 'MENEZES, Paulo Blauth', we see that the removal of useless productions is
         * optional (I believe because it is done indirectly in the execution of the
         * Chomsky and Greibech normal form algorithms), therefore, this part was not
         * implemented in this method.
         * 
         * newG = removeProductionsUseless(newG);
         */

        return newG;
    }

    public ContextFreeGrammar toChomskyForm(ContextFreeGrammar cfg) {
        ContextFreeGrammar G1 = toQuasiNormalForm(cfg);

        int index = 1;
        int oldSize = 0;

        /*
         * The central idea of ​​the method is to perform successive substitutions as
         * long as our grammar has productions with the right-hand side (rhs) containing
         * more than two variable symbols.
         * 
         * To do this, I create a loop that repeats continuously as long as my set of
         * productions grows.
         * 
         * My set of productions growing means that new productions are being added
         * (HAHAHA), that is, new variables are being generated to replace continuous
         * strings of two variable symbols within the productions.
         */
        do {
            oldSize = G1.getProductions().size();

            /*
             * Filter out productions that have a right-hand side (rhs) with a size greater
             * than or equal to 3.
             */
            Set<Production> prodWithRhsGeq3 = G1.getProductions().stream().filter((Production production) -> {
                return production.getRhs().size() >= 3;
            }).collect(Collectors.toCollection(LinkedHashSet::new));

            if (prodWithRhsGeq3.size() == 0) {
                break;
            }

            /*
             * Map each pair of adjacent variables to its number of occurrences.
             * 
             * The idea here is to avoid generating too many new variables. With the number
             * of occurrences, I can determine the best variable to replace it with.
             * 
             * I map by traversing the list of symbols from back to front, to have a better
             * chance of generating a right-recursive grammar.
             */
            Map<Pair<Symbol, Symbol>, Integer> occurrences = new LinkedHashMap<>();
            for (Production production : prodWithRhsGeq3) {
                List<Symbol> rhs = production.getRhs();
                for (int i = rhs.size() - 1; i > 0; i--) {
                    Pair<Symbol, Symbol> p = new Pair<>(rhs.get(i - 1), rhs.get(i));
                    occurrences.put(p, occurrences.getOrDefault(p, 0) + 1);
                }
            }

            /*
             * Find the pair with the highest number of occurrences.
             */
            Pair<Symbol, Symbol> highPair = null; // Pair with the highest number of occurrences.
            int highOccurrence = 0; // Hghest number of occurrences.
            for (Map.Entry<Pair<Symbol, Symbol>, Integer> entry : occurrences.entrySet()) {
                if (entry.getValue() > highOccurrence) {
                    highOccurrence = entry.getValue();
                    highPair = entry.getKey();
                }
            }

            /*
             * Since I'm ensuring that `prodWithRhsGeq3` is not null, this check is only to
             * prevent the Java LSP from giving a null reference warning in `highPair`.
             * 
             * I did this to avoid having to create additional logic to consider the first
             * pair in the map as the most frequent.
             */
            if (highPair == null) {
                throw new RuntimeException("For some reason it stopped here... xD");
            }

            /*
             * I create a new variable and consequently a new production that produces the
             * pair of symbols with the highest occurrence.
             * 
             * Immediately afterwards, I replace the pair with `newVar` in all productions
             * that produce it.
             */
            Variable newVar = new Variable("Y_" + String.valueOf(index++));
            Production newProd = new Production(newVar, Arrays.asList(highPair.getFirst(), highPair.getSecond()));

            for (Production production : prodWithRhsGeq3) {
                G1 = replacingVariable(G1, production, newProd);
            }

        } while (oldSize != G1.getProductions().size());

        return G1;
    }

    // public ContextFreeGrammar toGreibechForm(ContextFreeGrammar cfg) {
    // return null; // STUB
    // }

}
