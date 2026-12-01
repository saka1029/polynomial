package saka1029.polynomial;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Functions {

    private Functions() {}

    public static class PolException extends RuntimeException {
        public PolException(String format, Object... args) {
            super(format.formatted(args));
        }
        public PolException(Throwable t) {
            super(t);
        }
    }

    public static class Var {
        final String var;
        final long power;

        Var(String var, long power) {
            if (power <= 0)
                throw new PolException("power must be > 0 but '%d'", power);
            this.var = var;
            this.power = power;
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof Var v
                && v.var.equals(var)
                && v.power == power;
        }

        @Override
        public int hashCode() {
            return Objects.hash(var, power);
        }

        @Override
        public String toString() {
            return "var(%s, %d)".formatted(var, power);
        }
    }

    public static Var var(String var, long power) {
        return new Var(var, power);
    }

    public static Var var(String var) {
        return new Var(var, 1L);
    }

    public static class Vars {
        final Map<String, Long> vars;

        Vars(Var... vars) {
            Map<String, Long> map = new LinkedHashMap<>();
            for (Var v : vars)
                map.compute(v.var, (x, y) -> y == null ? v.power : y + v.power);
            this.vars = map;
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof Vars v
                && v.vars.equals(vars);
        }

        @Override
        public int hashCode() {
            return Objects.hash(vars);
        }

        @Override
        public String toString() {
            return "vars(%s)".formatted(vars);
        }
    }

    public static Vars vars(Var... vars) {
        return new Vars(vars);
    }

    public static class Term {
        final Map<String, Long> vars;
        final long coef;

        Term(Map<String, Long> vars, long coef) {
            Objects.requireNonNull(vars, "vars");
            this.vars = vars;
            this.coef = coef;
        }

        Term(Vars vars, long coef) {
            this(vars.vars, coef);
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof Term t
                && t.vars.equals(vars)
                && t.coef == coef;
        }

        @Override
        public int hashCode() {
            return Objects.hash(vars, coef);
        }

        @Override
        public String toString() {
            return "term(%s, %d)".formatted(vars, coef);
        }
    }

    public static Term term(Vars vars, long coef) {
        return new Term(vars, coef);
    }

    public static Term term(Vars vars) {
        return new Term(vars, 1L);
    }

    public static Term term(long coef) {
        return new Term(vars(), coef);
    }

    public static Term mult(Term left, Term right) {
        long ncoef = left.coef * right.coef;
        if (ncoef == 0)
            return term(0);
        Map<String, Long> nvars = new LinkedHashMap<>();
        for (var e : left.vars.entrySet())
            nvars.compute(e.getKey(), (k, v) -> v == null ? e.getValue() : v + e.getValue());
        for (var e : right.vars.entrySet())
            nvars.compute(e.getKey(), (k, v) -> v == null ? e.getValue() : v + e.getValue());
        return new Term(nvars, ncoef);
    }

    public static class Pol {
        final Map<Map<String, Long>, Long> terms;

        static void add(Map<Map<String, Long>, Long> map, Term term) {
            Objects.requireNonNull(term.vars, "term.vars");
            long coef = term.coef;
            Long old = map.get(term.vars);
            if (old != null)
                coef += old;
            if (coef != 0L)
                map.put(term.vars, coef);
            else
                map.remove(term.vars);
        }

        Pol(Term... terms) {
            Map<Map<String, Long>, Long> map = new LinkedHashMap<>();
            for (Term t : terms)
                add(map, t);
            this.terms = map;
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof Pol p
                && p.terms.equals(terms);
        }

        @Override
        public int hashCode() {
            return Objects.hash(terms);
        }

        @Override
        public String toString() {
            return "pol(%s)".formatted(terms);
        }
    }

    public static Pol pol(Term... terms) {
        return new Pol(terms);
    }

    public static Pol mult(Pol left, Pol right) {
        List<Term> terms = new ArrayList<>();
        for (var leftEntry : left.terms.entrySet()) {
            Term leftTerm = new Term(leftEntry.getKey(), leftEntry.getValue());
            for (var rightEntry : right.terms.entrySet()) {
                Term rightTerm = new Term(rightEntry.getKey(), rightEntry.getValue());
                terms.add(mult(leftTerm, rightTerm));
            }
        }
        return pol(terms.toArray(Term[]::new));
    }

    public static Pol pow(Pol pol, long power) {
        if (power < 0L)
            throw new PolException("power must be >= 0 but '%d", power);
        Pol m = pol(term(1));
        for (long i = 0; i < power; ++i)
            m = mult(m, pol);
        return m;
    }
}
