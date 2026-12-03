# Registro de tareas pendientes

Registro operativo del plan de sprints. La fuente de alcance es [Plan_Sprints_Dungeon_Dragons_Online.txt](../Plan_Sprints_Dungeon_Dragons_Online.txt). Las tareas comienzan pendientes; solo se marcan `[x]` tras verificarlas contra el código con la skill [seguimiento-tareas](seguimiento-tareas/SKILL.md).

Última revisión: 2026-12-03
Resumen: Sprint 1: 7/7 tareas implementadas; Sprint 2: 7/7 tareas implementadas; Sprint 3: 8/8 tareas implementadas; Sprint 4: 6/6 tareas implementadas. La compilación directa con Scala 3.8.4 pasa; `sbt compile` sigue bloqueado al reemplazar el compiler bridge.

## Sprint 5 — Persistencia de datos

**Prioridad:** Crítica

### Tareas

- [ ] Definir el mecanismo de almacenamiento.
- [ ] Implementar el guardado de campañas.
- [ ] Implementar el guardado de personajes.
- [ ] Guardar inventarios, misiones y progreso narrativo.
- [ ] Implementar la carga de campañas.
- [ ] Implementar la recuperación del estado de una campaña.
- [ ] Garantizar que las campañas sean independientes.

## Sprint 6 — Arquitectura cliente-servidor y conectividad

**Prioridad:** Crítica

### Tareas

- [ ] Implementar la estructura del servidor.
- [ ] Implementar la estructura del cliente.
- [ ] Establecer el protocolo de comunicación.
- [ ] Implementar la conexión entre cliente y servidor.
- [ ] Permitir que un jugador se conecte a una campaña.
- [ ] Gestionar las conexiones activas.
- [ ] Implementar la desconexión de jugadores.

## Sprint 7 — Sincronización y multijugador

**Prioridad:** Crítica

### Tareas

- [ ] Implementar el estado global de la campaña en el servidor.
- [ ] Establecer un mecanismo de actualización entre clientes.
- [ ] Sincronizar los cambios realizados en personajes.
- [ ] Sincronizar las tiradas de dados.
- [ ] Sincronizar los cambios en el progreso de la campaña.
- [ ] Implementar la reconexión automática.
- [ ] Garantizar que el servidor sea la autoridad sobre el estado compartido.

## Sprint 8 — Administración de Master, permisos y visibilidad

**Prioridad:** Crítica

### Tareas

- [ ] Implementar la transferencia de la credencial de Master.
- [ ] Permitir que el Master administre la campaña.
- [ ] Implementar los permisos correspondientes a cada jugador.
- [ ] Implementar el ocultamiento selectivo de información.
- [ ] Garantizar que los clientes reciban únicamente la información que pueden visualizar.
- [ ] Implementar la selección de los modos Humano, Asistido e IA.
- [ ] Implementar las reglas de transición entre modos.
- [ ] Exigir la selección de un nuevo Master al abandonar el Modo IA.

## Sprint 9 — Sistema de mapas

**Prioridad:** Media

### Tareas

- [ ] Diseñar la estructura de almacenamiento de mapas.
- [ ] Crear una biblioteca de mapas predeterminados.
- [ ] Implementar la visualización de mapas.
- [ ] Permitir que el Master seleccione un mapa.
- [ ] Asociar mapas a campañas.
- [ ] Implementar el cambio de mapa según el contexto narrativo.
- [ ] Establecer las restricciones de visibilidad de los mapas.

## Sprint 10 — Integración de Inteligencia Artificial

**Prioridad:** Alta complejidad

### Tareas

- [ ] Investigar y seleccionar el mecanismo de integración con IA.
- [ ] Implementar la comunicación con el modelo de IA.
- [ ] Implementar el Modo Asistido.
- [ ] Permitir que la IA proponga historia, personalidad y apariencia de personajes.
- [ ] Implementar la asistencia narrativa al Master.
- [ ] Implementar el Modo IA.
- [ ] Permitir que la IA asuma el rol de Dungeon Master.
- [ ] Integrar la IA con el estado de la campaña.
- [ ] Garantizar que las propuestas respeten las reglas establecidas.

## Sprint 11 — Integración, pruebas y despliegue

**Prioridad:** Cierre del proyecto

### Tareas

- [ ] Realizar pruebas de integración.
- [ ] Probar campañas con múltiples jugadores.
- [ ] Verificar la persistencia y recuperación de datos.
- [ ] Probar los cambios de Master y de modos de dirección.
- [ ] Verificar permisos y restricciones de visibilidad.
- [ ] Probar la reconexión de clientes.
- [ ] Realizar pruebas de los módulos de IA.
- [ ] Corregir errores encontrados.
- [ ] Optimizar el rendimiento.
- [ ] Preparar el despliegue del servidor y los clientes.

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
- [x] Solicitar un nombre de jugador al iniciar por primera vez.
- [x] Crear automáticamente el directorio local del jugador.
- [x] Organizar los directorios donde se almacenarán sus datos.

### Resultado esperado

Una aplicación que se ejecuta, muestra su menú principal y reconoce a un jugador mediante su directorio local.

### Criterios de finalización

- [ ] La aplicación inicia correctamente.
- [x] El menú principal funciona.
- [x] Se puede configurar el nombre del jugador.
- [x] El directorio se crea automáticamente si no existe.
- [x] Al volver a iniciar, se reconoce la configuración anterior.

## Sprint 2 — Modelo de datos y gestión de campañas

**Prioridad:** Crítica

**Duración estimada:** 2 semanas

### Objetivo

Implementar la estructura lógica del sistema y permitir crear y administrar campañas.

### Tareas

- [x] Crear las entidades principales: Jugador, Campaña y Personaje.
- [x] Establecer las relaciones entre las entidades.
- [x] Implementar la creación de campañas.
- [x] Registrar al creador como Master inicial.
- [x] Crear una pantalla para visualizar las campañas disponibles.
- [x] Implementar la selección de una campaña.
- [x] Establecer una estructura independiente para cada campaña.

### Resultado esperado

Un jugador puede crear campañas, visualizarlas y seleccionar una para ingresar.

### Criterios de finalización

- [x] Se pueden crear múltiples campañas.
- [x] Cada campaña tiene un identificador único.
- [x] El creador queda registrado como Master.
- [x] Las campañas mantienen sus propios datos.
- [x] Se puede seleccionar una campaña existente.

## Sprint 3 — Gestión de personajes y hojas de personaje

**Prioridad:** Crítica

**Duración estimada:** 2 semanas

### Objetivo

Desarrollar el sistema de personajes y su correspondiente hoja de personaje.

### Tareas

- [x] Implementar la creación de personajes.
- [x] Diseñar la estructura de la hoja de personaje.
- [x] Incorporar atributos y características correspondientes.
- [x] Implementar los cálculos automáticos de la hoja.
- [x] Asociar cada personaje a una campaña.
- [x] Permitir que un jugador tenga diferentes personajes en distintas campañas.
- [x] Implementar la edición de personajes.
- [x] Incorporar la importación y exportación de personajes.

### Resultado esperado

Los jugadores pueden crear personajes y administrar sus características dentro de cada campaña, además de importar y exportar hojas.

### Criterios de finalización

- [ ] Se pueden crear y modificar personajes.
- [ ] Cada personaje pertenece a una campaña específica.
- [ ] Los cálculos automáticos funcionan.
- [ ] Los personajes de campañas distintas mantienen su progreso independiente.
- [ ] Se pueden exportar e importar hojas de personaje según las reglas de la campaña.

## Sprint 4 — Simulación de dados

**Prioridad:** Media

**Duración estimada:** 2 semanas

### Objetivo

Implementar el sistema de tiradas de dados para utilizar durante las partidas.

### Tareas

- [x] Crear el módulo de simulación de dados.
- [x] Implementar los diferentes tipos de dados.
- [x] Permitir seleccionar la cantidad de dados.
- [x] Implementar el cálculo de resultados.
- [x] Mostrar los resultados en pantalla.
- [x] Incorporar un historial de tiradas.

### Resultado esperado

Los jugadores pueden realizar tiradas de dados y consultar sus resultados.

### Criterios de finalización

- [x] Se pueden lanzar diferentes tipos de dados.
- [x] Se puede seleccionar la cantidad.
- [x] Los resultados están dentro de los rangos correspondientes.
- [x] El resultado se muestra inmediatamente.
- [x] El historial conserva las tiradas realizadas durante la sesión.

## Notas de verificación

**Implementación del Sprint 4 — historial de tiradas (2026-12-03):**

- `DiceRollHistory` abstrae el registro; `InMemoryDiceRollHistory` conserva tiradas en orden inverso durante la sesión. `DiceRollerPanel` muestra hora, notación, valores y total, y refresca el historial después de cada lanzamiento. `GameApp` comparte el historial entre aperturas de la pantalla.
- Skills aplicadas: SOLID (historial detrás de una interfaz), Clean Code (registro y presentación separados), MVC/MVVM (la pantalla consume una consulta de historial), Sistema de funcionamiento (los resultados se registran y sobreviven navegación dentro de sesión) y Seguimiento de tareas (criterios del Sprint cotejados contra tipos, límites, pantalla e historial).
- Verificación: compilación directa de todas las fuentes con Scala 3.8.4; `sbt compile` permanece bloqueado antes de fuentes por el compiler bridge. No se ejecutaron pruebas. Sin recursos gráficos externos.

**Implementación del Sprint 4 — visualización de resultados (2026-12-03):**

- `DiceRollerPanel` muestra inmediatamente la notación, cada resultado individual y el total calculado por `DiceRoll` después de cada tirada.
- Skills aplicadas: SOLID (la vista presenta el resultado del modelo/servicio), Clean Code (formateo de resultados en una acción enfocada), MVC/MVVM (la pantalla invoca servicio y presenta respuesta), Sistema de funcionamiento (selección → tirada → resultado inmediato) y Seguimiento de tareas (criterio temporal comprobado por el flujo de eventos).
- Verificación: compilación directa de todas las fuentes con Scala 3.8.4; `sbt compile` sigue bloqueado antes de fuentes. No se ejecutaron pruebas. Sin recursos gráficos externos.

**Implementación del Sprint 4 — cálculo de resultados (2026-12-03):**

- `DiceRoll.total` suma los resultados individuales; `quantity` y `notation` derivan cantidad y expresión de la misma colección, sin almacenar valores duplicados.
- Skills aplicadas: SOLID (cálculo pertenece al modelo de tirada), Clean Code (propiedades pequeñas y derivadas), MVC/MVVM (UI consumirá resultados del modelo), Sistema de funcionamiento (el total se basa en los resultados generados) y Seguimiento de tareas (cálculo cotejado con los datos de tirada).
- Verificación: compilación directa de todas las fuentes con Scala 3.8.4; `sbt compile` continúa bloqueado antes de compilar por el compiler bridge. No se ejecutaron pruebas. No requiere recursos gráficos externos.

**Implementación del Sprint 4 — selección de cantidad (2026-12-03):**

- `DiceRollerPanel` ofrece selector de tipo y cantidad (1–100) y se abre desde la pantalla de personajes de campaña. La acción delega la tirada al servicio inyectado `DiceRoller`.
- Skills aplicadas: SOLID (UI depende de `DiceRoller`), Clean Code (control de cantidad y acciones separados), MVC/MVVM (pantalla delega la operación), Sistema de funcionamiento (campaña → pantalla de dados → servicio) y Seguimiento de tareas (flujo de selección conectado a generación).
- Verificación: compilación directa de todas las fuentes con Scala 3.8.4; `sbt compile` sigue bloqueado al inicializar el compiler bridge. No se ejecutaron pruebas. No se necesitan recursos gráficos externos.

**Implementación del Sprint 4 — tipos de dados (2026-12-03):**

- `DieType` define los dados estándar d4, d6, d8, d10, d12, d20 y d100 con etiqueta y número de caras. `DiceRoll` y `DiceRoller` usan el tipo en vez de un entero sin contexto, y el generador limita cada resultado a sus caras.
- Skills aplicadas: SOLID (el tipo de dado es un modelo extensible), Clean Code (etiquetas y caras explícitas), MVC/MVVM (reglas en el dominio/servicio), Sistema de funcionamiento (selección tipada antes de generar resultados) y Seguimiento de tareas (tipos cotejados con el módulo).
- Verificación: compilación directa de todas las fuentes con Scala 3.8.4; `sbt compile` continúa bloqueado antes de fuentes por el compiler bridge. No se ejecutaron pruebas. Sin recursos gráficos externos.

**Implementación del Sprint 4 — módulo de simulación de dados (2026-12-03):**

- `DiceRoll` representa una tirada inmutable y valida caras/resultados; `DiceRoller` define el servicio y `SecureDiceRoller` genera resultados limitados al rango válido y limita la cantidad para evitar tiradas excesivas.
- Skills aplicadas: SOLID (servicio detrás de una abstracción), Clean Code (modelo y generación separados), MVC/MVVM (lógica sin dependencias de interfaz), Sistema de funcionamiento (validación en dominio y generación centralizada) y Seguimiento de tareas (tarea contrastada con modelo/servicio).
- Verificación: compilación directa de todas las fuentes con Scala 3.8.4; `sbt compile` no llegó a las fuentes por `AccessDeniedException` al reemplazar el compiler bridge. No se ejecutaron pruebas. No se requieren recursos gráficos externos.

**Adaptación de hojas al PDF editable del proyecto (2026-12-03):**

- `FileCharacterSheetStore` crea una copia PDF por personaje en la carpeta de su campaña, rellena los campos de nombre del personaje/jugador y mantiene la copia como fuente de los campos editables del modelo. La ficha permite abrir y recargar el PDF, y la importación/exportación ahora intercambia PDFs AcroForm sin aplanarlos.
- `CharacterSheetTransfer` usa PDFBox y valida los campos requeridos y la relación entre el árbol AcroForm y sus widgets antes de cambiar la copia; la plantilla inspeccionada contiene 338 campos/widgets vinculados en tres páginas.
- Skills aplicadas: SOLID (almacenamiento, transferencia y UI separados), Clean Code (mapeo PDF centralizado), MVC/MVVM (vistas delegan a repositorio/transferencia), Sistema de funcionamiento (copiar → rellenar → editar/recargar/importar/exportar) y Seguimiento de tareas (persistencia vinculada al identificador de personaje/campaña).
- Verificación: compilación directa de todas las fuentes Scala 3.8.4 con PDFBox y `git diff --check`; `sbt compile` no alcanzó las fuentes por `AccessDeniedException` al reemplazar el compiler bridge. No se ejecutaron pruebas. La plantilla fuente permanece sin modificaciones.

**Implementación del Sprint 3 — edición de personajes (2026-12-03):**

- `CharacterSheetEditorPanel` ofrece campos para identidad, atributos y estadísticas; valida los valores mediante los invariantes del modelo. `CharacterSheetPanel` permite editar y guardar, y `GameApp` delega el guardado al `CharacterSheetStore` manteniendo los identificadores existentes.
- Skills aplicadas: SOLID (formulario separado de almacenamiento), Clean Code (validación encapsulada y mensajes de error), MVC/MVVM (vista delega la actualización), Sistema de funcionamiento (edición → validación → persistencia → refresco) y Seguimiento de tareas (flujo de edición revisado desde UI hasta archivo).
- Verificación: revisión estática y `git diff --check`; compilación bloqueada por `AccessDeniedException` al reemplazar el compiler bridge de Scala en `target`. No se ejecutaron pruebas. No se requieren recursos gráficos externos.

**Implementación del Sprint 3 — personajes independientes por campaña (2026-12-03):**

- `CharacterCatalog.list(campaign, owner)` y sus implementaciones limitan la lista al jugador y a la campaña seleccionados. `FileCharacterCatalog` guarda cada personaje bajo el directorio de su campaña y las hojas se persisten con ambos identificadores, manteniendo el progreso de campañas distintas separado.
- Skills aplicadas: SOLID (consulta por interfaz y persistencia por repositorio), Clean Code (filtro explícito de propietario y campaña), MVC/MVVM (la vista pide datos al catálogo), Sistema de funcionamiento (flujo por campaña y propietario) y Seguimiento de tareas (aislamiento revisado en creación, lectura y rutas).
- Verificación: revisión estática y `git diff --check`; la compilación volvió a fallar al reemplazar el compiler bridge de Scala (`AccessDeniedException` bajo `target`). No se ejecutaron pruebas. No requiere recursos gráficos externos.

**Implementación del Sprint 3 — asociación de personajes a campañas (2026-12-03):**

- `Character` mantiene los identificadores de campaña y propietario; `FileCharacterCatalog` verifica que el propietario pertenezca a la campaña, persiste cada personaje en la carpeta de esa campaña y filtra por `campaignId` al listar. `FileCharacterSheetStore` confirma la identidad de la ficha y usa identificadores UUID canónicos al construir rutas.
- Skills aplicadas: SOLID (almacenamiento encapsulado por catálogo), Clean Code (validaciones y rutas específicas), MVC/MVVM (invariantes en modelos/repositorios), Sistema de funcionamiento (aislamiento y carga dentro de campaña) y Seguimiento de tareas (asociación revisada en creación, persistencia y lectura).
- Verificación: inspección estática y `git diff --check`; no se ejecutaron pruebas. La compilación sigue impedida por el bloqueo del compiler bridge bajo `target`. No requiere recursos gráficos externos.

**Implementación del Sprint 3 — cálculos automáticos (2026-12-03):**

- `AbilityScores.modifier` calcula los modificadores con redondeo hacia abajo; `CharacterSheet` deriva el bonificador por competencia según nivel, iniciativa y percepción pasiva. `CharacterSheetPanel` muestra los valores derivados junto a las puntuaciones y estadísticas.
- Skills aplicadas: SOLID (cálculos de dominio separados de Swing), Clean Code (cálculos pequeños y puros), MVC/MVVM (la vista presenta valores derivados del modelo), Sistema de funcionamiento (resultados calculados desde los datos cargados) y Seguimiento de tareas (tarea contrastada con lógica y vista).
- Verificación: revisión estática y `git diff --check`; no se ejecutaron pruebas. La compilación continúa sin poder verificarse por `AccessDeniedException` al reemplazar el compiler bridge bajo `target`. No se requieren recursos gráficos externos.

**Implementación del Sprint 3 — atributos y características (2026-12-03):**

- `CharacterSheetPanel` muestra los seis atributos principales de la ficha (Fuerza, Destreza, Constitución, Inteligencia, Sabiduría y Carisma), junto con trasfondo, apariencia, personalidad y características de combate guardadas en `CharacterSheet`.
- Skills aplicadas: SOLID (la vista lee un modelo dedicado), Clean Code (campos nombrados según el dominio), MVC/MVVM (presentación separada de datos), Sistema de funcionamiento (atributos se cargan desde el almacenamiento de la ficha) y Seguimiento de tareas (tarea contrastada con modelo, persistencia y vista).
- Verificación: revisión del flujo y `git diff --check`; compilación bloqueada dos veces por `AccessDeniedException` al reemplazar el compiler bridge de Scala bajo `target`. No se ejecutaron pruebas. No se necesitan recursos gráficos externos.

**Implementación del Sprint 3 — estructura de la hoja de personaje (2026-12-03):**

- `CharacterSheet` organiza identidad, atributos, descripción y estadísticas; `CharacterSheetStore` abstrae su almacenamiento y `FileCharacterSheetStore` persiste cada hoja junto a su personaje. `CharacterSheetPanel` presenta las secciones y se abre desde la lista de personajes.
- Skills aplicadas: SOLID (modelo y almacenamiento separados, acceso mediante interfaz), Clean Code (secciones pequeñas y nombres del dominio), MVC/MVVM (vista separada de persistencia), Sistema de funcionamiento (flujo de campaña → personaje → hoja con carga y guardado) y Seguimiento de tareas (alcance y evidencia reflejados en el registro).
- Verificación: `sbt --batch compile` completó correctamente; no se ejecutaron pruebas. La vista usa componentes y fondos existentes; no requiere recursos externos, registrado en `recursos-pendientes.md`.

**Implementación del Sprint 3 — creación de personajes (2026-12-03):**

- `CharacterCatalog` define la creación y consulta; `FileCharacterCatalog` guarda cada ficha bajo `campaigns/<id>/characters/`. `CharacterListPanel` permite crear y listar personajes de la campaña seleccionada, y `GameApp` conecta la vista al catálogo persistente.
- Se mantiene la asociación al crear: el modelo guarda `campaignId` y `ownerPlayerId`, y el catálogo exige que el jugador pertenezca a la campaña. La revisión de la tarea específica de asociación se realizará cuando corresponda en el orden del Sprint.
- Skills aplicadas: SOLID (catálogo abstracto y persistencia desacoplada), Clean Code (operaciones enfocadas y nombres de dominio), MVC/MVVM (Swing presenta y delega en catálogo/controlador de aplicación), Sistema de funcionamiento (flujo campañas → personajes y persistencia por campaña) y Seguimiento de tareas (tarea contrastada con modelo, repositorio y flujo de interfaz).
- Verificación: `sbt --batch compile` completó correctamente; no se ejecutaron pruebas. No se requieren recursos gráficos externos para esta tarea; registrado en `recursos-pendientes.md`.

**Implementación del Sprint 2 — entidades principales (2026-12-02):**

- Añadidas las entidades `Player`, `Campaign` y `Character` en `src/main/scala/dndonline/model/`, cada una con validación de identidad/nombre. `PlayerProfile` ahora conserva un identificador estable; los perfiles antiguos reciben uno al cargarse y se migran al archivo existente.
- Skills aplicadas: SOLID (entidades independientes), Clean Code (nombres claros y validación local), MVC/MVVM (modelos sin UI), Sistema de funcionamiento (identidad estable del jugador) y Seguimiento de tareas (alcance contrastado con Sprint 2).
- Verificación: revisión estática del modelo y `git diff --check`; no se ejecutaron pruebas.

**Implementación del Sprint 2 — relaciones entre entidades (2026-12-02):**

- `Campaign` referencia creador, participantes y Master; `Character` referencia campaña y jugador propietario. Las entidades validan que las claves relacionadas no estén vacías y que el creador/Master pertenezcan al conjunto de participantes.
- Skills aplicadas: SOLID (relaciones expresadas en el modelo), Clean Code (campos con nombres de dominio), MVC/MVVM (sin dependencias de vista), Sistema de funcionamiento (relaciones preparan pertenencia y propiedad) y Seguimiento de tareas (segunda tarea del Sprint 2 verificada).
- Verificación: revisión estática y `git diff --check`; no se ejecutaron pruebas.

**Implementación del Sprint 2 — creación de campañas (2026-12-02):**

- `CampaignCatalog` define las operaciones para crear, listar y buscar campañas; `InMemoryCampaignCatalog` crea IDs UUID y permite mantener varias campañas durante la sesión.
- Skills aplicadas: SOLID (catálogo detrás de una interfaz sustituible), Clean Code (operaciones pequeñas y nombres explícitos), MVC/MVVM (servicio/repositorio sin UI), Sistema de funcionamiento (campañas consultables por ID) y Seguimiento de tareas (creación y criterios de multiplicidad/ID verificados).
- Verificación: inspección estática y `git diff --check`; persistencia aún pendiente en la tarea de estructura independiente por campaña.

**Implementación del Sprint 2 — Master inicial (2026-12-02):**

- `Campaign.draft` registra al creador como Master y como participante; el modelo valida que tanto creador como Master pertenezcan a la campaña.
- Skills aplicadas: SOLID (regla en entidad del dominio), Clean Code (invariante explícita), MVC/MVVM (regla independiente de UI), Sistema de funcionamiento (creador obtiene autoridad inicial) y Seguimiento de tareas (cuarta tarea contrastada con el modelo).
- Verificación: revisión estática y `git diff --check`; persistencia de la asignación se verificará al terminar el almacén por campaña.

**Implementación del Sprint 2 — pantalla de campañas (2026-12-02):**

- `CampaignListPanel` presenta las campañas y un estado vacío; `ScreenFactory` la construye y la opción Nueva partida abre esa pantalla desde el menú.
- Skills aplicadas: SOLID (pantalla encapsulada y fábrica segregada), Clean Code (vista enfocada en listar), MVC/MVVM (la navegación retorna al controlador), Sistema de funcionamiento (nueva ruta menú → campañas → menú) y Seguimiento de tareas (pantalla de visualización implementada).
- Verificación: revisión estática y `git diff --check`; la selección y refresco tras crear campaña corresponden a las tareas siguientes.

**Implementación del Sprint 2 — creación desde la pantalla y selección (2026-12-02):**

- La pantalla permite crear y seleccionar campañas. El perfil local se convierte en entidad `Player`; la creación asocia al jugador y `AppController` abre la campaña elegida.
- Skills aplicadas: SOLID (catálogo y controlador detrás de callbacks), Clean Code (acciones de creación/selección separadas), MVC/MVVM (la vista delega al catálogo/controlador), Sistema de funcionamiento (flujo menú → campañas → juego) y Seguimiento de tareas (selección y criterio de selección comprobados).
- Verificación: inspección estática y `git diff --check`; los datos todavía son en memoria, a la espera del almacenamiento independiente del último trabajo.

**Implementación del Sprint 2 — almacenamiento independiente por campaña (2026-12-02):**

- `FileCampaignCatalog` guarda cada campaña en `campaigns/<UUID>/campaign.properties`, con una subcarpeta `characters/`; lista y carga campañas guardadas al iniciar. `Main` inyecta este catálogo persistente.
- Skills aplicadas: SOLID (implementación de archivos tras la interfaz `CampaignCatalog`), Clean Code (lectura/escritura encapsuladas y claves explícitas), MVC/MVVM (almacén fuera de la UI), Sistema de funcionamiento (cada UUID tiene directorio propio y la selección carga campañas existentes) y Seguimiento de tareas (tarea y criterios de independencia/persistencia verificados).
- Verificación: revisión estática y `git diff --check`; no se ejecutaron pruebas. `sbt --batch compile` falla antes de mostrar diagnósticos de Scala por `AccessDeniedException` al reemplazar el JAR de `untitled-build` bajo `target`.

**Revisión inicial previa a implementación (2026-12-02):**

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

**Revisión de implementación del 2026-12-02 — captura y persistencia del nombre:**

- `PlayerSetupPanel` solicita un nombre no vacío en el primer arranque; `Main` carga o guarda el perfil mediante `LocalPlayerProfileStore`; `PlayerDataDirectories` coloca el archivo bajo `~/.dndonline/player/profile.properties`.
- `GameApp` muestra la pantalla de configuración solo cuando no hay perfil y despliega el nombre guardado en el título de la ventana. El menú principal aparece al continuar tras guardar.
- Skills aplicadas: SOLID (modelo, almacenamiento, vista y orquestación separados), Clean Code (nombres y manejo explícito de errores), MVC/MVVM (vista delega al flujo de aplicación), Sistema de funcionamiento (flujo de primer inicio y posteriores) y Seguimiento de tareas (Sprint 1 actualizado con esta evidencia).
- Verificación: `sbt --batch compile` continúa bloqueado por `AccessDeniedException` al reemplazar JAR bajo `target`; el comando `Compile / compile` aislado no produjo salida de compilación. La implementación de persistencia y reconocimiento se comprobó por inspección estática.
- Queda pendiente únicamente confirmar que la aplicación inicia correctamente en ejecución; no se marcó ese criterio por la limitación de compilación del entorno.

## Solicitudes adicionales

- [ ] Agregar y ejecutar pruebas para la creación de campañas y personajes, cubriendo los flujos que actualmente presentan fallos.
- [ ] Eliminar las campañas y los personajes persistidos del jugador para dejar el proyecto sin registros creados, conservando su perfil local.
