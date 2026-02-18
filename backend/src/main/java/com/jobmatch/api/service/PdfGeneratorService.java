package com.jobmatch.api.service;

import com.jobmatch.api.model.Job;
import com.jobmatch.api.model.MatchResult;
import com.jobmatch.api.model.Profile;
import com.jobmatch.api.model.Project;
import com.jobmatch.api.model.Skill;
import com.jobmatch.api.model.WorkExperience;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PdfGeneratorService {

    // Página A4
    private static final float W      = PDRectangle.A4.getWidth();   // 595
    private static final float H      = PDRectangle.A4.getHeight();  // 842
    private static final float ML     = 50f;   // margem esquerda
    private static final float MR     = 50f;   // margem direita
    private static final float MT     = 50f;   // margem topo
    private static final float MB     = 50f;   // margem baixo
    private static final float TW     = W - ML - MR; // largura útil

    // Fontes
    private static final Standard14Fonts.FontName BOLD    = Standard14Fonts.FontName.HELVETICA_BOLD;
    private static final Standard14Fonts.FontName REGULAR = Standard14Fonts.FontName.HELVETICA;

    // Tamanhos — corpo ÚNICO de 9.5pt para todo o conteúdo (exceto nome e contato)
    private static final float FS_NAME    = 20f;
    private static final float FS_CONTACT = 9f;
    private static final float FS_SECTION = 10.5f;
    private static final float FS_BODY    = 9.5f;   // experiência, skills, projetos — TUDO igual

    // Line-height: 1.4× o tamanho da fonte
    private static final float LH_FACTOR = 1.4f;

    // -------------------------------------------------------------------------

    public byte[] generateResume(Profile profile, Job job, MatchResult matchResult, String adaptedSummary) {
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Page p = new Page(doc);

            renderHeader(p, profile);
            renderSection(p, "OBJETIVO PROFISSIONAL", firstNotBlank(adaptedSummary, profile.getProfessionalSummary()));
            renderSection(p, "FORMAÇÃO ACADÊMICA", profile.getEducation());
            renderExperiences(p, profile);
            renderProjects(p, profile);
            renderSkills(p, profile);
            renderAdditionalInfo(p, profile);

            p.close();
            doc.save(out);
            log.info("PDF gerado: {} página(s)", doc.getNumberOfPages());
            return out.toByteArray();

        } catch (IOException e) {
            log.error("Erro ao gerar PDF: {}", e.getMessage(), e);
            throw new RuntimeException("Erro ao gerar o currículo em PDF", e);
        }
    }

    // -------------------------------------------------------------------------
    // Renderização das seções
    // -------------------------------------------------------------------------

    private void renderHeader(Page p, Profile profile) throws IOException {
        p.text(profile.getFullName(), ML, 13f, BOLD);
        p.gap(4f);

        List<String> contacts = new ArrayList<>();
        if (ok(profile.getEmail()))  contacts.add("E-mail: " + profile.getEmail());
        if (ok(profile.getPhone()))  contacts.add("Celular: " + profile.getPhone());
        if (ok(profile.getCity()))   contacts.add("Cidade: " + profile.getCity());
        if (!contacts.isEmpty()) p.wrap(String.join("   |   ", contacts), ML, TW, FS_CONTACT, REGULAR);
        if (ok(profile.getLinkedInUrl())) p.wrap("LinkedIn: " + profile.getLinkedInUrl(), ML, TW, FS_CONTACT, REGULAR);
        if (ok(profile.getGitHubUrl()))   p.wrap("GitHub: "   + profile.getGitHubUrl(),   ML, TW, FS_CONTACT, REGULAR);

        p.gap(14f);
    }

    /** Seção simples: título + texto em parágrafo. */
    private void renderSection(Page p, String title, String content) throws IOException {
        if (!ok(content)) return;
        sectionHeader(p, title);
        p.wrap(content, ML, TW, FS_BODY, REGULAR);
        p.gap(12f);
    }

    private void renderExperiences(Page p, Profile profile) throws IOException {
        if (profile.getWorkExperiences().isEmpty()) return;
        sectionHeader(p, "EXPERIÊNCIA PROFISSIONAL");
        for (WorkExperience exp : profile.getWorkExperiences()) {
            // Cabeçalho da experiência em negrito — mesmo tamanho FS_BODY
            StringBuilder h = new StringBuilder(exp.getCompany());
            if (ok(exp.getPosition())) h.append(" \u2013 ").append(exp.getPosition());
            if (ok(exp.getPeriod()))   h.append("  (").append(exp.getPeriod()).append(")");
            if (ok(exp.getLocation())) h.append("  |  ").append(exp.getLocation());
            p.wrap(h.toString(), ML, TW, FS_BODY, BOLD);

            // Responsabilidades — mesmo tamanho FS_BODY, recuo de 8pt
            for (String r : exp.getResponsibilities()) {
                if (ok(r)) p.wrap("\u2022 " + r.trim(), ML + 8, TW - 8, FS_BODY, REGULAR);
            }
            p.gap(6f);
        }
        p.gap(6f);
    }

    private void renderProjects(Page p, Profile profile) throws IOException {
        if (profile.getProjects().isEmpty()) return;
        sectionHeader(p, "PROJETOS ACADÊMICOS E DE ESTUDO");
        for (Project proj : profile.getProjects()) {
            p.text(proj.getName(), ML, FS_BODY, BOLD);
            if (!proj.getTechnologies().isEmpty())
                p.wrap("Tecnologias: " + String.join(", ", proj.getTechnologies()), ML + 8, TW - 8, FS_BODY, REGULAR);
            if (ok(proj.getDescription())) {
                for (String line : proj.getDescription().split("\\r?\\n")) {
                    line = line.trim();
                    if (!line.isEmpty()) p.wrap("\u2022 " + line, ML + 8, TW - 8, FS_BODY, REGULAR);
                }
            }
            p.gap(6f);
        }
        p.gap(6f);
    }

    private void renderSkills(Page p, Profile profile) throws IOException {
        if (profile.getTechnicalSkills().isEmpty()) return;
        sectionHeader(p, "COMPETÊNCIAS TÉCNICAS");

        Map<String, List<Skill>> grouped = profile.getTechnicalSkills().stream()
                .collect(Collectors.groupingBy(Skill::getCategory, LinkedHashMap::new, Collectors.toList()));

        for (Map.Entry<String, List<Skill>> e : grouped.entrySet()) {
            String names = e.getValue().stream().map(Skill::getName).collect(Collectors.joining(", "));
            p.wrap("\u2022 " + e.getKey() + ": " + names, ML, TW, FS_BODY, REGULAR);
        }
        p.gap(12f);
    }

    private void renderAdditionalInfo(Page p, Profile profile) throws IOException {
        if (!ok(profile.getAdditionalInfo())) return;
        sectionHeader(p, "INFORMAÇÕES ADICIONAIS");

        String info = profile.getAdditionalInfo();

        // Normaliza: divide por \n ou por • para garantir um tópico por linha
        // independente de como foi salvo no banco
        String[] lines = info.split("\\r?\\n|(?=\u2022)");
        for (String line : lines) {
            line = line.replaceAll("^\u2022\\s*", "").trim();
            if (!line.isEmpty()) p.wrap("\u2022 " + line, ML, TW, FS_BODY, REGULAR);
        }
    }

    /**
     * Título de seção + linha separadora logo abaixo.
     *
     * Funcionamento correto:
     *  1. Guarda o Y atual como "baseline" do título
     *  2. Escreve o título nesse baseline
     *  3. Desenha a linha em (baseline - 3pt) — logo abaixo do texto, sem avançar Y
     *  4. Avança Y por (FS_SECTION * LH_FACTOR) — espaço total da linha de título
     *  5. Avança mais 5pt de gap antes do conteúdo
     */
    private void sectionHeader(Page p, String title) throws IOException {
        p.sectionTitleWithLine(title, FS_SECTION, ML, W - MR);
        p.gap(5f);
    }

    // =========================================================================
    // Classe interna: gerencia página e posição Y
    // =========================================================================

    private static class Page {
        private final PDDocument doc;
        private PDPageContentStream cs;
        private float y;

        Page(PDDocument doc) throws IOException {
            this.doc = doc;
            newPage();
        }

        private void newPage() throws IOException {
            if (cs != null) cs.close();
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);
            cs = new PDPageContentStream(doc, page);
            y = H - MT;
        }

        /** Garante espaço; abre nova página se necessário. */
        private void need(float space) throws IOException {
            if (y - space < MB) newPage();
        }

        /**
         * Escreve uma única linha sem word-wrap.
         * Avança Y por (fontSize * LH_FACTOR).
         */
        void text(String raw, float x, float fontSize, Standard14Fonts.FontName font) throws IOException {
            String s = clean(raw);
            float lh = fontSize * LH_FACTOR;
            need(lh);
            PDType1Font f = new PDType1Font(font);
            cs.beginText();
            cs.setFont(f, fontSize);
            cs.newLineAtOffset(x, y);
            cs.showText(s);
            cs.endText();
            y -= lh;
        }

        /**
         * Escreve texto com word-wrap.
         * Cada linha avança Y por (fontSize * LH_FACTOR).
         */
        void wrap(String raw, float x, float maxW, float fontSize,
                  Standard14Fonts.FontName font) throws IOException {
            String cleaned = clean(raw);
            if (cleaned.isEmpty()) return;

            PDType1Font f = new PDType1Font(font);
            float lh = fontSize * LH_FACTOR;

            for (String para : cleaned.split("\\r?\\n")) {
                para = clean(para);
                if (para.isEmpty()) { y -= lh * 0.3f; continue; }

                String[] words = para.split(" ");
                StringBuilder line = new StringBuilder();
                for (String word : words) {
                    if (word.isEmpty()) continue;
                    String cand = line.length() > 0 ? line + " " + word : word;
                    float tw = f.getStringWidth(cand) / 1000f * fontSize;
                    if (tw > maxW && line.length() > 0) {
                        putLine(f, line.toString(), x, fontSize, lh);
                        line = new StringBuilder(word);
                    } else {
                        line = new StringBuilder(cand);
                    }
                }
                if (line.length() > 0) putLine(f, line.toString(), x, fontSize, lh);
            }
        }

        private void putLine(PDType1Font f, String s, float x, float fs, float lh) throws IOException {
            need(lh);
            cs.beginText();
            cs.setFont(f, fs);
            cs.newLineAtOffset(x, y);
            cs.showText(s);
            cs.endText();
            y -= lh;
        }

        /**
         * Título de seção com linha abaixo.
         *
         * - Salva o baseline (y atual)
         * - Escreve o título ali
         * - Desenha a linha em (baseline - 3f): abaixo do texto, acima do próximo conteúdo
         * - Avança y por (FS_SECTION * LH_FACTOR) para o próximo elemento
         */
        void sectionTitleWithLine(String title, float fontSize,
                                  float x1, float x2) throws IOException {
            title = clean(title);
            float needed = fontSize * LH_FACTOR + 5f + 20f; // título + gap + folga
            need(needed);

            // 1. Baseline = y atual
            float baseline = y;

            // 2. Escreve o título na baseline
            PDType1Font f = new PDType1Font(BOLD);
            cs.beginText();
            cs.setFont(f, fontSize);
            cs.newLineAtOffset(x1, baseline);
            cs.showText(title);
            cs.endText();

            // 3. Linha fica 3pt ABAIXO do baseline (abaixo das letras maiúsculas)
            float lineY = baseline - 3f;
            cs.setLineWidth(0.5f);
            cs.moveTo(x1, lineY);
            cs.lineTo(x2, lineY);
            cs.stroke();

            // 4. Avança Y pela altura total da linha de título
            y = baseline - (fontSize * LH_FACTOR);
        }

        /** Desenha linha horizontal sem alterar Y. */
        void hline(float x1, float x2, float lw) throws IOException {
            cs.setLineWidth(lw);
            cs.moveTo(x1, y);
            cs.lineTo(x2, y);
            cs.stroke();
        }

        /** Adiciona espaço vertical. */
        void gap(float amount) {
            y -= amount;
        }

        /** Fechar antes de document.save(). */
        void close() throws IOException {
            if (cs != null) cs.close();
        }

        private String clean(String s) {
            if (s == null) return "";
            return s.replaceAll("[\\p{Cntrl}&&[^\\r\\n]]", " ")
                    .replaceAll("[ \\t]+", " ").trim();
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private boolean ok(String s) { return s != null && !s.isBlank(); }

    private String firstNotBlank(String... vals) {
        for (String v : vals) if (ok(v)) return v;
        return null;
    }
}