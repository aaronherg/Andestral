# Andestral: estado del proyecto (17-dic-2026)

Punto de retoma. La idea está en `IDEA.md` y la parte técnica del servidor en `BACKEND.md`.

## Qué existe

| Pieza | Ruta | Puerto / notas |
|---|---|---|
| API | `API/Andestral` | Spring Boot 4.1, Java 17, MariaDB (BD `andestral`), Flyway V1 a V6, puerto 8086 |
| App | `APP/Andestral` | Kotlin Multiplatform con Compose: Android, escritorio, web, iOS. Paquete `com.gooservis.andestral` |
| sAndestral | `APP/sAndestral` | Programa Swing para el equipo donde trabajan los agentes |
| Despliegue | `Project 10 - Andestral/Despliegues/1.0.1` | `sAndestral.jar` y `sAndestral.bat` (fuera del repositorio) |

El repositorio no tiene remoto: solo commits locales. El `.env` se versiona.

## Cómo se arranca

- API: `cd API/Andestral` y `mvn spring-boot:run`. Necesita MariaDB encendida en el 3306.
- App de escritorio: `cd APP/Andestral` y `./gradlew :desktopApp:hotRun --auto`.
- App en teléfono Android: `BASE_URL_API1` en `di/Network.kt` apunta a la IP de la PC (`http://192.168.1.7:8086`). Debe estar en la misma Wi-Fi y, si la IP cambia, hay que recompilar. APK: `./gradlew :androidApp:assembleDebug` e instalar con `adb install -r`. `red.xml` permite http a esa IP.
- sAndestral: lo abre el usuario en el equipo de trabajo. Usa `http://localhost:8086`.

## Cómo piensa un agente

- **Mi plan, en un equipo:** sAndestral ejecuta Claude Code o Codex con la sesión ya iniciada en esa PC (Claude Pro, ChatGPT). Es el modo que usa Aaron. Uso personal.
- **API key:** el servidor llama a Anthropic u OpenAI. Probado solo con el plan; no hay ninguna key real cargada.
- Cada agente tiene rol (No / Permiso / Libre por acción), modo, motor, modelo, esfuerzo y voz propia (25 voces, exclusivas por agente).

## Lo que funciona (probado)

- Registro, login, 2FA, correos en HTML con estilo de dibujo (SMTP Gmail; respaldo EmailSend).
- Tiempo real por Luminis (app y sAndestral conectados).
- Chat del proyecto: el agente crea tarea, la pasa a En curso, trabaja en la carpeta del proyecto y la cierra. Sin revisión obligatoria trabaja directo; con revisión usa una rama `andestral/tarea-N` y entrega para aprobar.
- Equipo autónomo: el Project Manager reparte (herramienta `encargar`), los demás trabajan solos; comprobado de punta a punta en 66 s. Hasta 6 rondas por hora y 4 encargos por ronda; revisión de pendientes cada 3 minutos.
- Llamada entrante: el agente llama al líder, con timbre de 60 s, una cada 10 minutos, respetando "No molestar" y registrando la perdida.
- Voz: frase por frase, velocidad 1,5x (`ANDESTRAL_VOZ_VELOCIDAD=+50%`), primera frase en unos 3 a 3,5 s con Claude (Codex unos 7 s). Entrada: Android nativo; escritorio Vosk.
- Pastilla "N trabajando" (tocar para ver el detalle, cerrar con la X). Verificada solo por instalación; falta mirarla en el teléfono.

## Permisos: lo último que se arregló

Aaron aprobaba y los agentes pedían más sin hacer nada. Causas y arreglo (código listo, **sin commit ni probar contra el equipo real**):

1. El detector de borrado tomaba el "del" español (como en "carpeta del proyecto") por el comando `del`, y todo pedía permiso "Borrar o quitar algo". Ahora `pideBorrar` solo reacciona a verbos reales (borrar, eliminar, apagar o reiniciar el equipo, delete, rm...) e ignora negaciones ("sin borrar", "no borres"). Para comandos, `comandoDelicado` incluye `shutdown`.
2. Aprobar no ejecutaba nada: en llamada el pedido cortaba la acción y el agente reformulaba la orden, con lo que el permiso nuevo no coincidía. Ahora, en llamada, el agente deja el pedido, queda esperando en segundo plano y, al aprobarlo, ejecuta la misma acción y publica el resultado en el chat.
3. Se reutiliza un pedido pendiente igual y, en llamada, no se crean pedidos repetidos del mismo tipo.

Prueba hecha: un solo pedido, la aprobación se registra. Falta ver el borrado ejecutándose tras aprobar (la estación de prueba tenía los comandos apagados). El permiso #19 de Roberto (Apagar.bat) quedó pendiente de antes: negarlo o ignorarlo.

## Datos de Aaron en la BD (empresa 1)

- Proyecto 4 "PRUEBA", carpeta `C:\Users\PC\Desktop\Agentes de AI`, sin revisión obligatoria, equipo autónomo.
- Agentes: Gonzalo (Programador), Paula (Documentador), Roberto (Project Manager). Motor Claude con acceso Plan. Se quitaron los 6 agentes de ejemplo.
- Sus roles están en "Puede" para casi todo; para que pidan permiso hay que poner "Pide permiso" en el rol.
- Borrar siempre las cuentas de prueba `humo%` que se creen en pruebas.

## Sin probar o sin hacer

- Micrófono: callarse al hablar el humano, interrupciones, retomar reunión y llamada.
- Reuniones más cortas, voz a 1,5x escuchada, pantallas en el teléfono.
- Motor por API key real (Anthropic y OpenAI).
- Ajustes que todavía no hacen nada: WhatsApp, micrófono apagado, subtítulos, recordatorio, idioma.
- El límite de gasto solo aplica a Claude por API.
- La voz no existe en web ni iOS.
- Con Codex, "apagar comandos" solo se le pide; puede ejecutar dentro de su sandbox.
- Crear una key de Luminis solo con permiso `conectar` (hoy se usa la misma con todos los permisos).

## Reglas de trabajo con Aaron

- Responder en español. Cerrar cada cambio con las tres líneas: Andestral Backend, Andestral KMP, sAndestral (Sí/No); sAndestral lo abre él.
- Sin comentarios en el código. Nada de SQL en controladores (Controller, Service, DAO).
- No imprimir secretos del `.env`. No tocar el VPS sin permiso.
- Cerrar solo los procesos que yo inicie, por su PID.
- Diseño: estilo dibujo a lápiz, poco saturado.
