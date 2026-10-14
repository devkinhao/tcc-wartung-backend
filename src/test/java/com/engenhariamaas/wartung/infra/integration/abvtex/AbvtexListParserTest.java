package com.engenhariamaas.wartung.infra.integration.abvtex;

import com.engenhariamaas.wartung.domain.customer.enums.AbvtexSealType;
import com.engenhariamaas.wartung.infra.integration.abvtex.AbvtexListParser.Fragment;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AbvtexListParserTest {

    private final AbvtexListParser parser = new AbvtexListParser();

    private static Fragment at(int page, float x, float width, float y, String text) {
        return new Fragment(page, x, width, y, text);
    }

    /** Cabeçalho como aparece no PDF: uma linha com os seis títulos da tabela. */
    private static List<Fragment> header(int page) {
        List<Fragment> fragments = new ArrayList<>();
        fragments.add(at(page, 17, 73, 20, "RAZÃO SOCIAL"));
        fragments.add(at(page, 127, 24, 20, "CNPJ"));
        fragments.add(at(page, 186, 40, 20, "ESTADO"));
        fragments.add(at(page, 250, 83, 20, "NOME FANTASIA"));
        fragments.add(at(page, 410, 56, 20, "ENDEREÇO"));
        fragments.add(at(page, 530, 54, 20, "APROVADO"));
        return fragments;
    }

    @Test
    void assembleShouldJoinTheWrappedLinesOfAnEntryAndKeepEachColumnSeparate() {
        List<Fragment> page = new ArrayList<>(header(2));
        page.addAll(List.of(
                at(2, 18, 71, 40, "2 J CONFECCAO E"),
                at(2, 25, 57, 50, "ACABAMENTO"),
                at(2, 43, 21, 60, "LTDA"),
                at(2, 106, 66, 55, "54849413000174"),
                at(2, 200, 10, 55, "SP"),
                at(2, 271, 40, 55, "não possui"),
                at(2, 380, 115, 55, "R SAGITARIO, 179 - Sao Paulo"),
                at(2, 543, 30, 55, "OURO")));

        List<AbvtexEntry> entries = parser.assemble(page);

        assertThat(entries).containsExactly(new AbvtexEntry(
                "54849413000174", "SP", "2 J CONFECCAO E ACABAMENTO LTDA",
                "R SAGITARIO, 179 - Sao Paulo", AbvtexSealType.OURO));
    }

    @Test
    void assembleShouldAssignEachFragmentToTheNearestEntryOnThePage() {
        List<Fragment> page = new ArrayList<>(header(2));
        page.addAll(List.of(
                at(2, 106, 66, 55, "11111111000111"), at(2, 200, 10, 55, "SC"),
                at(2, 18, 71, 55, "PRIMEIRA LTDA"), at(2, 543, 30, 55, "PRATA"),
                at(2, 106, 66, 105, "22222222000122"), at(2, 200, 10, 105, "MG"),
                at(2, 18, 71, 95, "SEGUNDA"), at(2, 18, 71, 105, "EMPRESA LTDA"), at(2, 543, 30, 105, "BRONZE")));

        List<AbvtexEntry> entries = parser.assemble(page);

        assertThat(entries).extracting(AbvtexEntry::legalName).containsExactly("PRIMEIRA LTDA", "SEGUNDA EMPRESA LTDA");
        assertThat(entries).extracting(AbvtexEntry::seal).containsExactly(AbvtexSealType.PRATA, AbvtexSealType.BRONZE);
    }

    @Test
    void assembleShouldRecoverASealSplitInTwoFragments() {
        List<Fragment> page = new ArrayList<>(header(2));
        page.addAll(List.of(
                at(2, 106, 66, 55, "11111111000111"), at(2, 200, 10, 55, "SC"),
                at(2, 18, 71, 55, "EMPRESA LTDA"),
                at(2, 543, 8, 55, "O"), at(2, 551, 22, 55, "URO")));

        assertThat(parser.assemble(page)).extracting(AbvtexEntry::seal).containsExactly(AbvtexSealType.OURO);
    }

    @Test
    void assembleShouldKeepAnAddressWordThatOverflowsTowardTheSealColumn() {
        List<Fragment> page = new ArrayList<>(header(2));
        page.addAll(List.of(
                at(2, 106, 66, 55, "11111111000111"), at(2, 200, 10, 55, "SC"),
                at(2, 18, 71, 55, "EMPRESA LTDA"),
                at(2, 362, 138, 50, "RUA MANOEL MORATELLI, 35 - Rio"),
                at(2, 501, 12, 50, "do"),
                at(2, 427, 22, 60, "Oeste"),
                at(2, 543, 30, 55, "OURO")));

        AbvtexEntry entry = parser.assemble(page).get(0);

        assertThat(entry.address()).isEqualTo("RUA MANOEL MORATELLI, 35 - Rio do Oeste");
        assertThat(entry.seal()).isEqualTo(AbvtexSealType.OURO);
    }

    @Test
    void assembleShouldTakeTheStateFromTheTwoLetterFragmentEvenWhenAShortTradeNameFallsInTheSameColumn() {
        List<Fragment> page = new ArrayList<>(header(2));
        page.addAll(List.of(
                at(2, 113, 65, 62, "80662315000133"),
                at(2, 206, 10, 62, "SC"),
                at(2, 245, 24, 57, "FIBRA"),
                at(2, 36, 43, 67, "TEXTIL S.A"),
                at(2, 538, 42, 62, "BRONZE")));

        assertThat(parser.assemble(page).get(0).state()).isEqualTo("SC");
    }

    @Test
    void assembleShouldIgnoreTheHeaderAndTheTextAroundIt() {
        List<Fragment> page = new ArrayList<>(header(2));
        page.addAll(List.of(
                at(2, 304, 270, 5, "As empresas da cadeia de fornecimento"),
                at(2, 106, 66, 35, "11111111000111"), at(2, 200, 10, 35, "SC"),
                at(2, 18, 71, 35, "EMPRESA LTDA"), at(2, 543, 30, 35, "OURO")));

        AbvtexEntry entry = parser.assemble(page).get(0);

        assertThat(entry.legalName()).isEqualTo("EMPRESA LTDA");
        assertThat(entry.state()).isEqualTo("SC");
        assertThat(entry.seal()).isEqualTo(AbvtexSealType.OURO);
    }

    @Test
    void assembleShouldReuseTheColumnsOfThePreviousPageWhenAPageHasNoHeader() {
        List<Fragment> fragments = new ArrayList<>(header(2));
        fragments.addAll(List.of(
                at(2, 106, 66, 55, "11111111000111"), at(2, 200, 10, 55, "SC"), at(2, 543, 30, 55, "OURO"),
                at(3, 106, 66, 55, "22222222000122"), at(3, 200, 10, 55, "SP"), at(3, 543, 30, 55, "PRATA")));

        assertThat(parser.assemble(fragments)).extracting(AbvtexEntry::cnpj)
                .containsExactly("11111111000111", "22222222000122");
    }

    @Test
    void assembleShouldSkipPagesBeforeTheFirstTable() {
        List<Fragment> intro = List.of(
                at(1, 97, 375, 556, "O PROGRAMA ABVTEX é uma das iniciativas"),
                at(1, 106, 66, 600, "12345678000100"));

        assertThat(parser.assemble(intro)).isEmpty();
    }
}
