package br.ufrn.dimap.glc_simplifier.services;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import br.ufrn.dimap.glc_simplifier.models.ContextFreeGrammar;
import br.ufrn.dimap.glc_simplifier.models.Production;
import br.ufrn.dimap.glc_simplifier.models.Symbol;
import br.ufrn.dimap.glc_simplifier.models.Terminal;
import br.ufrn.dimap.glc_simplifier.models.Variable;

public class FileParserService {
    //>========ESTADOS========<
    // Estados para controlar a leitura do formato estendido
    private enum Section {
        NONE, VARIABLES, TERMINALS, INITIAL, RULES
    }
    //>========================<
    //>=========PARSER=========<
    //==> O map abaixo vai sempre que encontrar um símbolo, verificar se ele já existe no mapa. 
    //Se sim, use a instância existente; caso contrário, ele cria e salva. 
    public ContextFreeGrammar parse(BufferedReader reader) throws IOException {
        Map<String, Variable> variableMap = new HashMap<>();
        Map<String, Terminal> terminalMap = new HashMap<>();
        Set<Production> productions = new LinkedHashSet<>(); 
            
        Variable startVariable = null;
        Section mCurrentSection = Section.NONE;

        boolean isExtended = false;

        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();

            //====> Ignora linhas vazias e comentários
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            //====> Detecção de Seções, funciona no extendido.
            if (line.equals("[variaveis]")) {
                mCurrentSection = Section.VARIABLES;
                isExtended = true;
                continue;
            } else if (line.equals("[terminais]")) {
                mCurrentSection = Section.TERMINALS;
                isExtended = true;
                continue;
            } else if (line.equals("[inicial]")) {
                mCurrentSection = Section.INITIAL;
                isExtended = true;
                continue;
            } else if (line.equals("[regras]")) {
                mCurrentSection = Section.RULES;
                isExtended = true;
                continue;
            }

            // Processamento baseada na seção atual
            switch (mCurrentSection) {
                case VARIABLES:
                    variableMap.putIfAbsent(line, new Variable(line));
                    break;
                    
                case TERMINALS:
                    terminalMap.putIfAbsent(line, new Terminal(line));
                    break;
                    
                case INITIAL:
                    variableMap.putIfAbsent(line, new Variable(line));
                    startVariable = variableMap.get(line);
                    break;

                case RULES:
                case NONE: 

                    parseAuxiliar(line, variableMap, terminalMap, productions, isExtended);
                    
                   //===> Adotei por convenção que no modo compacto,
                   //  primeira variável do lado esquerdo é a inicial
                    if (!isExtended && startVariable == null && !productions.isEmpty()) {
                         startVariable = productions.iterator().next().getLhs();
                    }
                    break;
            }
        }

        if (startVariable == null) {
            throw new RuntimeException("Variável inicial não definida.");
        }

        // Retorna a GLC montada
        return new ContextFreeGrammar(
                new LinkedHashSet<>(variableMap.values()),
                new LinkedHashSet<>(terminalMap.values()),
                productions,
                startVariable
        );
    }
    //>========================<

    private void parseAuxiliar(
            String line,
            Map<String, Variable> variableMap,
            Map<String, Terminal> terminalMap,
            Set<Production> productions,
            boolean isExtended
    ) {
        //===> O que está separando o lhs do rhs é somente o simbolo ->, então procuramos por ele
        String[] parts = line.split("->");
        if (parts.length != 2) {
            throw new RuntimeException("Formato de regra inválido: " + line);
        }

        String lhsLabel = parts[0].trim();
        String rhsContent = parts[1].trim();

        
        if (!variableMap.containsKey(lhsLabel)) {

            variableMap.put(lhsLabel, new Variable(lhsLabel));
        }
        Variable lhs = variableMap.get(lhsLabel);
        //===> Corta as linhas por |
        String[] alternatives = rhsContent.split("\\|");

        for (String alternative : alternatives) {
            List<Symbol> ruleSymbols = new ArrayList<>();
            String sequence = alternative.trim();

            
            if (!sequence.equals("&")) {
                for (int i = 0; i < sequence.length(); i++) {
                    String charLabel = String.valueOf(sequence.charAt(i));
                    
                    Symbol symbol;
                    
                    if (variableMap.containsKey(charLabel)) {
                        symbol = variableMap.get(charLabel);
                    } else if (terminalMap.containsKey(charLabel)) {
                        symbol = terminalMap.get(charLabel);
                    } else {
                        if (isUpperCase(charLabel) && !isExtended) {
                            Variable v = new Variable(charLabel);
                            variableMap.put(charLabel, v);
                            symbol = v;
                        } else {
                            Terminal t = new Terminal(charLabel);
                            terminalMap.put(charLabel, t);
                            symbol = t;
                        }
                    }
                    ruleSymbols.add(symbol);
                }
            }
            productions.add(new Production(lhs, ruleSymbols));
        }
    }

    private boolean isUpperCase(String s) {
        return s.matches("[A-Z]");
    }
}