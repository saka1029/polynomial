package saka1029.polynomial;

import java.util.LinkedHashMap;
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

        static void add(Map<String, Long> map, Var var) {
            Objects.requireNonNull(var, "var");
            map.compute(var.var, (x, y) -> y == null ? var.power : y + var.power);
        }

        Vars(Var... vars) {
            Map<String, Long> map = new LinkedHashMap<>();
            for (Var v : vars)
                add(map, v);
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

        Term(Vars vars, long coef) {
            Objects.requireNonNull(vars, "vars");
            this.vars = vars.vars;
            this.coef = coef;
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof Term t
                && t.vars.equals(vars)
                && t.coef == coef;
        }

        @Override
        public String toString() {
            return "term(%s, %d)".formatted(vars, coef);
        }
    }

    public static Term term(Vars t, long c) {
        return new Term(t, c);
    }

    public static Term term(Vars t) {
        return new Term(t, 1L);
    }

    public static Term term(long c) {
        return new Term(vars(), c);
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

}
