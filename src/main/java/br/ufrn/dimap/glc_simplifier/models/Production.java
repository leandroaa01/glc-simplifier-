package br.ufrn.dimap.glc_simplifier.models;

import java.util.List;
import java.util.stream.Collectors;

import lombok.Getter;
import lombok.EqualsAndHashCode;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@EqualsAndHashCode
public class Production {

    @NonNull
    private Variable lhs;
    @NonNull
    private List<Symbol> rhs;

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(lhs.getLabel()).append(" -> ");
        sb.append(rhs.stream().map(Symbol::getLabel).collect(Collectors.joining()));
        return sb.toString();
    }

}
