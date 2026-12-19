import javax.tools.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

/**
 * Statik denetim: Paper/Minecraft/Fabric jar'ları OLMADAN modülleri derlemeyi dener ve yalnızca BEKLENMEYEN hataları gösterir.
 * Harici sınıf eksiklikleri ("paket yok", "sembol yok") beklenen kabul edilir. Sözdizimi hatası olursa javac tüm
 * hataları yalnızca onları gösterir; bu yüzden önce hiç "DİĞER HATALAR" olmadığından emin ol.
 * NOT: Eksik üst sınıflar yüzünden çıkan "method does not override" (@Override) hataları da beklenendir.
 *
 * Kullanım:  java tools/Check.java <ad> <klasör[!Dosya.java!Dosya2.java]>...
 * Örnek:     java tools/Check.java paper common/src/main paper/src/main
 */
public class Check {
    public static void main(String[] a) throws Exception {
        String name = a[0];
        List<String> files = new ArrayList<>();
        for (int i = 1; i < a.length; i++) {
            String d = a[i];
            List<String> ex = new ArrayList<>();
            if (d.contains("!")) {
                String[] pr = d.split("!");
                d = pr[0];
                ex.addAll(Arrays.asList(pr).subList(1, pr.length));
            }
            try (Stream<Path> s = Files.walk(Path.of(d))) {
                for (Path p : s.filter(x -> x.toString().endsWith(".java")).toList()) {
                    if (!ex.contains(p.getFileName().toString())) files.add(p.toString());
                }
            }
        }
        Path out = Files.createTempDirectory("tnt-check-" + name);
        StringWriter log = new StringWriter();
        List<String> args = new ArrayList<>(List.of("-proc:none", "-Xmaxerrs", "20000", "-d", out.toString(), "-encoding", "UTF-8"));
        args.addAll(files);
        ToolProvider.getSystemJavaCompiler().run(null, null, new PrintStream(new OutputStream() {
            public void write(int b) { log.write(b); }
        }), args.toArray(new String[0]));
        String[] lines = log.toString().split("\n");
        Map<String, Integer> kinds = new TreeMap<>();
        List<String> other = new ArrayList<>();
        for (int i = 0; i < lines.length; i++) {
            if (!lines[i].contains("error:")) continue;
            String msg = lines[i].substring(lines[i].indexOf("error:") + 7);
            if (msg.startsWith("package ") && msg.contains("does not exist")) { kinds.merge("paket yok", 1, Integer::sum); continue; }
            if (msg.startsWith("cannot find symbol")) { kinds.merge("sembol yok (harici sınıf)", 1, Integer::sum); continue; }
            other.add(lines[i] + (i + 1 < lines.length ? "\n    " + lines[i + 1].trim() : ""));
        }
        System.out.println("=== " + name + " (" + files.size() + " dosya) === beklenen: " + kinds);
        System.out.println("DİĞER HATALAR: " + other.size());
        other.stream().limit(40).forEach(System.out::println);
    }
}
