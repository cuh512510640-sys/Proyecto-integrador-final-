import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.util.stream.*;

/**
 * Convierte los documentos Markdown del proyecto a PDF usando Microsoft Edge en modo headless.
 *
 * Uso (desde la raíz del repositorio):
 *     java herramientas/GenerarPdfs.java
 *
 * Cada archivo .md genera un .pdf con el mismo nombre en la misma carpeta.
 * Los README.md y el CHANGELOG no se convierten. También genera Diagrama_CI_CD.pdf desde su SVG.
 */
public class GenerarPdfs {

    static final List<String> CARPETAS = List.of(
            "01_Documentacion_Tecnica", "02_Gestion_CI_CD", "04_Manual_de_Usuario", "07_Colaboracion_Tecnica");

    static final String CSS = """
            @page { size: Letter; margin: 2cm 1.8cm; }
            body { font-family: Arial, Helvetica, sans-serif; font-size: 10.5pt; line-height: 1.45; color: #1a1a1a; }
            h1 { font-size: 20pt; border-bottom: 2px solid #333; padding-bottom: 4px; margin-top: 0; }
            h2 { font-size: 15pt; border-bottom: 1px solid #bbb; padding-bottom: 3px; margin-top: 22px; }
            h3 { font-size: 12.5pt; margin-top: 18px; }
            h4, h5, h6 { font-size: 11pt; }
            h1, h2, h3, h4 { page-break-after: avoid; }
            table { border-collapse: collapse; width: 100%; margin: 10px 0; font-size: 9pt; page-break-inside: auto; }
            tr { page-break-inside: avoid; }
            th, td { border: 1px solid #999; padding: 4px 6px; vertical-align: top; text-align: left; }
            th { background: #e8e8e8; }
            code { font-family: Consolas, 'Courier New', monospace; font-size: 9pt; background: #f2f2f2; padding: 0 3px; }
            pre { background: #f5f5f5; border: 1px solid #ddd; padding: 8px; font-size: 8.5pt; white-space: pre-wrap; page-break-inside: avoid; }
            pre code { background: none; padding: 0; }
            blockquote { border-left: 4px solid #999; margin: 10px 0; padding: 2px 12px; color: #444; background: #fafafa; }
            img { max-width: 100%; page-break-inside: avoid; }
            a { color: #0645ad; text-decoration: none; word-break: break-all; }
            hr { border: none; border-top: 1px solid #bbb; }
            """;

    public static void main(String[] args) throws Exception {
        Path raiz = Paths.get("").toAbsolutePath();
        String edge = buscarEdge();
        List<Path> mds = new ArrayList<>();
        for (String c : CARPETAS) {
            Path d = raiz.resolve(c);
            if (!Files.isDirectory(d)) continue;
            try (Stream<Path> s = Files.walk(d)) {
                s.filter(p -> p.toString().endsWith(".md"))
                 .filter(p -> !p.getFileName().toString().equalsIgnoreCase("README.md"))
                 .filter(p -> !p.getFileName().toString().equalsIgnoreCase("CHANGELOG.md"))
                 .sorted().forEach(mds::add);
            }
        }
        int ok = 0;
        for (Path md : mds) {
            String texto = Files.readString(md, StandardCharsets.UTF_8);
            String titulo = md.getFileName().toString().replace(".md", "");
            String html = envolver(titulo, convertir(texto));
            Path pdf = md.resolveSibling(titulo + ".pdf");
            if (imprimir(edge, md.getParent(), html, pdf)) ok++;
            System.out.println((Files.exists(pdf) ? "[OK] " : "[ERROR] ") + raiz.relativize(pdf));
        }
        // Diagrama CI/CD a PDF a partir de su SVG
        Path svg = raiz.resolve("02_Gestion_CI_CD/Diagrama_CI_CD.svg");
        if (Files.exists(svg)) {
            String html = envolver("Diagrama CI/CD",
                    "<h1>Diagrama del pipeline CI/CD</h1><img src=\"Diagrama_CI_CD.svg\" alt=\"Diagrama CI/CD\""
                    + " style=\"display:block;margin:0 auto;max-height:21.5cm;max-width:100%;width:auto\">");
            Path pdf = svg.resolveSibling("Diagrama_CI_CD.pdf");
            if (imprimir(edge, svg.getParent(), html, pdf)) ok++;
            System.out.println((Files.exists(pdf) ? "[OK] " : "[ERROR] ") + raiz.relativize(pdf));
        }
        System.out.println("PDF generados: " + ok);
    }

    static String buscarEdge() {
        for (String p : List.of(
                "C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe",
                "C:\\Program Files\\Microsoft\\Edge\\Application\\msedge.exe")) {
            if (Files.exists(Paths.get(p))) return p;
        }
        throw new IllegalStateException("No se encontró Microsoft Edge");
    }

    static boolean imprimir(String edge, Path carpeta, String html, Path pdf) throws IOException, InterruptedException {
        Path tmp = carpeta.resolve("_temp_pdf.html");
        Files.writeString(tmp, html, StandardCharsets.UTF_8);
        Path perfil = Files.createTempDirectory("edge-pdf");
        try {
            Files.deleteIfExists(pdf);
            Process p = new ProcessBuilder(edge, "--headless=new", "--disable-gpu", "--no-first-run",
                    "--user-data-dir=" + perfil, "--no-pdf-header-footer",
                    "--print-to-pdf=" + pdf.toAbsolutePath(), tmp.toUri().toString())
                    .redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
            p.waitFor();
            for (int i = 0; i < 50 && !Files.exists(pdf); i++) Thread.sleep(200);
            return Files.exists(pdf);
        } finally {
            Files.deleteIfExists(tmp);
        }
    }

    static String envolver(String titulo, String cuerpo) {
        return "<!DOCTYPE html><html lang=\"es\"><head><meta charset=\"utf-8\"><title>" + esc(titulo)
                + "</title><style>" + CSS + "</style></head><body>" + cuerpo + "</body></html>";
    }

    // ---------------- Markdown -> HTML (subconjunto usado en los documentos) ----------------

    static String convertir(String md) {
        String[] l = md.replace("\r\n", "\n").split("\n", -1);
        StringBuilder out = new StringBuilder();
        int i = 0;
        while (i < l.length) {
            String s = l[i];
            String t = s.trim();
            if (t.isEmpty()) { i++; continue; }
            if (t.startsWith("```")) {
                StringBuilder code = new StringBuilder();
                i++;
                while (i < l.length && !l[i].trim().startsWith("```")) {
                    code.append(esc(l[i])).append('\n');
                    i++;
                }
                i++;
                out.append("<pre><code>").append(code).append("</code></pre>\n");
                continue;
            }
            Matcher h = Pattern.compile("^(#{1,6})\\s+(.*)$").matcher(t);
            if (h.matches()) {
                int n = h.group(1).length();
                out.append("<h").append(n).append('>').append(inline(h.group(2))).append("</h").append(n).append(">\n");
                i++;
                continue;
            }
            if (t.matches("^(-{3,}|\\*{3,}|_{3,})$")) { out.append("<hr>\n"); i++; continue; }
            if (t.startsWith("|") && i + 1 < l.length && l[i + 1].trim().matches("^\\|?\\s*:?-{2,}.*")) {
                List<String> cab = celdas(t);
                i += 2;
                out.append("<table><thead><tr>");
                for (String c : cab) out.append("<th>").append(inline(c)).append("</th>");
                out.append("</tr></thead><tbody>\n");
                while (i < l.length && l[i].trim().startsWith("|")) {
                    out.append("<tr>");
                    for (String c : celdas(l[i].trim())) out.append("<td>").append(inline(c)).append("</td>");
                    out.append("</tr>\n");
                    i++;
                }
                out.append("</tbody></table>\n");
                continue;
            }
            if (t.startsWith(">")) {
                StringBuilder q = new StringBuilder();
                while (i < l.length && l[i].trim().startsWith(">")) {
                    q.append(l[i].trim().replaceFirst("^>\\s?", "")).append('\n');
                    i++;
                }
                out.append("<blockquote>").append(convertir(q.toString())).append("</blockquote>\n");
                continue;
            }
            if (esItem(s)) {
                i = lista(l, i, indent(s), out);
                continue;
            }
            // Párrafo
            StringBuilder p = new StringBuilder();
            while (i < l.length && !l[i].trim().isEmpty() && !inicioBloque(l, i)) {
                String linea = l[i];
                boolean saltoDuro = linea.endsWith("  ");
                p.append(inline(linea.trim())).append(saltoDuro ? "<br>" : " ");
                i++;
            }
            out.append("<p>").append(p.toString().trim()).append("</p>\n");
        }
        return out.toString();
    }

    static boolean inicioBloque(String[] l, int i) {
        String t = l[i].trim();
        return t.startsWith("#") || t.startsWith("```") || t.startsWith(">") || esItem(l[i])
                || (t.startsWith("|") && i + 1 < l.length && l[i + 1].trim().matches("^\\|?\\s*:?-{2,}.*"));
    }

    static final Pattern ITEM = Pattern.compile("^(\\s*)([-*+]|\\d+[.)])\\s+(.*)$");

    static boolean esItem(String s) { return ITEM.matcher(s).matches(); }

    static int indent(String s) {
        int n = 0;
        while (n < s.length() && s.charAt(n) == ' ') n++;
        return n;
    }

    static int lista(String[] l, int i, int base, StringBuilder out) {
        Matcher m0 = ITEM.matcher(l[i]);
        m0.matches();
        boolean ordenada = Character.isDigit(m0.group(2).charAt(0));
        out.append(ordenada ? "<ol>" : "<ul>");
        while (i < l.length) {
            String s = l[i];
            if (s.trim().isEmpty()) {
                // continúa la lista si la siguiente línea es otro elemento del mismo nivel
                if (i + 1 < l.length && esItem(l[i + 1]) && indent(l[i + 1]) >= base) { i++; continue; }
                break;
            }
            Matcher m = ITEM.matcher(s);
            if (m.matches() && indent(s) == base) {
                StringBuilder item = new StringBuilder(inline(m.group(3)));
                i++;
                // líneas de continuación y sublistas
                while (i < l.length && !l[i].trim().isEmpty()) {
                    if (esItem(l[i]) && indent(l[i]) > base) {
                        StringBuilder sub = new StringBuilder();
                        i = lista(l, i, indent(l[i]), sub);
                        item.append(sub);
                    } else if (!esItem(l[i]) && indent(l[i]) > base) {
                        item.append(' ').append(inline(l[i].trim()));
                        i++;
                    } else break;
                }
                out.append("<li>").append(item).append("</li>");
            } else if (m.matches() && indent(s) > base) {
                StringBuilder sub = new StringBuilder();
                i = lista(l, i, indent(s), sub);
                out.append(sub);
            } else break;
        }
        out.append(ordenada ? "</ol>\n" : "</ul>\n");
        return i;
    }

    static List<String> celdas(String fila) {
        String f = fila.trim();
        if (f.startsWith("|")) f = f.substring(1);
        if (f.endsWith("|")) f = f.substring(0, f.length() - 1);
        List<String> r = new ArrayList<>();
        StringBuilder c = new StringBuilder();
        boolean enCodigo = false;
        for (int k = 0; k < f.length(); k++) {
            char ch = f.charAt(k);
            if (ch == '`') enCodigo = !enCodigo;
            if (ch == '\\' && k + 1 < f.length() && f.charAt(k + 1) == '|') { c.append('|'); k++; continue; }
            if (ch == '|' && !enCodigo) { r.add(c.toString().trim()); c.setLength(0); continue; }
            c.append(ch);
        }
        r.add(c.toString().trim());
        return r;
    }

    static String inline(String s) {
        // Protege el código en línea
        List<String> codigos = new ArrayList<>();
        Matcher mc = Pattern.compile("`([^`]+)`").matcher(s);
        StringBuilder sb = new StringBuilder();
        while (mc.find()) {
            codigos.add("<code>" + esc(mc.group(1)) + "</code>");
            mc.appendReplacement(sb, Matcher.quoteReplacement("\u0000" + (codigos.size() - 1) + "\u0000"));
        }
        mc.appendTail(sb);
        String r = esc(sb.toString());
        r = r.replaceAll("!\\[([^\\]]*)\\]\\(([^)\\s]+)\\)", "<img src=\"$2\" alt=\"$1\">");
        r = r.replaceAll("\\[([^\\]]+)\\]\\(([^)\\s]+)\\)", "<a href=\"$2\">$1</a>");
        r = r.replaceAll("(?<![\"=>])(https?://[^\\s<)]+)", "<a href=\"$1\">$1</a>");
        r = r.replaceAll("\\*\\*([^*]+)\\*\\*", "<strong>$1</strong>");
        r = r.replaceAll("(?<![*\\w])\\*([^*\\s][^*]*?)\\*(?![*\\w])", "<em>$1</em>");
        r = r.replaceAll("(?<![\\w])_([^_\\s][^_]*?)_(?![\\w])", "<em>$1</em>");
        for (int k = 0; k < codigos.size(); k++) r = r.replace("\u0000" + k + "\u0000", codigos.get(k));
        return r;
    }

    static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
