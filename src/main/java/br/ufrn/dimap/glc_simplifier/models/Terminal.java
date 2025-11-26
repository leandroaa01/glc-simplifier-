package br.ufrn.dimap.glc_simplifier.models;

import lombok.NonNull;

public class Terminal extends Symbol {

    public Terminal(@NonNull String label) {
        super(label);
    }

    @Override
    public boolean isTerminal() {
        return true;
    }

}
