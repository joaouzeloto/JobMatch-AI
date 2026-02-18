package com.jobmatch.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobmatch.api.dto.ParsedResumeDTO;
import com.jobmatch.api.dto.ProjectDTO;
import com.jobmatch.api.dto.SkillDTO;
import com.jobmatch.api.dto.WorkExperienceDTO;
import com.jobmatch.api.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Extrai informações estruturadas de currículos em PDF usando o Gemini.
 * Agora delega a chamada HTTP ao GeminiService compartilhado.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeParserService {

    private final GeminiService geminiService;
    private final GeminiRateLimiterService rateLimiter;
    private final ObjectMapper objectMapper;

    public ParsedResumeDTO parseResume(MultipartFile file) {
        // 1. Extrai texto do PDF com PDFBox
        String pdfText = extractTextFromPdf(file);

        if (pdfText.isBlank()) {
            throw new BusinessException("Não foi possível extrair texto do PDF. Verifique se o arquivo não é uma imagem escaneada.");
        }

        // 2. Envia para o Gemini via serviço compartilhado (rate limiter já gerenciado no GeminiService)
        String prompt = buildPrompt(pdfText);
        JsonNode parsed = geminiService.generateJson(prompt);

        // 3. Constrói e retorna o DTO
        ParsedResumeDTO result = buildDTO(parsed);
        result.setRequestsUsedToday(rateLimiter.getTodayUsage());
        result.setDailyLimit(rateLimiter.getDailyLimit());
        return result;
    }

    // -------------------------------------------------------------------------
    // Extração de texto via PDFBox
    // -------------------------------------------------------------------------

    private String extractTextFromPdf(MultipartFile file) {
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            log.debug("Texto extraído do PDF ({} caracteres)", text.length());
            return text;
        } catch (IOException e) {
            throw new BusinessException("Erro ao ler o arquivo PDF: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Prompt de parsing
    // -------------------------------------------------------------------------

    private String buildPrompt(String pdfText) {
        return """
            Você é um parser de currículos. Analise o texto abaixo e extraia as informações em JSON.
            
            REGRAS IMPORTANTES:
            - Retorne APENAS o JSON, sem texto extra, sem markdown, sem ```json
            - Se uma informação não estiver no currículo, use null para strings e [] para listas
            - proficiencyLevel deve ser um número de 1 a 5 (1=Básico, 3=Intermediário, 5=Expert) — estime com base no contexto
            - category deve ser um destes valores: Backend, Frontend, Database, Cloud, DevOps, Mobile, Outros
            - Para workExperiences, period deve ser no formato "mês/ano – mês/ano" ou "mês/ano – atual"
            - Extraia apenas skills TÉCNICAS (linguagens, frameworks, ferramentas) — não inclua soft skills em technicalSkills
            - Em additionalInfo coloque idiomas, certificações, cursos e informações adicionais relevantes
            
            FORMATO JSON OBRIGATÓRIO:
            {
              "fullName": "string ou null",
              "email": "string ou null",
              "phone": "string ou null",
              "city": "string ou null",
              "linkedInUrl": "string ou null",
              "gitHubUrl": "string ou null",
              "professionalSummary": "string ou null",
              "education": "string ou null",
              "additionalInfo": "string ou null",
              "technicalSkills": [
                { "name": "string", "category": "string", "proficiencyLevel": number }
              ],
              "workExperiences": [
                {
                  "company": "string",
                  "position": "string",
                  "period": "string",
                  "location": "string ou null",
                  "responsibilities": ["string"]
                }
              ],
              "projects": [
                {
                  "name": "string",
                  "description": "string ou null",
                  "technologies": ["string"]
                }
              ]
            }
            
            TEXTO DO CURRÍCULO:
            """ + pdfText;
    }

    // -------------------------------------------------------------------------
    // Construção do DTO a partir do JSON
    // -------------------------------------------------------------------------

    private ParsedResumeDTO buildDTO(JsonNode node) {
        ParsedResumeDTO dto = new ParsedResumeDTO();

        dto.setFullName(textOrNull(node, "fullName"));
        dto.setEmail(textOrNull(node, "email"));
        dto.setPhone(textOrNull(node, "phone"));
        dto.setCity(textOrNull(node, "city"));
        dto.setLinkedInUrl(textOrNull(node, "linkedInUrl"));
        dto.setGitHubUrl(textOrNull(node, "gitHubUrl"));
        dto.setProfessionalSummary(textOrNull(node, "professionalSummary"));
        dto.setEducation(textOrNull(node, "education"));
        dto.setAdditionalInfo(textOrNull(node, "additionalInfo"));

        // Skills
        List<SkillDTO> skills = new ArrayList<>();
        JsonNode skillsNode = node.path("technicalSkills");
        if (skillsNode.isArray()) {
            for (JsonNode s : skillsNode) {
                String name = textOrNull(s, "name");
                if (name == null || name.isBlank()) continue;

                String category = textOrNull(s, "category");
                if (category == null) category = "Outros";

                int level = Math.max(1, Math.min(5, s.path("proficiencyLevel").asInt(3)));

                skills.add(SkillDTO.builder()
                        .name(name)
                        .category(category)
                        .proficiencyLevel(level)
                        .build());
            }
        }
        dto.setTechnicalSkills(skills);

        // Experiências
        List<WorkExperienceDTO> experiences = new ArrayList<>();
        JsonNode expNode = node.path("workExperiences");
        if (expNode.isArray()) {
            for (JsonNode e : expNode) {
                String company = textOrNull(e, "company");
                if (company == null || company.isBlank()) continue;

                List<String> responsibilities = new ArrayList<>();
                JsonNode respNode = e.path("responsibilities");
                if (respNode.isArray()) {
                    for (JsonNode r : respNode) {
                        String resp = r.asText("").trim();
                        if (!resp.isBlank()) responsibilities.add(resp);
                    }
                }

                experiences.add(WorkExperienceDTO.builder()
                        .company(company)
                        .position(textOrNull(e, "position"))
                        .period(textOrNull(e, "period"))
                        .location(textOrNull(e, "location"))
                        .responsibilities(responsibilities)
                        .build());
            }
        }
        dto.setWorkExperiences(experiences);

        // Projetos
        List<ProjectDTO> projects = new ArrayList<>();
        JsonNode projNode = node.path("projects");
        if (projNode.isArray()) {
            for (JsonNode p : projNode) {
                String name = textOrNull(p, "name");
                if (name == null || name.isBlank()) continue;

                List<String> technologies = new ArrayList<>();
                JsonNode techNode = p.path("technologies");
                if (techNode.isArray()) {
                    for (JsonNode t : techNode) {
                        String tech = t.asText("").trim();
                        if (!tech.isBlank()) technologies.add(tech);
                    }
                }

                projects.add(ProjectDTO.builder()
                        .name(name)
                        .description(textOrNull(p, "description"))
                        .technologies(technologies)
                        .build());
            }
        }
        dto.setProjects(projects);

        return dto;
    }

    private String textOrNull(JsonNode node, String field) {
        JsonNode value = node.path(field);
        if (value.isNull() || value.isMissingNode()) return null;
        String text = value.asText("").trim();
        return text.isBlank() ? null : text;
    }
}