package com.engenhariamaas.wartung.infra.integration.abvtex;

import com.engenhariamaas.wartung.domain.customer.enums.AbvtexSealType;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Lê o PDF da lista de empresas da ABVTEX, uma tabela com as colunas razão social, CNPJ, estado, nome fantasia,
 * endereço e selo. O texto de uma linha da tabela quebra em várias linhas do PDF (nome e endereço longos), então
 * cada trecho é atribuído à empresa cujo CNPJ está mais próximo na vertical e à coluna pela posição horizontal,
 * que é lida do cabeçalho de cada página porque a escala muda de uma página para outra.
 */
@Component
public class AbvtexListParser {

    /** Trecho de texto do PDF com a sua posição na página. */
    record Fragment(int page, float x, float width, float y, String text) {
        float centerX() {
            return x + width / 2;
        }
    }

    /**
     * Posição das colunas na página: o centro dos cabeçalhos de razão social, CNPJ, estado, nome fantasia e
     * endereço, e o início do selo. O endereço às vezes avança sobre o selo, então o selo é reconhecido pelo início
     * do trecho, e as demais colunas pelo cabeçalho mais próximo do centro.
     */
    private record Columns(float[] centers, float sealStart) {

        int of(Fragment fragment) {
            if (fragment.x() >= sealStart) {
                return SEAL;
            }
            int closest = 0;
            for (int i = 1; i < centers.length; i++) {
                if (Math.abs(fragment.centerX() - centers[i]) < Math.abs(fragment.centerX() - centers[closest])) {
                    closest = i;
                }
            }
            return closest;
        }
    }

    private static final String[] HEADERS = {"RAZAO SOCIAL", "CNPJ", "ESTADO", "NOME FANTASIA", "ENDERECO", "APROVADO"};
    private static final int NAME = 0, CNPJ = 1, STATE = 2, ADDRESS = 4, SEAL = 5;

    private static final Pattern CNPJ_DIGITS = Pattern.compile("\\d{14}");
    private static final Pattern STATE_CODE = Pattern.compile("[A-Z]{2}");
    private static final Pattern SEAL_NAME = Pattern.compile("OURO|PRATA|BRONZE|COBRE");

    /** Folga à esquerda do cabeçalho do selo, para o início do texto dele ser reconhecido. */
    private static final float SEAL_START_MARGIN = 5f;

    /** Distância vertical máxima entre um trecho e o CNPJ da sua linha; o texto das seções fica mais longe. */
    private static final float MAX_ROW_DISTANCE = 25f;

    public List<AbvtexEntry> parse(byte[] pdf) throws IOException {
        return assemble(extractFragments(pdf));
    }

    private List<Fragment> extractFragments(byte[] pdf) throws IOException {
        List<Fragment> fragments = new ArrayList<>();

        try (PDDocument document = Loader.loadPDF(pdf)) {
            PDFTextStripper stripper = new PDFTextStripper() {
                @Override
                protected void writeString(String text, List<TextPosition> positions) {
                    if (positions.isEmpty() || text.isBlank()) {
                        return;
                    }
                    TextPosition first = positions.get(0);
                    TextPosition last = positions.get(positions.size() - 1);
                    fragments.add(new Fragment(getCurrentPageNo(), first.getXDirAdj(),
                            last.getXDirAdj() + last.getWidthDirAdj() - first.getXDirAdj(),
                            first.getYDirAdj(), text.strip()));
                }
            };
            stripper.setSortByPosition(true);
            stripper.getText(document);
        }

        return fragments;
    }

    /** Separado da leitura do PDF para poder ser testado só com trechos e posições. */
    List<AbvtexEntry> assemble(List<Fragment> fragments) {
        List<AbvtexEntry> entries = new ArrayList<>();
        Columns columns = null;

        Map<Integer, List<Fragment>> byPage = new TreeMap<>(
                fragments.stream().collect(Collectors.groupingBy(Fragment::page)));

        for (List<Fragment> page : byPage.values()) {
            Columns pageColumns = columnsOf(page);
            if (pageColumns != null) {
                columns = pageColumns;
            }
            if (columns == null) {
                continue;
            }
            entries.addAll(entriesOf(page, columns));
        }

        return entries;
    }

    private Columns columnsOf(List<Fragment> page) {
        float[] centers = new float[SEAL];
        float sealStart = 0;

        for (int i = 0; i < HEADERS.length; i++) {
            final String header = HEADERS[i];
            Fragment found = page.stream()
                    .filter(f -> normalize(f.text()).equals(header))
                    .findFirst()
                    .orElse(null);
            if (found == null) {
                return null;
            }
            if (i == SEAL) {
                sealStart = found.x() - SEAL_START_MARGIN;
            } else {
                centers[i] = found.centerX();
            }
        }

        return new Columns(centers, sealStart);
    }

    private List<AbvtexEntry> entriesOf(List<Fragment> page, Columns columns) {
        List<Fragment> anchors = page.stream()
                .filter(f -> CNPJ_DIGITS.matcher(f.text()).matches() && columns.of(f) == CNPJ)
                .sorted(Comparator.comparing(Fragment::y))
                .toList();

        List<List<Fragment>> rows = new ArrayList<>();
        anchors.forEach(anchor -> rows.add(new ArrayList<>()));

        for (Fragment fragment : page) {
            if (isHeader(fragment)) {
                continue;
            }
            int row = nearestAnchor(anchors, fragment.y());
            if (row >= 0 && Math.abs(anchors.get(row).y() - fragment.y()) <= MAX_ROW_DISTANCE) {
                rows.get(row).add(fragment);
            }
        }

        List<AbvtexEntry> entries = new ArrayList<>();
        for (int i = 0; i < anchors.size(); i++) {
            entries.add(entryOf(anchors.get(i), rows.get(i), columns));
        }
        return entries;
    }

    private int nearestAnchor(List<Fragment> anchors, float y) {
        int nearest = -1;
        for (int i = 0; i < anchors.size(); i++) {
            if (nearest < 0 || Math.abs(anchors.get(i).y() - y) < Math.abs(anchors.get(nearest).y() - y)) {
                nearest = i;
            }
        }
        return nearest;
    }

    private boolean isHeader(Fragment fragment) {
        return List.of(HEADERS).contains(normalize(fragment.text()));
    }

    private AbvtexEntry entryOf(Fragment anchor, List<Fragment> row, Columns columns) {
        // O PDF às vezes parte palavras curtas em dois trechos ("O" e "URO"), por isso os espaços do selo são removidos.
        var seal = SEAL_NAME.matcher(normalize(textOf(row, columns, SEAL)).replace(" ", ""));

        return new AbvtexEntry(
                anchor.text(),
                stateOf(row, columns),
                textOf(row, columns, NAME),
                textOf(row, columns, ADDRESS),
                seal.find() ? AbvtexSealType.valueOf(seal.group()) : null);
    }

    /** A sigla é o trecho de duas letras da coluna; um nome fantasia curto pode cair na mesma coluna. */
    private String stateOf(List<Fragment> row, Columns columns) {
        return row.stream()
                .filter(f -> columns.of(f) == STATE && STATE_CODE.matcher(f.text()).matches())
                .map(Fragment::text)
                .findFirst()
                .orElse(null);
    }

    private String textOf(List<Fragment> row, Columns columns, int column) {
        return row.stream()
                .filter(f -> columns.of(f) == column)
                .sorted(Comparator.comparing(Fragment::y).thenComparing(Fragment::x))
                .map(Fragment::text)
                .reduce((a, b) -> a + " " + b)
                .orElse("");
    }

    /** Maiúsculas e sem acento, para comparar o texto do PDF sem depender de como ele foi escrito. */
    static String normalize(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase()
                .strip();
    }
}
