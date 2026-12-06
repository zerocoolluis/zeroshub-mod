package de.zero.zeroshub.tools;

import de.zero.zeroshub.ui.Glass;
import de.zero.zeroshub.ui.Tool;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CalcTool extends Tool {
    private static final String[][] KEYS = {
            {"C", "DEL", "(", ")"},
            {"7", "8", "9", "/"},
            {"4", "5", "6", "*"},
            {"1", "2", "3", "-"},
            {"0", ".", "^", "+"}
    };
    private String expr = "";
    private boolean fresh;
    private final List<String> hist = new ArrayList<>();

    @Override public String id() { return "calc"; }

    @Override public String title() { return "Rechner"; }

    @Override protected Item icon() { return Items.COMPARATOR; }

    @Override
    protected void render(DrawContext c, int mx, int my) {
        int kw = 40, kh = 22, g = 4;
        int pad = 4 * kw + 3 * g;

        Glass.card(c, x, y, pad, 30, false);
        String prev = expr.isEmpty() ? null : compute(expr);
        if (prev != null && !prev.equals(expr)) {
            String p = "= " + prev;
            label(c, p, x + pad - 6 - tr.getWidth(p), y + 4, Glass.MUTED);
        }
        String shown = expr.isEmpty() ? "0" : expr;
        while (tr.getWidth(shown) > pad - 12 && shown.length() > 1) shown = shown.substring(1);
        label(c, shown, x + pad - 6 - tr.getWidth(shown), y + 16, Glass.TEXT);

        for (int r = 0; r < KEYS.length; r++) {
            for (int k = 0; k < 4; k++) {
                String key = KEYS[r][k];
                                btn(c, x + k * (kw + g), y + 34 + r * (kh + g), kw, kh, key, false, mx, my, () -> press(key));
            }
        }
        int ry = y + 34 + KEYS.length * (kh + g);
        btn(c, x, ry, 2 * kw + g, kh, "Ans", false, mx, my, () -> press("ANS"));
        btn(c, x + 2 * (kw + g), ry, 2 * kw + g, kh, "=", true, mx, my, this::evaluate);

        int hx = x + pad + 12, hw = w - pad - 12;
        label(c, "Verlauf", hx, y + 2, Glass.MUTED);
        btn(c, hx + hw - 46, y - 2, 46, 14, "Leeren", false, mx, my, hist::clear);
        for (int i = 0; i < hist.size() && i < 12; i++) {
            String line = hist.get(i);
            int ly = y + 18 + i * 14;
            boolean hv = Glass.in(mx, my, hx, ly - 2, hw, 13);
            if (hv) c.fill(hx, ly - 2, hx + hw, ly + 11, 0x20FFFFFF);
            label(c, tr.trimToWidth(line, hw - 4), hx + 2, ly, Glass.TEXT);
            final String res = line.substring(line.lastIndexOf("= ") + 2);
            hit(hx, ly - 2, hw, 13, () -> {
                expr = res;
                fresh = true;
            });
        }
        if (hist.isEmpty()) label(c, "Noch nichts berechnet.", hx, y + 20, Glass.MUTED);
        label(c, "Tastatur funktioniert auch. Enter = berechnen.", hx, y + h - 12, Glass.MUTED);
    }

    private void press(String k) {
        switch (k) {
            case "C" -> expr = "";
            case "DEL" -> { if (!expr.isEmpty()) expr = expr.substring(0, expr.length() - 1); }
            case "ANS" -> { if (!hist.isEmpty()) { expr += hist.get(0).substring(hist.get(0).lastIndexOf("= ") + 2); } }
            default -> {
                if (fresh && !"/*-+^".contains(k)) expr = "";
                expr += k;
            }
        }
        fresh = false;
    }

    private void evaluate() {
        if (expr.isEmpty()) return;
        String r = compute(expr);
        if (r == null) return;
        hist.add(0, expr + " = " + r);
        while (hist.size() > 12) hist.remove(hist.size() - 1);
        expr = r;
        fresh = true;
    }

    @Override
    protected boolean onChar(char ch) {
        if ("0123456789+-*/().^".indexOf(ch) >= 0) { press(String.valueOf(ch)); return true; }
        if (ch == 'x' || ch == 'X') { press("*"); return true; }
        if (ch == ',') { press("."); return true; }
        return false;
    }

    @Override
    protected boolean onKey(int key, int scan, int mod) {
        if (key == 257 || key == 335) { evaluate(); return true; }
        if (key == 259) { press("DEL"); return true; }
        return false;
    }

    private static String compute(String e) {
        try {
            double v = new P(e).parse();
            if (Double.isNaN(v) || Double.isInfinite(v)) return null;
            if (Math.abs(v) >= 1e15) return String.format(Locale.ROOT, "%.4e", v);
            return new BigDecimal(v).setScale(8, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
        } catch (Exception ex) {
            return null;
        }
    }

    private static final class P {
        private final String s;
        private int i;

        P(String s) { this.s = s.replace(" ", ""); }

        double parse() {
            double v = expr();
            if (i < s.length()) throw new IllegalStateException();
            return v;
        }

        private boolean peek(char c) { return i < s.length() && s.charAt(i) == c; }

        private double expr() {
            double v = term();
            while (true) {
                if (peek('+')) { i++; v += term(); }
                else if (peek('-')) { i++; v -= term(); }
                else return v;
            }
        }

        private double term() {
            double v = unary();
            while (true) {
                if (peek('*')) { i++; v *= unary(); }
                else if (peek('/')) { i++; v /= unary(); }
                else return v;
            }
        }

        private double unary() {
            if (peek('-')) { i++; return -unary(); }
            if (peek('+')) { i++; return unary(); }
            return pow();
        }

        private double pow() {
            double b = prim();
            if (peek('^')) { i++; return Math.pow(b, unary()); }
            return b;
        }

        private double prim() {
            if (peek('(')) {
                i++;
                double v = expr();
                if (!peek(')')) throw new IllegalStateException();
                i++;
                return v;
            }
            int st = i;
            while (i < s.length() && (Character.isDigit(s.charAt(i)) || s.charAt(i) == '.')) i++;
            if (st == i) throw new IllegalStateException();
            return Double.parseDouble(s.substring(st, i));
        }
    }
}
