import javax.tools.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

/**
 * Bağımlılıksız derleme yardımcısı (yalnızca JDK'nın jdk.compiler modülü gerekir; `javac` komutu olmasa da çalışır).
 * Kullanım:  java tools/Compile.java <çıktı-klasörü> <kaynak-klasörü>...
 * Örnek:     java tools/Compile.java /tmp/out common/src && java -cp /tmp/out dev.tntoptimizer.core.SelfTest
 */
public class Compile {
    public static void main(String[] a) throws Exception {
        Path out = Path.of(a[0]);
        Files.createDirectories(out);
        List<String> args = new ArrayList<>(List.of("-d", out.toString(), "-encoding", "UTF-8"));
        for (int i = 1; i < a.length; i++) {
            try (Stream<Path> s = Files.walk(Path.of(a[i]))) {
                s.filter(p -> p.toString().endsWith(".java")).forEach(p -> args.add(p.toString()));
            }
        }
        System.exit(ToolProvider.getSystemJavaCompiler().run(null, null, null, args.toArray(new String[0])));
    }
}
