# 🎯 JobMatch AI - Sistema de Análise e Otimização de Candidaturas

Sistema inteligente desenvolvido em **Java Spring Boot** que analisa compatibilidade entre perfis profissionais e vagas de emprego, gerando currículos adaptados automaticamente em PDF.

## 🚀 Tecnologias Utilizadas

### Backend
- **Java 17** - Linguagem de programação
- **Spring Boot 3.2** - Framework principal
- **Spring Data JPA** - ORM para acesso ao banco de dados
- **Hibernate** - Implementação JPA
- **PostgreSQL** - Banco de dados relacional
- **Apache PDFBox** - Geração de PDFs profissionais
- **Lombok** - Redução de boilerplate
- **SpringDoc OpenAPI** - Documentação Swagger
- **Maven** - Gerenciador de dependências

### Frontend
- **React 18** - Biblioteca JavaScript para UI
- **React Router** - Roteamento SPA
- **Axios** - Cliente HTTP para requisições
- **Vite** - Build tool moderna e rápida

### DevOps
- **Docker** - Containerização do PostgreSQL
- **Git** - Controle de versão

---

## 📋 Funcionalidades

### 1. Gestão de Perfis
- Cadastro completo de informações profissionais
- Habilidades técnicas categorizadas por área
- Histórico de experiências profissionais
- Projetos acadêmicos e pessoais

### 2. Gestão de Vagas
- Cadastro de oportunidades de emprego
- Extração automática de requisitos
- Categorização por nível e modalidade

### 3. Análise de Compatibilidade (O Cérebro 🧠)
- **Score Técnico**: Compara skills do perfil com requisitos da vaga
- **Score de Soft Skills**: Analisa competências comportamentais
- **Score Geral**: Média ponderada (70% técnico + 30% soft skills)
- **Classificação**: Alta (≥70%), Média (50-70%), Baixa (<50%)
- Identificação de skills compatíveis e faltantes

### 4. Geração de Currículos
- PDF profissional no estilo clean
- Conteúdo adaptado automaticamente para cada vaga
- Destaque para habilidades relevantes
- Seções bem estruturadas e legíveis

---

## 🛠️ Instalação e Configuração

### Pré-requisitos
- **Java 17+** - [Download aqui](https://www.oracle.com/java/technologies/downloads/)
- **Maven 3.8+** - [Download aqui](https://maven.apache.org/download.cgi) (ou use o Maven Wrapper incluído)
- **Node.js 18+** - [Download aqui](https://nodejs.org/)
- **Docker** - [Download aqui](https://www.docker.com/get-started)
- **Git**

### 1️⃣ Clonar o Repositório
```bash
git clone <URL_DO_SEU_REPO>
cd JobMatchAI-Spring
```

### 2️⃣ Configurar o Banco de Dados

**Subir o PostgreSQL com Docker:**
```bash
docker-compose up -d
```

Isso vai criar um container PostgreSQL com:
- **Host**: localhost
- **Porta**: 5432
- **Database**: jobmatchai
- **Usuário**: postgres
- **Senha**: postgres123

### 3️⃣ Configurar o Backend

**Navegar até a pasta backend:**
```bash
cd backend
```

**Compilar e rodar com Maven:**
```bash
# Usando Maven instalado
mvn clean install
mvn spring-boot:run

# OU usando Maven Wrapper (recomendado)
./mvnw clean install
./mvnw spring-boot:run
```

A API estará disponível em:
- **HTTP**: http://localhost:8080
- **Swagger**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/api-docs

**Nota**: O Hibernate criará automaticamente as tabelas no banco de dados na primeira execução (spring.jpa.hibernate.ddl-auto=update).

### 4️⃣ Configurar o Frontend

**Navegar até a pasta frontend:**
```bash
cd ../frontend
```

**Instalar dependências:**
```bash
npm install
```

**Rodar o frontend:**
```bash
npm run dev
```

O frontend estará disponível em: **http://localhost:3000**

---

## 📖 Como Usar

### 1. Criar seu Perfil
1. Acesse **Perfis** no menu
2. Clique em **+ Novo Perfil**
3. Preencha suas informações pessoais
4. Adicione suas **habilidades técnicas** (ex: Java, Spring Boot, React, SQL)
5. Adicione suas **experiências profissionais**
6. Adicione **projetos** (opcional)
7. Salve o perfil

### 2. Cadastrar Vagas
1. Acesse **Vagas** no menu
2. Clique em **+ Nova Vaga**
3. Cole a descrição completa da vaga
4. Preencha os requisitos técnicos
5. Defina nível (Júnior/Pleno/Sênior) e modelo (Remoto/Híbrido)
6. Salve a vaga

### 3. Analisar Compatibilidade
1. Acesse **Análises** no menu
2. Selecione seu **perfil**
3. Selecione a **vaga**
4. Clique em **🎯 Analisar Compatibilidade**
5. Veja os resultados:
   - Score geral de compatibilidade
   - Skills que você tem (✅)
   - Skills que faltam (⚠️)

### 4. Gerar Currículo Adaptado
1. Após fazer a análise, clique em **📄 Gerar Currículo Adaptado (PDF)**
2. O sistema vai gerar um PDF profissional com:
   - Resumo adaptado para a vaga
   - Destaque para as skills relevantes
   - Informações de compatibilidade
3. O PDF será baixado automaticamente

---

## 🧠 Como Funciona o Algoritmo de Matching

### Extração de Skills
```java
// O sistema identifica automaticamente tecnologias no texto da vaga
private static final List<String> KNOWN_TECH_SKILLS = Arrays.asList(
    "Java", "Spring", "Spring Boot", "React", "PostgreSQL", "Docker", ...
);

// Usa regex para encontrar cada skill como palavra completa
for (String skill : KNOWN_TECH_SKILLS) {
    String pattern = "\\b" + Pattern.quote(skill.toLowerCase()) + "\\b";
    if (Pattern.matches(pattern, jobDescription)) {
        extractedSkills.add(skill);
    }
}
```

### Cálculo do Score
```java
// Score Técnico
int matchedCount = (int) jobSkills.stream()
    .filter(jobSkill -> profileSkills.stream()
        .anyMatch(profileSkill -> profileSkill.equalsIgnoreCase(jobSkill)))
    .count();

int technicalScore = (matchedCount / jobSkills.size()) * 100;

// Score Geral (70% técnico + 30% soft skills)
int overallScore = (int) (technicalScore * 0.7 + softSkillsScore * 0.3);
```

### Classificação
- **Alta**: ≥ 70% - Você tem a maioria das skills
- **Média**: 50-70% - Perfil adequado, algumas skills a desenvolver
- **Baixa**: < 50% - Muitas skills faltantes, considere estudar antes

---

## 📂 Estrutura do Projeto

```
JobMatchAI-Spring/
├── backend/
│   ├── src/main/java/com/jobmatch/api/
│   │   ├── controller/           # Endpoints REST
│   │   │   ├── ProfileController.java
│   │   │   ├── JobController.java
│   │   │   └── AnalysisController.java
│   │   ├── service/              # Lógica de negócio
│   │   │   ├── ProfileService.java
│   │   │   ├── JobService.java
│   │   │   ├── AnalysisService.java
│   │   │   ├── MatchingService.java
│   │   │   └── PdfGeneratorService.java
│   │   ├── model/                # Entidades JPA
│   │   │   ├── Profile.java
│   │   │   ├── Job.java
│   │   │   ├── MatchResult.java
│   │   │   ├── Skill.java
│   │   │   ├── WorkExperience.java
│   │   │   └── Project.java
│   │   ├── repository/           # Repositórios JPA
│   │   │   ├── ProfileRepository.java
│   │   │   ├── JobRepository.java
│   │   │   └── MatchResultRepository.java
│   │   ├── dto/                  # Data Transfer Objects
│   │   │   ├── ProfileDTO.java
│   │   │   ├── JobDTO.java
│   │   │   └── MatchDTO.java
│   │   └── JobMatchApiApplication.java
│   ├── src/main/resources/
│   │   └── application.properties
│   └── pom.xml                   # Maven dependencies
│
├── frontend/
│   ├── src/
│   │   ├── pages/                # Páginas React
│   │   ├── services/             # API client
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── package.json
│   └── vite.config.js
│
└── docker-compose.yml            # PostgreSQL container
```

---

## 🔧 Comandos Úteis

### Backend (Maven)
```bash
# Compilar o projeto
mvn clean compile

# Executar testes
mvn test

# Gerar o JAR
mvn clean package

# Rodar a aplicação
mvn spring-boot:run

# Limpar build
mvn clean
```

### Frontend
```bash
# Instalar dependências
npm install

# Rodar em modo desenvolvimento
npm run dev

# Build para produção
npm run build

# Preview da build
npm run preview
```

### Docker
```bash
# Subir containers
docker-compose up -d

# Ver logs
docker-compose logs -f

# Parar containers
docker-compose down

# Resetar volumes (apaga dados)
docker-compose down -v
```

---

## 🎨 Exemplos de Uso em Entrevista

### Como Apresentar o Projeto

**"Desenvolvi o JobMatch AI, uma aplicação completa em Java Spring Boot que resolve um problema real: otimizar o processo de candidatura a vagas."**

**Principais pontos técnicos:**
1. **Backend robusto** com Spring Boot 3, implementando arquitetura em camadas
2. **Algoritmo inteligente** de matching que compara skills do perfil com requisitos da vaga
3. **Geração automática de PDFs** profissionais usando Apache PDFBox
4. **API RESTful** documentada com Swagger/SpringDoc
5. **Frontend moderno** em React com rotas e integração completa
6. **Banco PostgreSQL** com Spring Data JPA e Hibernate
7. **Docker** para facilitar deploy e desenvolvimento

**Diferenciais:**
- Não é apenas um CRUD simples
- Resolve um problema real de forma inteligente
- Código organizado e profissional seguindo padrões Spring
- Stack atual e demandada no mercado (Java + Spring + React)

---

## 🚀 Próximas Melhorias Possíveis

- [ ] Autenticação JWT com Spring Security
- [ ] Deploy na nuvem (AWS/Azure/Google Cloud)
- [ ] API de IA para resumir vagas automaticamente
- [ ] Integração com LinkedIn para importar perfil
- [ ] Dashboard com gráficos de análises
- [ ] Sistema de notificações
- [ ] Export para Word (.docx)
- [ ] Testes unitários (JUnit 5 + Mockito)
- [ ] CI/CD com GitHub Actions
- [ ] Cache com Redis

---

## 📝 Licença

Este projeto foi desenvolvido para fins educacionais e de portfólio.

---

## 👨‍💻 Autor

**João Ricardo Uzeloto Silva**
- Email: joaoricardouzelotosilva@gmail.com
- LinkedIn: [João Uzeloto](https://linkedin.com/in/joaouzeloto)
- GitHub: [joaouzeloto](https://github.com/joaouzeloto)

---

## 🤝 Contribuições

Contribuições são bem-vindas! Sinta-se à vontade para abrir issues e pull requests.

---

**⭐ Se este projeto te ajudou, considere dar uma estrela no GitHub!**
