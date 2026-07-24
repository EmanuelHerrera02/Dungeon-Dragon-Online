# Verificación de Principios SOLID

## Descripción
Este skill verifica que el código cumple con los 5 principios SOLID para un diseño de software robusto y mantenible.

---

## 1. Single Responsibility Principle (SRP)
**Una clase debe tener una única razón para cambiar**

### ✓ Verificaciones:
- [ ] Cada clase tiene una única responsabilidad bien definida
- [ ] El nombre de la clase describe claramente su propósito
- [ ] La clase no mezcla lógica de negocio con UI, persistencia o configuración
- [ ] Los métodos están relacionados con la responsabilidad principal

### ❌ Antipatrones:
- Clases "God Class" con múltiples responsabilidades
- Clases que manejan persistencia, lógica de negocio y presentación
- Métodos sin relación con el propósito principal

### ✅ Ejemplo Correcto:
```scala
// ✓ Bien: Una clase, una responsabilidad
class UserService {
  def createUser(name: String, email: String): User = {
    // Lógica de negocio para crear usuario
  }
}

// ✗ Mal: Múltiples responsabilidades
class UserManager {
  def createUser(name: String): User = { /* ... */ }
  def saveToDatabase(user: User): Unit = { /* ... */ }
  def sendEmail(email: String): Unit = { /* ... */ }
  def logActivity(action: String): Unit = { /* ... */ }
}
```

---

## 2. Open/Closed Principle (OCP)
**Las clases deben estar abiertas para extensión pero cerradas para modificación**

### ✓ Verificaciones:
- [ ] Nuevas funcionalidades se agregan mediante extensión, no modificación
- [ ] Las clases base/interfaces son estables
- [ ] Se usa herencia y polimorfismo apropiadamente
- [ ] No se requiere modificar código existente para agregar features

### ❌ Antipatrones:
- Modificar clases existentes para agregar nuevas características
- Código con múltiples condicionales para tipos diferentes
- Falta de abstracciones

### ✅ Ejemplo Correcto:
```scala
// ✓ Bien: Abierto para extensión, cerrado para modificación
trait ReportGenerator {
  def generate(): String
}

class PDFReportGenerator extends ReportGenerator {
  def generate(): String = { /* ... */ }
}

class ExcelReportGenerator extends ReportGenerator {
  def generate(): String = { /* ... */ }
}

// ✗ Mal: Requiere modificación
class ReportGenerator(reportType: String) {
  def generate(): String = {
    if (reportType == "PDF") { /* ... */ }
    else if (reportType == "Excel") { /* ... */ }
  }
}
```

---

## 3. Liskov Substitution Principle (LSP)
**Los objetos derivados deben poder sustituir a sus objetos base sin romper la aplicación**

### ✓ Verificaciones:
- [ ] Las subclases son verdaderamente subtipos del tipo base
- [ ] El comportamiento de subclases respeta el contrato de la clase base
- [ ] No se lanzan excepciones inesperadas en subclases
- [ ] Los invariantes de la clase base se mantienen en subclases

### ❌ Antipatrones:
- Subclases que lanzan UnsupportedOperationException
- Comportamiento incorrecto en subclases
- Cambio del significado de métodos en subclases

### ✅ Ejemplo Correcto:
```scala
// ✓ Bien: Sustitución válida
trait Bird {
  def fly(): Unit
}

class Sparrow extends Bird {
  def fly(): Unit = { /* Implementación válida */ }
}

class Eagle extends Bird {
  def fly(): Unit = { /* Implementación válida */ }
}

// ✗ Mal: Violación del principio
class Penguin extends Bird {
  def fly(): Unit = throw new UnsupportedOperationException("Pinguinos no vuelan")
}
```

---

## 4. Interface Segregation Principle (ISP)
**Los clientes no deben depender de interfaces que no usan**

### ✓ Verificaciones:
- [ ] Las interfaces son específicas y enfocadas
- [ ] Las clases implementan solo los métodos que usan
- [ ] No hay métodos dummy o no implementados
- [ ] Las interfaces están segregadas por cliente

### ❌ Antipatrones:
- Interfaces muy grandes con muchos métodos
- Implementaciones con métodos que lanzan excepciones
- Clientes forzados a implementar métodos innecesarios

### ✅ Ejemplo Correcto:
```scala
// ✓ Bien: Interfaces segregadas
trait Lector {
  def leer(): String
}

trait Escritor {
  def escribir(contenido: String): Unit
}

class Archivo extends Lector with Escritor {
  def leer(): String = { /* ... */ }
  def escribir(contenido: String): Unit = { /* ... */ }
}

// ✗ Mal: Interfaz gorda
trait Archivo {
  def leer(): String
  def escribir(contenido: String): Unit
  def eliminar(): Unit
  def comprimir(): Unit
  def encriptar(): Unit
}
```

---

## 5. Dependency Inversion Principle (DIP)
**Los módulos de alto nivel no deben depender de módulos de bajo nivel. Ambos deben depender de abstracciones**

### ✓ Verificaciones:
- [ ] Se inyectan dependencias en lugar de crearlas internamente
- [ ] Las dependencias se basan en interfaces/traits, no en implementaciones concretas
- [ ] El código de alto nivel es independiente de detalles de implementación
- [ ] Se usa inyección de dependencias o IoC container

### ❌ Antipatrones:
- Crear instancias directamente dentro de las clases (new)
- Dependencias hardcoded
- Acoplamiento a implementaciones concretas

### ✅ Ejemplo Correcto:
```scala
// ✓ Bien: Inyección de dependencias
trait DatabaseConnection {
  def connect(): Unit
}

class UserRepository(dbConnection: DatabaseConnection) {
  def getUser(id: Int): User = {
    dbConnection.connect()
    // Usar conexión
  }
}

// ✗ Mal: Dependencia directa
class UserRepository {
  val dbConnection = new PostgresConnection()
  def getUser(id: Int): User = {
    dbConnection.connect()
  }
}
```

---

## Checklist de Validación SOLID

- [ ] **SRP**: Cada clase tiene una única responsabilidad
- [ ] **OCP**: El código es extensible sin modificación
- [ ] **LSP**: Las subclases pueden sustituir a sus padres
- [ ] **ISP**: Las interfaces son específicas y segregadas
- [ ] **DIP**: Se usan abstracciones, inyección de dependencias

---

## Recursos
- [SOLID Principles](https://en.wikipedia.org/wiki/SOLID)
- [Martin Fowler - Design Principles](https://martinfowler.com/)
- Libro: "Clean Code" - Robert C. Martin
