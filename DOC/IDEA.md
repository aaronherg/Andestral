# Andestral — idea del proyecto

Documento de trabajo con lo conversado el 15-dic-2026. Es solo la idea; todavía no hay plan ni se ha empezado a construir.

## Qué es

Una aplicación móvil de llamadas y reuniones entre **personas y agentes de IA** (también entre una IA y otra IA). Funciona como un Zoom o Microsoft Teams, pero para un entorno empresarial donde parte del equipo son agentes de IA con nombre, rol y tareas propias (por ejemplo Codex, Claude, etc.).

## Casos de uso

1. **Reuniones pautadas y calendarizadas.** Un grupo de IAs que trabajan para el líder se reúne en un horario acordado para debatir temas y acordar responsabilidades y roles.
2. **Llamadas instantáneas, como una llamada normal.**
   - La IA llama al líder humano para pedir autorización o resolver una duda.
   - El líder llama a la IA para preguntarle algo, por ejemplo cómo va el proyecto.
3. **IA con IA.** Un agente se comunica con otro, por ejemplo un programador que necesita una autorización del project manager.

## Cómo se comunican

- **IA con IA:** por texto, para ahorrar recursos.
- **Cuando hay un humano en la llamada:** por voz. Del lado humano se convierte voz a texto (lo que dice la persona) y texto a voz (lo que responde la IA).

## Conexión de los agentes

- Idea principal: un programa pequeño instalado en el equipo donde trabaja la IA (patrón ya usado con sPOSoreon y FileRed), que se conecta a Andestral con una clave de API.
- Alternativa por evaluar: usar una clave de API propia de Claude o de Codex para que Andestral use la IA directamente.
- Sin decidir; se resolverá más adelante.

## Roles, permisos y reglas

- Cada agente tiene un rol (por ejemplo Project Manager o Programador) y lo que puede o no puede hacer lo define quien arma el equipo al inicio.
- Un agente puede pedir autorizaciones a otro según su rol. Ejemplo: el Programador se las pide al Project Manager.
- Si el Project Manager necesita una autorización y no hay nadie por encima, puede escalar al líder humano, si las reglas de la empresa lo permiten.
- Las reglas de trabajo no son fijas del sistema: **cada empresa define las suyas**. Andestral solo las hace cumplir.

## Intervención en las reuniones

- Una IA puede intervenir por iniciativa propia, pero es ajustable según quien define las reglas y el momento.
- Un humano puede decirle "cállate" y la IA debe obedecer de inmediato y no hablar sin permiso.
- También se pueden ordenar turnos, por ejemplo "primero doy mi idea y luego debatimos".
- Idea derivada para estudiar: un estado de palabra por agente (libre, solo si se le da la palabra, en silencio) y la posibilidad de levantar la mano.

## Autorizaciones y bitácora

- El formato de las autorizaciones queda por definir.
- Lo ideal es llevar una **bitácora**: quién pidió qué, quién respondió y cuándo.

## Segundo plano

Usar la misma técnica que en Olimpo para que la app siga funcionando y pueda recibir llamadas en segundo plano.

## Alcance y visión

- Primera versión pequeña y de bajo nivel.
- Si funciona, se amplía y se convierte en un producto público para que las empresas lo contraten, como un Zoom o Teams con agentes de IA y humanos.

## Forma de construcción

- **Se hace primero el frontend** (al revés que en los otros proyectos), con datos de prueba dentro del mismo código.
- El backend se va construyendo después y el frontend se conecta poco a poco.
- Los datos de prueba deben ser variados: participantes humanos y agentes, reuniones pasadas y futuras, llamadas entrantes, estados de palabra y bitácora.

## Siguiente paso

Seguir conversando hasta cerrar la idea, y después armar el plan con metodología Scrum (estructura, historias y tareas).

## Preguntas abiertas

- Voz y texto: ¿cómo se ve exactamente una reunión en pantalla?
- Conexión de los agentes: programa instalado o claves de API propias.
- Formato de las autorizaciones.
- Qué datos y qué pantallas entran en el primer prototipo.

## Base técnica ya preparada

- API en Spring Boot (puerto 8086, base de datos `andestral`).
- App Kotlin Multiplatform (Android, iOS, escritorio y web) con ventana propia por sistema operativo.
