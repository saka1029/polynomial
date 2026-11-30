package saka1029.polynomial;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static saka1029.polynomial.Functions.*;

public class TestFunctions {

    @Test
    public void testVarToString() {
        assertEquals("var(x, 2)", var("x", 2).toString());
        assertEquals("var(x, 1)", var("x").toString());
    }

    @Test
    public void testVarsToString() {
        assertEquals("vars({x=2, y=3})", vars(var("x", 2), var("y", 3)).toString());
        assertEquals("vars({x=2, y=1})", vars(var("x", 2), var("y")).toString());
        assertEquals("vars({x=7, y=1})", vars(var("x", 2), var("y"), var("x", 5)).toString());
    }

    @Test
    public void testTermToString() {
        assertEquals("term({}, 3)", term(3).toString());
        assertEquals("term({x=1}, 1)", term(vars(var("x"))).toString());
        assertEquals("term({x=1}, 3)", term(vars(var("x")), 3).toString());
        assertEquals("term({x=2, y=3}, 1)", term(vars(var("x", 2), var("y", 3))).toString());
        assertEquals("term({x=2, y=3}, 3)", term(vars(var("x", 2), var("y", 3)), 3).toString());
    }

    @Test
    public void testPolToString() {
        assertEquals("pol({{}=3})", pol(term(3)).toString());
        assertEquals("pol({{x=2}=1})", pol(term(vars(var("x", 2)))).toString());
        assertEquals("pol({{x=2}=3})", pol(term(vars(var("x", 2)), 3)).toString());
        assertEquals("pol({{x=2, y=3}=9})", pol(term(vars(var("x", 2), var("y", 3)), 9)).toString());
        assertEquals("pol({{x=2, y=3}=9, {}=8})", pol(term(vars(var("x", 2), var("y", 3)), 9), term(8)).toString());
    }
}
