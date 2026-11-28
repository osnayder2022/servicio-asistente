# ADR 0001 Arquitectura del asistente clínico

## Estado

Aceptado.

## Contexto

El servicio debe responder consultas clínicas únicamente con base en el corpus local de protocolos. La generación se apoya en un proveedor LLM externo, por lo que la solución debe proteger el dominio de detalles de infraestructura y degradarse de forma segura cuando el proveedor no esté disponible.

## Decisión

Se adopta una arquitectura hexagonal con Spring WebFlux, Spring AI y Groq.

- La capa `domain` contiene los modelos de respuesta y fragmentos de protocolo.
- La capa `application` define el caso de uso de consulta y los puertos para recuperación de protocolos y generación de respuesta.
- La capa `infrastructure` implementa el API REST, la recuperación del archivo `corpus.txt`, el adaptador Groq y las configuraciones operativas.
- El recuperador RAG filtra el corpus antes de llamar al LLM. Si no encuentra un protocolo relevante, responde exactamente que no existe un protocolo disponible y no genera contenido clínico.
- Groq se integra mediante el cliente compatible con OpenAI de Spring AI. La clave, URL base y modelo se suministran por variables de entorno; la clave no se versiona.
- Las llamadas al LLM se protegen con Resilience4j Circuit Breaker. El circuito se abre cuando falla al menos el 50 % de un mínimo de tres llamadas dentro de una ventana de cuatro y permanece abierto 30 segundos. El fallback devuelve HTTP 503 con un mensaje explícito.
- La aplicación se distribuye como contenedor Docker y cuenta con manifiestos Kubernetes para Deployment, Service, Ingress y Secret dentro del namespace `vidacruz-prod`.

## Consecuencias

### Positivas

- El dominio no depende de HTTP, Groq ni Kubernetes.
- Las respuestas sin respaldo documental no generan recomendaciones clínicas.
- La indisponibilidad del LLM no bloquea el servicio ni produce respuestas inventadas; el cliente recibe un 503 claro.
- El proveedor LLM puede reemplazarse implementando el puerto `GeneradorRespuestaPort`.
- El despliegue local, contenerizado y en Kubernetes usa la misma configuración por variables de entorno.

### Negativas

- La recuperación léxica del corpus requiere mantener términos y umbrales adecuados al contenido disponible.
- Las consultas con protocolo relevante dependen de la disponibilidad, cuota y latencia de Groq.
- El estado del Circuit Breaker es local a cada réplica; no se comparte entre pods.
- El Ingress, la imagen de contenedor y el Secret deben adaptarse al registro, dominio y mecanismo de secretos del entorno de destino.

## Alternativas descartadas

- Consultar directamente al LLM sin recuperación del corpus: no garantiza trazabilidad ni evita contenido clínico no respaldado.
- Acoplar el cliente Groq al caso de uso: dificulta pruebas y sustituir el proveedor.
- Omitir Circuit Breaker: los fallos repetidos del proveedor consumirían recursos y degradarían la experiencia del API.
