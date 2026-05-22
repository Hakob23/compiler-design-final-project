enum TokenType {
    KW_INT,
    IDENTIFIER,
    NUMBER,

    ASSIGN,    // = or :=
    PLUS,      // +
    MINUS,     // -
    STAR,      // *
    SLASH,     // /
    LPAREN,    // (
    RPAREN,    // )
    COMMA,     // ,
    SEMICOLON, // ;

    EOF,
    INVALID
}

class Token {
    final TokenType type;
    final String value;

    Token(TokenType type, String value) {
        this.type = type;
        this.value = value;
    }

    @Override
    public String toString() {
        return type + "('" + value + "')";
    }
}

public class Scanner {
    private final String input;
    private int pos = 0;

    public Scanner(String input) {
        this.input = input;
    }

    private char current() {
        if (pos >= input.length()) return '\0';
        return input.charAt(pos);
    }

    private char peek() {
        if (pos + 1 >= input.length()) return '\0';
        return input.charAt(pos + 1);
    }

    private char next() {
        if (pos >= input.length()) return '\0';
        return input.charAt(pos++);
    }

    private void skipWhitespace() {
        while (true) {
            char c = current();
            if (c == ' ' || c == '\n' || c == '\t' || c == '\r') {
                next();
                continue;
            }
            break;
        }
    }

    private boolean isLetter(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_';
    }

    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    public Token getToken() {
        skipWhitespace();

        char c = current();
        if (c == '\0') return new Token(TokenType.EOF, "");

        // identifier / keyword
        if (isLetter(c)) {
            StringBuilder sb = new StringBuilder();
            while (isLetter(current()) || isDigit(current())) {
                sb.append(next());
            }
            String lex = sb.toString();
            if (lex.equals("int")) return new Token(TokenType.KW_INT, lex);
            return new Token(TokenType.IDENTIFIER, lex);
        }

        // number
        if (isDigit(c)) {
            StringBuilder sb = new StringBuilder();
            while (isDigit(current())) sb.append(next());
            return new Token(TokenType.NUMBER, sb.toString());
        }

        // := or =
        if (c == ':') {
            if (peek() == '=') {
                next();
                next();
                return new Token(TokenType.ASSIGN, ":=");
            }
            throw new RuntimeException("unexpected ':' (did you mean ':=' ?)");
        }

        // single-character symbols
        if (c == '+') { next(); return new Token(TokenType.PLUS, "+"); }
        if (c == '-') { next(); return new Token(TokenType.MINUS, "-"); }
        if (c == '*') { next(); return new Token(TokenType.STAR, "*"); }
        if (c == '/') { next(); return new Token(TokenType.SLASH, "/"); }
        if (c == '(') { next(); return new Token(TokenType.LPAREN, "("); }
        if (c == ')') { next(); return new Token(TokenType.RPAREN, ")"); }
        if (c == ',') { next(); return new Token(TokenType.COMMA, ","); }
        if (c == ';') { next(); return new Token(TokenType.SEMICOLON, ";"); }
        if (c == '=') { next(); return new Token(TokenType.ASSIGN, "="); }

        return new Token(TokenType.INVALID, String.valueOf(next()));
    }
}
