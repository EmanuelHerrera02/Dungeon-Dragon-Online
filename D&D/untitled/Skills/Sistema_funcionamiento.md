# 🏗️ SKILL: ANÁLISIS DETALLADO DEL COMPORTAMIENTO DE CAPAS

## Propósito de la Skill

Documentar de manera exhaustiva cómo se comporta cada capa arquitectónica del proyecto "D&D Online" 
en su estado ACTUAL y cómo debería comportarse según principios SOLID, Clean Code y patrones MVC/MVVM.

Esta skill sirve como referencia de diseño y validación de la arquitectura del proyecto.

---

## CAPA 1: VIEW (Capa de Presentación)

### 📊 Estado Actual

La capa View está relativamente bien desarrollada con estructura Swing (javax.swing) en Scala.

#### Archivos Principales:
- **GameApp.scala**: Ventana principal (JFrame), punto de entrada de la GUI
- **ScreenManager.scala**: Gestor de pantallas, cambio entre vistas
- **ScreenPanel.scala**: Componente base para pantallas (105 líneas, múltiples responsabilidades)
- **StartScreenPanel.scala**: Pantalla de inicio con animaciones
- **ScreenFactory.scala**: Factory pattern para crear pantallas
- **ScreenLayout.scala**: Definición de layouts de componentes
- **ButtonStyler.scala**: Estilos y creación de botones
- **BackgroundRenderer.scala**: Renderizado de fondos
- **OpacityAnimation.scala**: Animaciones de opacidad

#### Comportamiento Actual de View:

1. **Responsabilidades Ejecutadas**:
   - ✅ Crear componentes visuales (botones, paneles, etiquetas)
   - ✅ Aplicar estilos y temas
   - ✅ Cambiar entre pantallas
   - ✅ Renderizar fondos e imágenes
   - ✅ Manejar animaciones de UI
   - ✅ Capturar eventos de usuario (clicks en botones)

2. **Flujo de Datos Actual**:
   ```
   Usuario (Click en Botón)
        ↓
   ButtonListener/ActionListener
        ↓
   ScreenManager.switchScreen()
        ↓
   Genera nueva ScreenPanel
        ↓
   Pinta componentes en pantalla
   ```

3. **Interacciones Actuales**:
   - ScreenManager mantiene referencia a todas las pantallas
   - Cada ScreenPanel renderiza su contenido y componentes
   - ButtonStyler aplica estilos consistentes
   - BackgroundRenderer maneja fondos reutilizables

#### Comportamiento Ideal de View:

1. **Responsabilidades que Debería Tener**:
   - ✅ (IGUAL) Crear componentes visuales
   - ✅ (IGUAL) Aplicar estilos y temas
   - ✅ (IGUAL) Cambiar entre pantallas
   - ✅ (IGUAL) Renderizar fondos
   - ✅ (IGUAL) Manejar animaciones
   - ❌ (ELIMINAR) NO debería procesar lógica de negocio
   - ❌ (ELIMINAR) NO debería manejar persistencia
   - ❌ (ELIMINAR) NO debería instantiar Modelos directamente
   - ✅ (AGREGAR) Notificar a Controllers sobre acciones del usuario

2. **Patrón de Comunicación Ideal (Observer/MVC)**:
   ```
   Usuario (Click)
        ↓
   View → genera evento
        ↓
   Controller (escucha evento)
        ↓
   Controller → solicita cambios al Model
        ↓
   Model → notifica cambios
        ↓
   View (se actualiza automáticamente)
   ```

#### Problemas Identificados en View:

| Problema | Ubicación | Severidad | Impacto |
|----------|-----------|-----------|---------|
| God Class (105 líneas) | ScreenPanel | 🔴 CRÍTICO | Difícil mantener, múltiples responsabilidades |
| Código duplicado | ScreenPanel + StartScreenPanel | 🟡 ALTO | Inconsistencia, mantenimiento |
| Dependencias circulares | ScreenManager ↔ Screen* | 🟡 ALTO | Acoplamiento fuerte |
| Eventos sin consumidor | Click en botón | 🟡 ALTO | Lógica de negocio sin procesar |
| Hardcoded styling | ButtonStyler | 🟡 ALTO | Difícil cambiar temas |

---

## CAPA 2: CONTROLLER (Capa de Control)

### 📊 Estado Actual

**CASI INEXISTENTE** - Solo existe AppController.scala con funcionalidad parcial.

#### Archivo Principal:
- **AppController.scala**: Interface y implementación básica

#### Comportamiento Actual de Controller:

1. **Responsabilidades Ejecutadas**:
   - ✅ Definir interfaz de acciones disponibles
   - ❌ NO maneja eventos reales
   - ❌ NO comunica con Model
   - ❌ NO actualiza View
   - ❌ NO procesa lógica de negocio

2. **Flujo Actual**:
   ```
   Click en botón "Empezar"
        ↓
   AppController.startGame() → JOptionPane.showMessageDialog()
        ↓
   Fin (nada sucede en el juego)
   ```

#### Comportamiento Ideal de Controller:

1. **Responsabilidades que Debería Tener**:
   - ✅ (AGREGAR) Escuchar eventos de View
   - ✅ (AGREGAR) Traducir eventos a comandos de negocio
   - ✅ (AGREGAR) Solicitar cambios al Model
   - ✅ (AGREGAR) Coordinar operaciones entre capas
   - ✅ (AGREGAR) Manejar validaciones de entrada
   - ✅ (AGREGAR) Orquestar transiciones de pantalla

2. **Controllers Necesarios en el Proyecto**:

   **MenuController**:
   - Maneja eventos del menú principal
   - Valida selección de personaje
   - Inicia el juego
   - Maneja carga de partidas guardadas
   - Procesa salida de la aplicación

   **GameController**:
   - Procesa comandos de movimiento del jugador
   - Maneja combates contra enemigos
   - Procesa uso de objetos
   - Coordina cambios de nivel/mazmorras
   - Actualiza estado del juego

3. **Flujo Ideal de Control**:
   ```
   Usuario (Click "Empezar Juego")
        ↓
   View.ButtonListener notifica
        ↓
   MenuController.onStartGameClicked()
        ↓
   Valida datos del usuario
        ↓
   Llama GameModel.initializeGame(character)
        ↓
   GameModel cambia estado interno
        ↓
   GameModel notifica cambios (Observer)
        ↓
   View se actualiza automáticamente
        ↓
   Pantalla cambia a GameScreen
   ```

#### Problemas Identificados en Controller:

| Problema | Impacto |
|----------|---------|
| No existe lógica real | Aplicación no hace nada |
| No hay comunicación con Model | Model aislado de View |
| Solo JOptionPane.show() | No hay transiciones reales |
| Sin validación de entrada | Aplicación frágil |

---

## CAPA 3: MODEL (Capa de Lógica de Negocio)

### 📊 Estado Actual

**NO EXISTE** - Vacío completo. No hay entidades de dominio ni lógica de negocio.

#### Archivos Necesarios (No existen):
- GameModel.scala
- Character.scala
- Dungeon.scala
- Room.scala
- Monster.scala
- GameService.scala

#### Comportamiento Actual de Model:

```
[VACÍO COMPLETO]
```

#### Comportamiento Ideal de Model:

1. **Responsabilidades que Debería Tener**:
   - ✅ Mantener estado del juego
   - ✅ Ejecutar lógica de reglas del juego
   - ✅ Validar acciones del jugador
   - ✅ Calcular consecuencias de acciones
   - ✅ Notificar cambios de estado
   - ✅ Gestionar persistencia (vía Repository)

2. **Entidades Principales Necesarias**:

   **Character.scala** (Personaje del jugador):
   - Mantiene atributos: nivel, vida, mana, habilidades
   - Calcula daño en combate
   - Valida aprendizaje de hechizos
   - Maneja experiencia y subidas de nivel

   **Dungeon.scala** (Mazmorra con habitaciones):
   - Contiene lista de rooms
   - Gestiona posición actual del jugador
   - Valida movimientos entre rooms
   - Carga enemigos y objetos de cada room

   **Monster.scala** (Enemigo):
   - Mantiene vida y poder de ataque
   - Calcula daño de contraataque
   - Genera botín al ser derrotado
   - Valida si está vivo o muerto

   **Room.scala** (Habitación de mazmorra):
   - Contiene lista de monstruos
   - Contiene objetos interactuables
   - Define conexiones a otras rooms
   - Mantiene descripción de la zona

   **GameModel.scala** (Orquestador de lógica):
   - Coordina estado del personaje y mazmorra
   - Procesa acciones del jugador
   - Genera eventos de cambio de estado
   - Notifica a observadores (Controllers)

3. **Flujo Ideal de Datos en Model**:
   ```
   GameModel.playerMove(Direction.North)
        ↓
   Valida: ¿Puede moverse el jugador?
        ↓
   Sí → Actualiza posición del personaje
        ↓
   Genera evento: PlayerMoved
        ↓
   Notifica a Observers (Controller/View)
        ↓
   Carga nueva Room
        ↓
   Genera evento: RoomLoaded con monstruos, objetos
   ```

#### Problemas Identificados en Model:

| Problema | Impacto |
|----------|---------|
| No existe | Juego no tiene lógica |
| Sin entidades de dominio | No se puede representar estado |
| Sin validaciones | Cualquier acción es posible |
| Sin persistencia | No se puede guardar/cargar |

---

## CAPA 4: REPOSITORY / SERVICE (Acceso a Datos)

### 📊 Estado Actual

**NO EXISTE** - No hay acceso a datos, persistencia ni servicios.

#### Archivos Necesarios (No existen):
- GameRepository.scala
- CharacterRepository.scala
- DungeonRepository.scala
- GameService.scala
- SaveGame.scala

#### Comportamiento Ideal de Repository/Service:

1. **GameRepository** (Abstracción de persistencia):
   - Interface para guardar/cargar partidas
   - Abstrae detalles de almacenamiento (archivo, BD, etc.)
   - Maneja serialización de datos

2. **GameService** (Orquestador de lógica de negocio):
   - Coordina entre Controllers, Model y Repository
   - Implementa reglas de negocio complejas
   - Maneja transacciones de guardado

3. **Flujo Ideal de Persistencia**:
   ```
   Usuario: "Guardar Juego"
        ↓
   MenuController.onSaveClicked()
        ↓
   GameService.saveCurrentGame("slot1")
        ↓
   GameRepository.saveGame(SaveGame(...))
        ↓
   Serializa a JSON y guarda en disco
        ↓
   Retorna confirmación
        ↓
   View muestra: "Juego guardado"
   ```

---

## 📈 MATRIZ DE RESPONSABILIDADES POR CAPA

| Responsabilidad | View | Controller | Model | Repository |
|-----------------|------|------------|-------|------------|
| Crear componentes visuales | ✅ | ❌ | ❌ | ❌ |
| Aplicar estilos | ✅ | ❌ | ❌ | ❌ |
| Escuchar eventos usuario | ✅ | ✅ | ❌ | ❌ |
| Validar lógica de negocio | ❌ | ❌ | ✅ | ❌ |
| Calcular consecuencias | ❌ | ❌ | ✅ | ❌ |
| Persisti en disco | ❌ | ❌ | ❌ | ✅ |
| Orquestar operaciones | ❌ | ✅ | ❌ | ❌ |
| Actualizar UI | ✅ | ❌ | ❌ | ❌ |

---

## 🔄 FLUJO COMPLETO DE INTERACCIÓN IDEAL

```
┌─────────────┐
│   VIEW      │
│ (Swing UI)  │
└──────┬──────┘
       │ usuario click
       │
       ▼
┌─────────────────┐
│   CONTROLLER    │
│ (MenuController)│
└──────┬──────────┘
       │ valida entrada
       │
       ▼
┌─────────────────────┐
│     MODEL           │
│  (GameModel)        │
└──────┬──────────────┘
       │ calcula resultado
       │ actualiza estado
       │ genera evento
       │
       ├──────────────────┐
       │                  │
       ▼                  ▼
  Notifica View      Solicita persistencia
       │                  │
       │            ┌──────────────┐
       │            │ REPOSITORY   │
       │            │ (GameService)│
       │            └──────────────┘
       │                  │
       └────────┬─────────┘
                │ respuesta
                ▼
          ┌──────────┐
          │   VIEW   │
          │ actualiza│
          └──────────┘
```

---

## ✅ CHECKLIST DE IMPLEMENTACIÓN POR CAPA

### View Layer
- [x] Componentes visuales creados (Swing)
- [x] Cambio de pantallas funcionando
- [ ] Comunicación con Controller establecida
- [ ] Observador de cambios del Model implementado

### Controller Layer
- [ ] MenuController creado y conectado
- [ ] GameController creado y funcional
- [ ] Validación de entrada implementada
- [ ] Transiciones de pantalla manejadas

### Model Layer
- [ ] Character entidad creada
- [ ] Dungeon entidad creada
- [ ] Monster entidad creada
- [ ] GameModel clase central creada
- [ ] Sistema de eventos (Observer) implementado
- [ ] Lógica de combate implementada
- [ ] Lógica de movimiento implementada

### Repository Layer
- [ ] GameRepository interfaz creada
- [ ] FileGameRepository implementado
- [ ] GameService creado
- [ ] Serialización JSON implementada

---

## 📋 RESUMEN EJECUTIVO

| Capa | Estado | Score | Prioridad |
|------|--------|-------|-----------|
| View | ✅ 80% completa | 8/10 | 🟢 Baja (mejoras menores) |
| Controller | ❌ 5% completa | 1/10 | 🔴 CRÍTICA (crear + conectar) |
| Model | ❌ 0% completa | 0/10 | 🔴 CRÍTICA (crear desde cero) |
| Repository | ❌ 0% completa | 0/10 | 🟡 ALTA (después de Model) |

**Plan de acción**: 
1. Crear Model layer (Character, Dungeon, Monster, GameModel)
2. Crear Controller layer (MenuController, GameController)
3. Conectar View ↔ Controller
4. Implementar Repository layer
5. Refactorizar View (reducir responsabilidades)
