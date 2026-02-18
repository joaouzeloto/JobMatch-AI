# 🎯 JobMatch AI

Sistema inteligente que usa IA para otimizar o processo de candidatura a vagas — do currículo ao PDF adaptado.

## 🤖 O que a IA faz

- **Importa o currículo**: envie um PDF e o Gemini extrai automaticamente nome, contatos, experiências, formação, projetos e skills categorizadas por área
- **Importa a vaga pelo link**: cole uma URL do LinkedIn, Gupy, Catho ou InfoJobs e os dados da vaga são preenchidos automaticamente
- **Analisa compatibilidade**: compara perfil e vaga com entendimento de contexto, retornando score técnico, comportamental e geral com um parecer sobre pontos fortes e gaps
- **Gera currículo adaptado**: cria um PDF com o objetivo profissional reescrito pela IA em primeira pessoa, alinhado especificamente àquela vaga

## 🛠️ Stack

| Camada | Tecnologia |
|--------|-----------|
| Backend | Java 21 + Spring Boot 3.2 |
| Frontend | React 18 + Vite |
| Banco de dados | PostgreSQL (Docker) |
| IA | Google Gemini API |
| Geração de PDF | Apache PDFBox |
| ORM | Spring Data JPA + Hibernate |

## ⚙️ Como rodar

### Pré-requisitos
- Java 21+
- Node.js 18+
- Docker
- Chave da [Gemini API](https://aistudio.google.com/)

### 1. Banco de dados
```bash
docker-compose up -d
```

### 2. Backend

Copie o arquivo de configuração e preencha com suas credenciais:
```bash
cp backend/src/main/resources/application.properties.example \
   backend/src/main/resources/application.properties
```

```bash
cd backend
./mvnw spring-boot:run
```

API disponível em `http://localhost:8080`  
Swagger em `http://localhost:8080/swagger-ui.html`

### 3. Frontend
```bash
cd frontend
npm install
npm run dev
```

Frontend disponível em `http://localhost:3000`

## 📂 Estrutura

```
JobMatchAI-Spring/
├── backend/src/main/java/com/jobmatch/api/
│   ├── controller/        # Endpoints REST
│   ├── service/           # Lógica de negócio + integrações Gemini
│   ├── model/             # Entidades JPA
│   ├── dto/               # Data Transfer Objects
│   └── repository/        # Repositórios JPA
├── frontend/src/
│   ├── pages/             # Páginas React
│   ├── components/        # Componentes reutilizáveis
│   └── services/          # Cliente HTTP (Axios)
└── docker-compose.yml
```

## 🔧 Variáveis de configuração

```properties
spring.datasource.url=
spring.datasource.username=
spring.datasource.password=
gemini.api.key=
gemini.rate-limit.daily=1000
gemini.rate-limit.file=gemini_usage.txt
```

## 👨‍💻 Autor

**João Ricardo Uzeloto Silva**  
[LinkedIn](https://linkedin.com/in/joaouzeloto) · [GitHub](https://github.com/joaouzeloto) · joaoricardouzelotosilva@gmail.com
