# Forma quasi-normal
- $A_{i} \rightarrow A_{j} \cdots A_{k}$
- $A_{i} \rightarrow  \alpha$

Com $A_{i}, A_{j},\cdots, A_{K} \in \mathcal{V}$ e $a \in \Sigma \cup \{\lambda\}$.


# Forma Normal de Chomsky
- $A \rightarrow BC$
- $A \rightarrow \alpha$

Com $A, B, C \in \mathcal{V}$ e $\alpha \in \Sigma \cup \{\lambda\}$

# Forma Normal de Greibach

- $A_i \rightarrow aA_j, \cdots, A_k$
- $A_i \rightarrow w$

Com $A_{i}, A_{j}, \cdots, A_{k} \in \mathcal{V}$ e $\alpha \in \Sigma$ e $w \in \Sigma \cup \{\lambda\}$.

---
 
```java
public ContextFreeGrammar removeLambdaProductions(ContextFreeGrammar cfg) {
    // Verificar se lambda pertence a L(cfg)
    //      S → λ
    //      A → B → ... → λ
}

public ContextFreeGrammar toChomsky(ContextFreeGrammar cfg) {
    //   (i) Garante que a CFG está na forma quasi-normal.
    //  (ii) Remover variáveis unitárias.
    // (iii) Remover variáveis inúteis.
    //  (iv) Remover variáveis unitárias.
}

public ContextFreeGrammar toGreibech(ContextFreeGrammar cfg) {
    //   (i) Garente que a CFG está na forma quasi-normal.
    //  (ii) 
    // (iii) 
    //  (iv) 
}

```
