public class Parser {
    private static final int MAX_VARS  = 256;
    private static final int MAX_STMTS = 4096;

    public static final int STMT_DECL   = 1;
    public static final int STMT_ASSIGN = 2;

    public static final int EXPR_NUMBER = 1;
    public static final int EXPR_IDENT  = 2;
    public static final int EXPR_BINOP  = 3;
    public static final int EXPR_NEG    = 4;

    public static class Expr {
        public int kind;
        public String value;    // EXPR_NUMBER (digit string), EXPR_IDENT (name)
        public String op;       // EXPR_BINOP: + - * /
        public Expr left;       // EXPR_BINOP, EXPR_NEG
        public Expr right;      // EXPR_BINOP
    }

    public static class Statement {
        public int kind;
        public String[] names = new String[MAX_VARS]; // STMT_DECL
        public int nameCount = 0;
        public String lhs;      // STMT_ASSIGN
        public Expr rhs;        // STMT_ASSIGN
    }

    public static class ProgramNode {
        public String[] varNames = new String[MAX_VARS];
        public int varCount = 0;

        public Statement[] statements = new Statement[MAX_STMTS];
        public int stmtCount = 0;

        public String lastAssigned;
        public boolean hadAssignment = false;
    }

    private final Scanner scanner;
    private Token cur;
    private final ProgramNode prog = new ProgramNode();

    public Parser(Scanner scanner) {
        this.scanner = scanner;
        this.cur = scanner.getToken();
    }

    public ProgramNode parseProgram() {
        while (cur.type != TokenType.EOF) {
            if (cur.type == TokenType.KW_INT) parseDeclaration();
            else if (cur.type == TokenType.IDENTIFIER) parseAssignment();
            else throw err("expected declaration or assignment");
        }
        return prog;
    }

    private void parseDeclaration() {
        expect(TokenType.KW_INT, "'int'");

        Statement s = new Statement();
        s.kind = STMT_DECL;

        s.names[s.nameCount++] = expectIdentifierAndDeclare();
        while (cur.type == TokenType.COMMA) {
            next();
            s.names[s.nameCount++] = expectIdentifierAndDeclare();
        }
        expect(TokenType.SEMICOLON, "';'");
        addStatement(s);
    }

    private String expectIdentifierAndDeclare() {
        if (cur.type != TokenType.IDENTIFIER) throw err("expected identifier");
        String name = cur.value;
        declareVariable(name);
        next();
        return name;
    }

    private void parseAssignment() {
        if (findVariable(cur.value) < 0) throw err("undeclared identifier: " + cur.value);

        Statement s = new Statement();
        s.kind = STMT_ASSIGN;
        s.lhs = cur.value;
        next();

        expect(TokenType.ASSIGN, "'=' or ':='");
        s.rhs = parseExpression();
        expect(TokenType.SEMICOLON, "';'");

        prog.lastAssigned = s.lhs;
        prog.hadAssignment = true;
        addStatement(s);
    }

    private Expr parseExpression() {
        Expr left = parseTerm();
        while (cur.type == TokenType.PLUS || cur.type == TokenType.MINUS) {
            String op = cur.value;
            next();
            Expr right = parseTerm();
            Expr bin = new Expr();
            bin.kind = EXPR_BINOP;
            bin.op = op;
            bin.left = left;
            bin.right = right;
            left = bin;
        }
        return left;
    }

    private Expr parseTerm() {
        Expr left = parseFactor();
        while (cur.type == TokenType.STAR || cur.type == TokenType.SLASH) {
            String op = cur.value;
            next();
            Expr right = parseFactor();
            Expr bin = new Expr();
            bin.kind = EXPR_BINOP;
            bin.op = op;
            bin.left = left;
            bin.right = right;
            left = bin;
        }
        return left;
    }

    private Expr parseFactor() {
        if (cur.type == TokenType.MINUS) {
            next();
            Expr e = new Expr();
            e.kind = EXPR_NEG;
            e.left = parseFactor();
            return e;
        }
        if (cur.type == TokenType.LPAREN) {
            next();
            Expr e = parseExpression();
            expect(TokenType.RPAREN, "')'");
            return e;
        }
        if (cur.type == TokenType.NUMBER) {
            Expr e = new Expr();
            e.kind = EXPR_NUMBER;
            e.value = cur.value;
            next();
            return e;
        }
        if (cur.type == TokenType.IDENTIFIER) {
            if (findVariable(cur.value) < 0) throw err("undeclared identifier: " + cur.value);
            Expr e = new Expr();
            e.kind = EXPR_IDENT;
            e.value = cur.value;
            next();
            return e;
        }
        throw err("expected number, identifier, '(' or '-'");
    }

    private void declareVariable(String name) {
        if (findVariable(name) >= 0) throw err("redeclaration: " + name);
        if (prog.varCount >= MAX_VARS) throw err("too many variables");
        prog.varNames[prog.varCount++] = name;
    }

    private int findVariable(String name) {
        for (int i = 0; i < prog.varCount; i++) {
            if (prog.varNames[i].equals(name)) return i;
        }
        return -1;
    }

    private void addStatement(Statement s) {
        if (prog.stmtCount >= MAX_STMTS) throw err("too many statements");
        prog.statements[prog.stmtCount++] = s;
    }

    private void next() {
        cur = scanner.getToken();
    }

    private void expect(TokenType t, String what) {
        if (cur.type != t) throw err("expected " + what);
        next();
    }

    private RuntimeException err(String msg) {
        return new RuntimeException("Parse error: " + msg);
    }
}
