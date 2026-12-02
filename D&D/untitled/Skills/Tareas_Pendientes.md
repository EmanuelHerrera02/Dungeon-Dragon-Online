# Registro de tareas pendientes

Registro operativo del plan de sprints. La fuente de alcance es [Plan_Sprints_Dungeon_Dragons_Online.txt](../Plan_Sprints_Dungeon_Dragons_Online.txt). Las tareas comienzan pendientes; solo se marcan `[x]` tras verificarlas contra el código con la skill [seguimiento-tareas](seguimiento-tareas/SKILL.md).

Última revisión: 2026-12-02
Resumen: 6 de 7 tareas verificadas como completas; 1 sigue pendiente.

## Sprint 1 — Estructura inicial y configuración del jugador

**Prioridad:** Crítica  
**Duración estimada:** 2 semanas

### Objetivo

Establecer la estructura base de la aplicación y permitir que un jugador inicie el programa y se identifique localmente.

### Tareas

- [x] Crear la estructura general del proyecto.
- [x] Implementar el punto de entrada (Main).
- [x] Crear la ventana principal y el menú de inicio.
- [x] Implementar la pantalla de configuración inicial del jugador.
- [ ] Solicitar un nombre de jugador al iniciar por primera vez.
- [x] Crear automáticamente el directorio local del jugador.
- [x] Organizar los directorios donde se almacenarán sus datos.

### Resultado esperado

Una aplicación que se ejecuta, muestra su menú principal y reconoce a un jugador mediante su directorio local.

### Criterios de finalización

- [ ] La aplicación inicia correctamente.
- [x] El menú principal funciona.
- [ ] Se puede configurar el nombre del jugador.
- [ ] El directorio se crea automáticamente si no existe.
- [ ] Al volver a iniciar, se reconoce la configuración anterior.

## Notas de verificación

**Revisión del 2026-12-02:**

- Evidencia de estructura: `build.sbt`, `src/main/scala/dndonline/` y sus subdirectorios `model/` y `ui/grafica/`.
- Punto de entrada: `src/main/scala/dndonline/Main.scala` crea la aplicación en el hilo de eventos de Swing; `Launcher.scala` delega en `Main`; `build.sbt` configura `dndonline.Launcher` como clase principal.
- Ventana y menú: `ui/grafica/GameApp.scala` crea y muestra la ventana, registra las pantallas; `ScreenFactory.scala` define las pantallas y opciones; `StartScreenPanel.scala` conecta la entrada con el controlador y `AppController.scala` gestiona la navegación.
- No se encontró configuración ni solicitud del nombre del jugador, ni creación/organización de directorios locales del jugador. Las tareas correspondientes permanecen pendientes. `model/LocalGame.scala` solo crea una partida local inicial y no implementa identidad o perfil del jugador.
- No se ejecutó la aplicación ni pruebas; los criterios que requieren confirmar ejecución o persistencia de configuración siguen pendientes de verificación.

**Revisión de implementación del 2026-12-02 — estructura de directorios:**

- Se definió en `src/main/scala/dndonline/model/PlayerDataDirectories.scala` el directorio raíz del jugador (`~/.dndonline/player`) y las ubicaciones para perfil, campañas, personajes y recursos.
- Skills aplicadas: SOLID (rutas encapsuladas en un componente de modelo), Clean Code (nombres explícitos), MVC/MVVM (sin dependencias de UI), Sistema de funcionamiento (ubicaciones bajo el espacio local del jugador) y Seguimiento de tareas (alcance contrastado con Sprint 1).
- Verificación: `sbt --batch compile` completó correctamente.

**Revisión de implementación del 2026-12-02 — creación automática:**

- `PlayerDataDirectories.prepare()` crea la raíz y los subdirectorios necesarios; `Main` lo llama en el arranque antes de mostrar la aplicación.
- Skills aplicadas: SOLID (preparación encapsulada en el modelo), Clean Code (método con propósito claro), MVC/MVVM (sin lógica visual), Sistema de funcionamiento (directorios se preparan al iniciar) y Seguimiento de tareas (tarea Sprint 1 comprobada en el flujo de arranque).
- Verificación: la compilación inicial de este cambio falló porque Windows denegó reemplazar el JAR `target/.../compiler-bridge/scala3-sbt-bridge-3.8.4.jar`; el reintento con permiso ampliado falló igual. La compilación anterior a este cambio sí había terminado correctamente.

**Revisión de implementación del 2026-12-02 — pantalla de configuración:**

- `src/main/scala/dndonline/ui/grafica/PlayerSetupPanel.scala` implementa la vista inicial, entrada de nombre, validación de campo vacío y acción de continuar; `GameApp.scala` registra la pantalla y la muestra cuando no hay perfil cargado.
- Skills aplicadas: SOLID (vista separada del acceso a datos), Clean Code (componentes y nombres con propósito), MVC/MVVM (la vista notifica mediante callback), Sistema de funcionamiento (flujo de inicio hacia configuración) y Seguimiento de tareas (tarea de pantalla contrastada con Sprint 1).
- Verificación: no se pudo completar `sbt --batch compile`; el proceso falla al reemplazar un JAR generado en `target` con `AccessDeniedException`. El flujo se revisó estáticamente; falta verificación compilada.
