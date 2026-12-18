package a2a.demo.sdk;

/**
 * 递归下降四则运算解析器：支持 + - * / %、括号、小数、一元正负号。
 * 与零依赖版 Demo1 中的实现保持一致，便于横向对比。
 */
final class ExpressionParser {

    private final String src;
    private int pos;

    ExpressionParser(String src) {
        this.src = src;
    }

    double parse() {
        double v = expression();
        skipWs();
        if (pos < src.length()) {
            throw new IllegalArgumentException("无法解析的字符: " + src.substring(pos));
        }
        return v;
    }

    private double expression() {
        double v = term();
        while (peek('+') || peek('-')) {
            char op = src.charAt(pos++);
            double r = term();
            v = op == '+' ? v + r : v - r;
        }
        return v;
    }

    private double term() {
        double v = factor();
        while (peek('*') || peek('/') || peek('%')) {
            char op = src.charAt(pos++);
            double r = factor();
            if (op == '*') {
                v *= r;
            } else if (op == '/') {
                if (r == 0) throw new ArithmeticException("除数不能为 0");
                v /= r;
            } else {
                if (r == 0) throw new ArithmeticException("模数不能为 0");
                v %= r;
            }
        }
        return v;
    }

    private double factor() {
        skipWs();
        if (peek('+')) { pos++; return factor(); }
        if (peek('-')) { pos++; return -factor(); }
        if (peek('(')) {
            pos++;
            double v = expression();
            expect(')');
            return v;
        }
        return number();
    }

    private double number() {
        skipWs();
        int start = pos;
        while (pos < src.length()
                && (Character.isDigit(src.charAt(pos)) || src.charAt(pos) == '.')) {
            pos++;
        }
        if (start == pos) throw new IllegalArgumentException("缺少数字");
        return Double.parseDouble(src.substring(start, pos));
    }

    private void skipWs() {
        while (pos < src.length() && Character.isWhitespace(src.charAt(pos))) pos++;
    }

    private boolean peek(char c) {
        skipWs();
        return pos < src.length() && src.charAt(pos) == c;
    }

    private void expect(char c) {
        if (!peek(c)) throw new IllegalArgumentException("缺少 '" + c + "'");
        pos++;
    }
}
