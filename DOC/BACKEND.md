# Andestral

## Piezas
- **API** (`API/Andestral`, puerto 8086): módulos, agentes, voz y órdenes para los equipos.
- **App** (`APP/Andestral`): Android, escritorio y web.
- **sAndestral** (`APP/sAndestral`): programa del equipo donde los agentes trabajan.

## Cómo piensan los agentes
En Motores se elige una de dos formas:
- **Mi plan, en un equipo:** sAndestral usa Claude Code o Codex de ese equipo, con la sesión ya iniciada (Claude Pro o ChatGPT). Sin costo de API; consume los límites del plan y es para uso personal.
- **API key:** el servidor llama a Anthropic u OpenAI. Se guarda cifrada y se cobra por uso.

Lo que cada agente puede hacer sale de su rol (No / Permiso / Libre) y de su modo. Con plan, las tareas usan el programa del equipo donde está el proyecto.

## Trabajo en el código
1. Estaciones → Agregar equipo genera un código.
2. En el equipo, abrir sAndestral, escribir el código y elegir la carpeta de cada proyecto (repositorio Git).
3. En una tarea con un agente responsable, "Trabajar": el agente usa una copia aparte en la rama `andestral/tarea-N`.
4. La entrega queda para revisión; al integrar, sAndestral une la rama.

Los comandos (compilar, probar) vienen apagados en sAndestral y corren con el usuario del equipo.

## Voz
- Voz de salida: Ava (`en-US-AvaMultilingualNeural`), frase por frase.
- Por defecto usa `edge-tts` (servicio no oficial de Microsoft, puede cambiar sin aviso). Instalación en el servidor:
  `pip install --target opt/andestral/python edge-tts==7.4.2`
- Con `AZURE_SPEECH_KEY` usa Azure Speech, oficial y con la misma voz.
- Reconocimiento en el equipo: Android nativo; escritorio Vosk en español (descarga 39 MB la primera vez).

## Variables del .env
`MAIL_*` y `EMAILSEND_*` (plantillas en `resources/plantillas-correo`; sin correo los códigos salen en el log), `LUMINIS_*`, `AZURE_SPEECH_*`, `ANDESTRAL_DATOS_DEMO`.
