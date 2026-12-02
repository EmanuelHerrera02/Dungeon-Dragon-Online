---
name: seguimiento-tareas
description: Revisa el registro de tareas pendientes de este proyecto contra el código y actualiza su estado solo cuando exista evidencia verificable.
---

# Seguimiento de tareas del proyecto

Usa esta skill cuando se solicite revisar el avance o actualizar las tareas pendientes de Dungeon & Dragons Online.

## Documentos de referencia

- [Tareas_Pendientes.md](../Tareas_Pendientes.md): registro vivo de tareas, una casilla por tarea.
- [Plan_Sprints_Dungeon_Dragons_Online.txt](../../Plan_Sprints_Dungeon_Dragons_Online.txt): fuente original de alcance, objetivos y criterios de finalización.
- El código y los recursos del repositorio: evidencia de implementación.

El registro y el plan son los dos documentos de planificación que deben mantenerse en correspondencia; el código se inspecciona para validar el estado real.

## Procedimiento

1. Lee el registro completo y el plan original. Conserva el alcance y la agrupación por sprint; si el plan contiene una tarea que falta en el registro, añádela como pendiente.
2. Inspecciona el código relevante para cada tarea. Sigue los flujos desde la interfaz/entrada hasta la lógica y persistencia cuando corresponda. Usa búsquedas específicas y lee los archivos implicados; no asumas que una clase o nombre de archivo prueba que la funcionalidad está terminada.
3. Marca `[x]` únicamente si la funcionalidad está implementada y el código aporta evidencia suficiente para el resultado solicitado. Para tareas cuyo criterio sea comportamiento ejecutable, usa pruebas existentes o ejecución cuando sea razonable y está autorizado. No agregues ni ejecutes pruebas salvo que el usuario lo pida.
4. Si la evidencia es parcial, contradictoria o no permite comprobar el comportamiento, deja `[ ]` y anota brevemente la duda en `Notas de verificación` o junto a la tarea. No declares completa una tarea por documentación, scaffolding, nombres o implementación incompleta.
5. Si una tarea está hecha, cambia su casilla a `[x]`. Si sigue pendiente, conserva `[ ]`. No reinicies estados ya marcados sin revisar evidencia actual.
6. Actualiza el registro con fecha de revisión, resumen breve y referencias a rutas/archivos relevantes. Mantén el plan original sin modificar, salvo solicitud expresa del usuario.
7. Al informar el resultado, resume cuántas tareas quedaron completas y pendientes, destaca cambios y señala las tareas que no pudieron verificarse.

## Límites

- No edites código como parte de una revisión de avance, salvo que el usuario también haya pedido implementar o corregir tareas.
- No infieras tareas nuevas fuera del plan y del alcance expresado por el usuario; registra las discrepancias para revisión.
- Mantén todas las tareas pendientes visibles. La falta de evidencia significa pendiente, no completada.
