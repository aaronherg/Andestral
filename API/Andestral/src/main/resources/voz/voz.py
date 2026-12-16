import asyncio
import base64
import json
import sys

import edge_tts


async def atender(pedido):
    try:
        audio = bytearray()
        async for parte in edge_tts.Communicate(pedido["texto"], pedido["voz"], rate=pedido.get("velocidad", "+0%")).stream():
            if parte["type"] == "audio":
                audio.extend(parte["data"])
        respuesta = {"id": pedido["id"], "audio": base64.b64encode(bytes(audio)).decode("ascii")}
    except Exception as error:
        respuesta = {"id": pedido["id"], "error": type(error).__name__}
    sys.stdout.write(json.dumps(respuesta) + "\n")
    sys.stdout.flush()


async def principal():
    ciclo = asyncio.get_running_loop()
    tareas = set()
    while True:
        linea = await ciclo.run_in_executor(None, sys.stdin.buffer.readline)
        if not linea:
            break
        tarea = asyncio.create_task(atender(json.loads(linea.decode("utf-8"))))
        tareas.add(tarea)
        tarea.add_done_callback(tareas.discard)


asyncio.run(principal())
