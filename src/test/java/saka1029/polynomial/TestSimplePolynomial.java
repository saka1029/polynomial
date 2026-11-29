package saka1029.polynomial;

import static org.junit.Assert.assertEquals;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import org.junit.Test;

public class TestSimplePolynomial {

    static class KV<K, V> {
        public final K k;
        public final V v;

        KV(K k, V v) {
            this.k = k;
            this.v = v;
        }
    }

    static class Term extends KV<Map<String, Long>, Long> {
        Term(Map<String, Long> t, long c) {
            Objects.requireNonNull(t, "t");
            super(t, c);
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof Term p
                && p.k.equals(k)
                && p.v.equals(v);
        }

        @Override
        public int hashCode() {
            return Objects.hash(k, v);
        }

        @Override
        public String toString() {
            return "Term(%s, %s)".formatted(k, v);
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
        Objects.requireNonNull(term.k, "v");
        long coef = term.v;
        Long old = map.get(term.k);
        if (old != null)
            coef += old;
        if (coef != 0L)
            map.put(term.k, coef);
        else
            map.remove(term.k);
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

    static class Var extends KV<String, Long> {
        Var(String v, long p) {
            if (p < 1)
                throw new IndexOutOfBoundsException("p");
            super(v, p);
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof Var p
                && p.k.equals(k)
                && p.v.equals(v);
        }

        @Override
        public int hashCode() {
            return Objects.hash(k, v);
        }

        @Override
        public String toString() {
            return "Var(%s, %s)".formatted(k, v);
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
        map.compute(var.k, (x, y) -> y == null ? var.v : y + var.v);
    }

    public static Map<String, Long> vars(Var... vars) {
        Map<String, Long> map = new LinkedHashMap<>();
        for (Var v : vars)
            add(map, v);
        return map;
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
}
