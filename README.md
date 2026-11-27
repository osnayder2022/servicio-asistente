# Servicio asistente clínico

API WebFlux con arquitectura hexagonal y RAG sobre `src/main/resources/corpus.txt`.

Configure una clave gratuita de Groq antes de iniciarla:

```powershell
$env:GROQ_API_KEY="su_clave"
$env:SPRING_AI_MODEL_CHAT="openai"
.\mvnw.cmd spring-boot:run
```

Consulta:

```http
POST /asistente/consulta
Content-Type: application/json

{"pregunta":"¿Qué hacer ante una sepsis?"}
```

Las preguntas sin coincidencias con el corpus devuelven explícitamente que no existe un protocolo y una lista de fuentes vacía. Las consultas relevantes sin una clave configurada responden `503`.
