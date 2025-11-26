<!-- S -> A'B'AS
S -> BA'A
S -> BCA'B'S
S -> A'B'S
S -> CA'B'S
A -> B'AC
A -> B'A'C
A -> CCA'B'S
B -> CCA'B'S -->

<!-- I. Definir "melhor" conjunto de pares que serão substituídos por novas variáveis.

I.I Pegar uma produção qualquer e para cada par de variáveis distintas que estão lado a lado, fazer todas as combinações de pares adjacentes e checar para cada par, a quantidade de vezes que ele aparece nas demais produções. -->


## Teorema

**Teorema** Seja $G = \langle V, \Sigma, P, S \rangle$ uma GLC, qualquer produção $A \rightarrow \alpha \in P$, com $\alpha \in V^{\ast}$. Se $\#\alpha = k \ge 3$ então o número de pares distintos de variáveis djacentes $(\alpha_{1}, \alpha_{2})$ contidos em $\alpha$ é dado por $$k - 1$$

## Complexidade

Para **uma produção** com $\#\alpha = k$:

- Contar os pares adjacentes custa $O(k - 1)$  
- Verificar a ocorrência de cada par nas demais $n$ produções custa $O(n)$

Portanto, o custo é:

$$
O(k - 1 + n) = O(k + n)
$$

Para **todas as produções** da gramática, assumindo tamanho médio $k$:

$$
O(n(k - 1)) = O(nk)
$$

onde $n$ é o número total de produções.

Fazendo esse procedimento para todas as produções, temos

$$
O(nn(k - 1)) = O(n^{2}k)
$$