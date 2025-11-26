Variavel := String
Terminal := String

GLC:
 Set<Variavel> V;
 Set<Terminal> Σ;
 Terminal S;
 Set<RegraProducao> P;

 GLC simplificar();

RegraProducao:
 Variavel LHS;
 List<String> RHS;
