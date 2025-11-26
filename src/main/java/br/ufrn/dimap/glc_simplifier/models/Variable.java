package br.ufrn.dimap.glc_simplifier.models;

import lombok.NonNull;

public class Variable extends Symbol {

    public Variable(@NonNull String label) {
        super(label);
    }

    @Override
    public boolean isTerminal() {
        return false;
    }

}
