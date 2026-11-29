package saka1029.polynomial;

import static org.junit.Assert.assertEquals;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import org.junit.Test;

public class TestSimplePolynomial {

    static class Term {

        final Map<String, Long> vars;
        final long coef;

        Term(Map<String, Long> vars, long coef) {
            Objects.requireNonNull(vars, "vars");
            this.vars = vars;
            this.coef = coef;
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
            return "Term(%s, %s)".formatted(vars, coef);
        }
    }

    public static Term term(Map<String, Long> t, long c) {
        return new Term(t, c);
    }

    public static Term term(Map<String, Long> t) {
        return new Term(t, 1L);
    }

    public static Term term(long c) {
        return new Term(vars(), c);
    }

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

    public static Map<Map<String, Long>, Long> pol(Term... terms) {
        Map<Map<String, Long>, Long> map = new LinkedHashMap<>();
        for (Term t : terms)
            add(map, t);
        return map;
    }

    public static String string(Map<Map<String, Long>, Long> pol) {
        if (pol.isEmpty())
            return "+0";
        StringBuilder sb = new StringBuilder();
        for (var e : pol.entrySet()) {
            Map<String, Long> vars = e.getKey();
            long coef = e.getValue();
            if (coef == 0L)
                sb.append("+0");
            else if (vars.size() == 0)
                sb.append("%+d".formatted(coef));
            else {
                sb.append(coef == 1L ? "+" : "%+d".formatted(coef));
                for (var v : vars.entrySet()) {
                    sb.append(v.getKey());
                    if (v.getValue() > 1L)
                        sb.append("^").append(v.getValue());
                }
            }
        }
        return sb.toString();
    }

    static class Var {

        final String var;
        final long power;

        Var(String var, long power) {
            if (power < 1)
                throw new IndexOutOfBoundsException("power");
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
            return "Var(%s, %s)".formatted(var, power);
        }
    }

    public static Var var(String v, long p) {
        return new Var(v, p);
    }

    public static Var var(String v) {
        return new Var(v, 1L);
    }

    static void add(Map<String, Long> map, Var var) {
        Objects.requireNonNull(var, "var");
        map.compute(var.var, (x, y) -> y == null ? var.power : y + var.power);
    }

    public static Map<String, Long> vars(Var... vars) {
        Map<String, Long> map = new LinkedHashMap<>();
        for (Var v : vars)
            add(map, v);
        return map;
    }

    public static Term mult(Term left, Term right) {
        long coef = left.coef * right.coef;
        if (coef == 0L)
            return term(0L);
        Map<String, Long> map = new LinkedHashMap<>(left.vars);
        for (var e : right.vars.entrySet())
            map.compute(e.getKey(), (k, v) -> v == null ? e.getValue() : v + e.getValue());
        return term(map, coef);
    }

    @Test
    public void testPol() {
        assertEquals(Map.of(Map.of("x", 2L), 1L, Map.of(), 1L), pol(term(vars(var("x", 2))), term(1)));
        assertEquals(Map.of(Map.of("x", 2L), 1L, Map.of(), 4L), pol(term(vars(var("x", 2))), term(1), term(3)));
        assertEquals(Map.of(Map.of("x", 2L), 3L), pol(term(vars(var("x", 2))), term(vars(var("x", 2)), 2)));
        assertEquals(Map.of(), pol(term(vars(var("x", 2))), term(vars(var("x", 2)), -1)));
    }

    @Test
    public void testString() {
        assertEquals("+x^2+4", string(pol(term(vars(var("x", 2))), term(1), term(3))));
        assertEquals("+3x^2", string(pol(term(vars(var("x", 2))), term(vars(var("x", 2)), 2))));
        assertEquals("-4x^2y^3+2x+3", string(pol(term(vars(var("x", 2), var("y", 3)), -4), term(vars(var("x", 1)), 2), term(3))));
        assertEquals("+0", string(pol(term(vars(var("x", 2))), term(vars(var("x", 2)), -1))));
    }

    @Test
    public void testVars() {
        assertEquals(Map.of("x", 2L), vars(var("x", 2)));
        assertEquals(Map.of("x", 2L, "y", 3L), vars(var("x", 2), var("y", 3)));
        assertEquals(Map.of("x", 6L, "y", 3L), vars(var("x", 2), var("y", 3), var("x", 4)));
        assertEquals(Map.of("x", 5L, "y", 1L), vars(var("x"), var("y"), var("x", 4)));
    }

    @Test
    public void testTermMult() {
        assertEquals(term(vars(var("x", 3), var("y", 2)), 3),
            mult(term(vars(var("x"), var("y", 2)), 3), term(vars(var("x", 2)))));
    }
}
