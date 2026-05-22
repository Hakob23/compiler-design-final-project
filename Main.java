import java.nio.file.Files;
import java.nio.file.Path;

public class Main {

    private static void runCmd(String... cmd) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.inheritIO();
        Process p = pb.start();
        int code = p.waitFor();
        if (code != 0) {
            throw new RuntimeException("Command failed: " + String.join(" ", cmd));
        }
    }

    private static String baseName(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot <= 0) return fileName;
        return fileName.substring(0, dot);
    }

    public static void main(String[] args) {
        try {
            if (args.length != 1) {
                System.err.println("Usage: java Main source.src");
                System.exit(1);
            }

            Path src = Path.of(args[0]).toAbsolutePath().normalize();
            if (!Files.isRegularFile(src) || !Files.isReadable(src)) {
                throw new RuntimeException("Cannot read file: " + src);
            }

            String input = Files.readString(src);

            Scanner scanner = new Scanner(input);
            Parser parser = new Parser(scanner);
            Parser.ProgramNode prog = parser.parseProgram();

            CodeGenerator gen = new CodeGenerator();
            String asm = gen.generate(prog);

            String base = baseName(src.getFileName().toString());
            Path dir = src.getParent();
            if (dir == null) dir = Path.of(".").toAbsolutePath();

            Path sPath   = dir.resolve(base + ".s");
            Path oPath   = dir.resolve(base + ".o");
            Path exePath = dir.resolve(base);

            Files.writeString(sPath, asm);

            runCmd("as", sPath.toString(), "-o", oPath.toString());
            runCmd("ld", oPath.toString(), "-o", exePath.toString());

            System.out.println("Generated: " + sPath);
            System.out.println("Generated: " + oPath);
            System.out.println("Generated: " + exePath);
        } catch (Exception e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }
}
