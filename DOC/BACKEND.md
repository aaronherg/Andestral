# Andestral — plan de backend (2026-12-16)

Estándar: el de POSoreon (Controller → Service/ServiceImpl → DataSet/DAO, Parameters, Models, ApiResponse, contexto por empresa, Flyway). Sin comentarios en el código. Sin SQL en controladores.

## Etapas
1. Base: esquema V2, seguridad (registro, login, dos pasos por correo, huella con token de dispositivo, recuperación, accesos), módulos equipo, roles, reglas, motores, estaciones, proyectos, tareas, conversación, entregas, reuniones, llamadas, permisos, bitácora, ajustes, inicio. Datos iniciales al registrar una empresa.
2. App conectada: repositorios del KMP contra la API (misma interfaz), sesión guardada.
3. Motores IA (Anthropic Messages y OpenAI con respuesta en streaming), WebSocket de tiempo real, voz TTS "en-US-AvaMultilingualNeural" por frases, reconocimiento de voz (Android nativo; escritorio Vosk), interrupción al hablar.
4. Andestral Conector (programa de escritorio): se vincula con código, ejecuta Claude Code / Codex en la carpeta del proyecto, rama por tarea, entrega para revisión.

## Reglas
- Paquete com.gooservis.andestral, puerto 8086, BD andestral, .env en API/Andestral/opt/andestral/.env (no imprimir secretos).
- No tocar VPS. No hacer push (sin remoto); commit local al cerrar cada etapa verificada.
