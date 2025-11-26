package br.ufrn.dimap.glc_simplifier.utils;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@RequiredArgsConstructor
@Getter
@Setter
@EqualsAndHashCode
public class Pair<K, V> {

    @NonNull
    private K first;

    @NonNull
    private V second;

}