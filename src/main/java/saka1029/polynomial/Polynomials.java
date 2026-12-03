package saka1029.polynomial;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class Polynomials {

    private Polynomials() {}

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

        public String toBinaryString() {
            return var + (power == 1L ? "" : "^" + power);
        }

        public String toSuperBinaryString() {
            return var + (power == 1L ? "" : superscript(power));
        }
    }

    public static Var var(String var, long power) {
        return new Var(var, power);
    }

    public static Var var(String var) {
        return new Var(var, 1L);
    }

    static String toBinaryString(Map<String, Long> vars, long coef) {
        if (coef == 0L)
            return "+0";
        if (vars.size() == 0)
            return "%+d".formatted(coef);
        StringBuilder sb = new StringBuilder();
        sb.append(coef == 1L ? "+" : coef == -1L ? "-" : "%+d".formatted(coef));
        for (var e : vars.entrySet()) {
            sb.append(e.getKey());
            if (e.getValue() > 1L)
                sb.append("^").append(e.getValue());
        }
        return sb.toString();
    }

    static String SUPERS = "⁰¹²³⁴⁵⁶⁷⁸⁹"; 
    static String superscript(long n) {
        return Long.toString(n).chars()
            .map(i -> Character.digit(i, 10))
            .mapToObj(i -> SUPERS.substring(i, i + 1))
            .collect(Collectors.joining());
    }

    static String toSuperBinaryString(Map<String, Long> vars, long coef) {
        if (coef == 0L)
            return "+0";
        if (vars.size() == 0)
            return "%+d".formatted(coef);
        StringBuilder sb = new StringBuilder();
        sb.append(coef == 1L ? "+" : coef == -1L ? "-" : "%+d".formatted(coef));
        for (var e : vars.entrySet()) {
            sb.append(e.getKey());
            if (e.getValue() > 1L)
                sb.append(superscript(e.getValue()));
        }
        return sb.toString();
    }

    public static class Term {
        final long coef;
        final Map<String, Long> vars;

        Term(long coef, Map<String, Long> vars) {
            this.coef = coef;
            this.vars = vars;
        }

        static Map<String, Long> vars(Var... vars) {
            Map<String, Long> map = new LinkedHashMap<>();
            for (Var v : vars)
                map.compute(v.var, (x, y) -> y == null ? v.power : y + v.power);
            return map;
        }

        Term(long coef, Var... vars) {
            this(coef, vars(vars));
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
            return "term(%d, %s)".formatted(coef, vars);
        }

        public String toBinaryString() {
            return Polynomials.toBinaryString(vars, coef);
        }

        public String toSuperBinaryString() {
            return Polynomials.toSuperBinaryString(vars, coef);
        }
    }

    public static Term term(long coef, Var... vars) {
        return new Term(coef, vars);
    }

    public static Term term(Var... vars) {
        return new Term(1L, vars);
    }

    public static Term mult(Term left, Term right) {
        long ncoef = left.coef * right.coef;
        if (ncoef == 0)
            return term(0);
        Map<String, Long> nvars = new LinkedHashMap<>(left.vars);
        for (var e : right.vars.entrySet())
            nvars.compute(e.getKey(), (k, v) -> v == null ? e.getValue() : v + e.getValue());
        return new Term(ncoef, nvars);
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

        public String toBinaryString() {
            StringBuilder sb = new StringBuilder();
            for (var e : terms.entrySet())
                sb.append(Polynomials.toBinaryString(e.getKey(), e.getValue()));
            return sb.toString();
        }

        public String toSuperBinaryString() {
            StringBuilder sb = new StringBuilder();
            for (var e : terms.entrySet())
                sb.append(Polynomials.toSuperBinaryString(e.getKey(), e.getValue()));
            return sb.toString();
        }
    }

    public static Pol pol(Term... terms) {
        return new Pol(terms);
    }

    public static Pol mult(Pol... pols) {
        int size = pols.length;
        if (size == 0)
            return pol();
        List<Term> elements = new ArrayList<>();
        new Object() {
            Term[] terms = new Term[size];

            void process(int i) {
                if (i >= size)
                    elements.add(terms[size - 1]);
                else
                    for (var e : pols[i].terms.entrySet()) {
                        Term t = new Term(e.getValue(), e.getKey());
                        terms[i] = i == 0 ? t : mult(terms[i - 1], t);
                        process(i + 1);
                    }
            }
        }.process(0);
        return pol(elements.toArray(Term[]::new));
    }

    public static Pol pow(Pol pol, long power) {
        if (power < 0L)
            throw new PolException("power must be >= 0 but '%d'", power);
        Pol m = pol(term(1));
        for (long i = 0; i < power; ++i)
            m = mult(m, pol);
        return m;
    }

    public static class Parser {
        final int[] input;
        int index = 0, ch;

        Parser(String input) {
            this.input = input.codePoints().toArray();
            get();
        }

        int get() {
            return ch = index < input.length ? input[index++] : -1;
        }

        void spaces() {
            while (Character.isWhitespace(ch))
                get();
        }

        boolean eat(int expect) {
            spaces();
            if (ch == expect) {
                get();
                return true;
            }
            return false;
        }

        static boolean isDigit(int ch) {
            return ch >= '0' && ch <= '9';
        }

        static boolean isVariable(int ch) {
            return Character.isLetter(ch);
        }

        long digits() {
            long d = 0;
            while (isDigit(ch)) {
                d = d * 10L + Character.digit(ch, 10);
                get();
            }
            return d;
        }

        long parsePower() {
            if (eat('^')) {
                spaces();
                if (!isDigit(ch))
                    throw new PolException("digit expected after '^' but '%s'",
                        Character.toString(ch));
                return digits();
            }
            return 1L;
        }

        Term parsePrimary(Term term) {
            spaces();
            if (isVariable(ch)) {
                String v = Character.toString(ch);
                get();      // skip variable;
                return mult(term, term(var(v, parsePower())));
            } else if (isDigit(ch)) {
                long n = digits();
                return mult(term, term((long)Math.pow(n, parsePower())));
            } else
                throw new PolException("unexpected char '%s'",
                    Character.toString(ch));
        }

        Term parseTerm(long sign) {
            Term term = term(sign);
            term = parsePrimary(term);
            while (true)
                if (eat('*') || isDigit(ch) || isVariable(ch))
                    term = parsePrimary(term);
                else
                    break;
            return term;
        }

        Pol parsePol() {
            List<Term> terms = new ArrayList<>();
            long sign = eat('-') ? -1L : eat('+') ? 1L : 1L;
            terms.add(parseTerm(sign));
            while (true)
                if (eat('+'))
                    terms.add(parseTerm(1L));
                else if (eat('-'))
                    terms.add(parseTerm(-1L));
                else
                    break;
            // eat('+')で末尾の空白は消費されている。
            if (ch != -1)
                throw new PolException("extra string '%s'",
                    new String(input, index - 1, input.length - index + 1));
            return pol(terms.toArray(Term[]::new));
        }
    }

    public static Pol pol(String input) {
        return new Parser(input).parsePol();
    }
}
