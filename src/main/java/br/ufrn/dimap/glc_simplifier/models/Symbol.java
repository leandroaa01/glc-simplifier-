package br.ufrn.dimap.glc_simplifier.models;

import lombok.Getter;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public abstract class Symbol {

    @NonNull
    @ToString.Include
    @EqualsAndHashCode.Include
    private final String label;

    public abstract boolean isTerminal();

}
