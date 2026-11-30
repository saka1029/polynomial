# simple polynomial

## interface

```
Map<Map<String, Long>, Long>    pol(Term... terms)
Term                                term(Map<String, Long> t, long c)
Term                                term(Map<String, Long> t)
Term                                term(long c)
Map<String, Long>                       vars(Var... vars)
Var                                         var(String v, long p)
Var                                         var(String v)
```

## classes

### Pol(Map<Map<String, Long>, Long> terms)
### Term(Map<String, Long> vars, long coef)
### Vars(Map<String, Long> vars)
### Var(String var, long power)
