# Servicio asistente clínico

API REST reactiva para consultar protocolos clínicos mediante RAG (Retrieval-Augmented Generation). Usa Spring WebFlux, Spring AI y Groq.

## Arquitectura

El proyecto sigue arquitectura hexagonal:

- `domain`: modelos del negocio (`RespuestaAsistente`, `FragmentoProtocolo`).
- `application`: caso de uso y puertos de entrada/salida.
- `infrastructure`: controlador REST, recuperación del corpus y adaptador Groq.

El corpus está en `src/main/resources/corpus.txt`. Antes de consultar el LLM, el recuperador busca protocolos relevantes. Si no los encuentra, responde sin generar contenido clínico.

## API

`POST /asistente/consulta`

```json
{
  "pregunta": "¿Cuándo se administra el primer antibiótico en sepsis?"
}
```

Respuesta con protocolo:

```json
{
  "respuesta": "...",
  "fuentes": [
    {
      "protocolo": "PROTO-002",
      "seccion": "Sepsis, identificación temprana (qSOFA)"
    }
  ]
}
```

Si no existe contexto en el corpus:

```json
{
  "respuesta": "No existe un protocolo disponible para la pregunta realizada.",
  "fuentes": []
}
```

## Configuración de Groq

Copie `contenerizacion/.env.example` como `contenerizacion/.env` y defina su clave:

```env
GROQ_API_KEY=gsk_su_clave
GROQ_BASE_URL=https://api.groq.com/openai
GROQ_MODEL=llama-3.3-70b-versatile
```

No incluya `/v1` en `GROQ_BASE_URL`: Spring AI agrega ese segmento al construir la URL de chat.
El archivo `.env` está excluido de Git y debe crearlo y configurando con las variable que se encuentran 
a continuación.

## Ejecución local

En PowerShell:

```powershell
$env:GROQ_API_KEY="gsk_su_clave"
$env:SPRING_AI_MODEL_CHAT="openai"
.\mvnw.cmd spring-boot:run
```

El servicio queda disponible en `http://localhost:8080`.

## Contenedores

Requiere Docker Desktop y Docker Compose v2. Desde la raíz del repositorio:

```bash
bash contenerizacion/levantar.sh
```

El script compila el proyecto, construye la imagen, recrea el contenedor y publica el puerto `8080`.

## Pruebas

```powershell
.\mvnw.cmd test
```

La suite cubre recuperación del corpus y los escenarios REST de crisis hipertensiva, sepsis y pregunta sin protocolo.
