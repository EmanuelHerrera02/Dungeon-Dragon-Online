# Verificación de Clean Code

## Descripción
Este skill verifica que el código sigue las prácticas de Clean Code para mejorar la legibilidad, mantenibilidad y calidad del software.

---

## 1. Nombres Significativos
**Los nombres deben revelar la intención y ser pronunciables**

### ✓ Verificaciones:
- [ ] Las variables tienen nombres descriptivos
- [ ] Los nombres de funciones describen qué hacen
- [ ] Se evitan abreviaturas confusas
- [ ] Los nombres revelan contexto y propósito
- [ ] Se usan términos del dominio del negocio

### ❌ Antipatrones:
```scala
// ✗ Mal
var d: Int  // ¿Qué es d?
def c(): String = { /* ... */ }  // ¿Qué retorna?
val temp = userName.replace("a", "")

// ✓ Bien
var daysElapsed: Int
def getUserEmail(): String = { /* ... */ }
val usernameWithoutVowels = userName.filter(!isVowel(_))
```

### Reglas:
- Nombres de variables: camelCase, descriptivos
- Nombres de constantes: UPPER_SNAKE_CASE
- Nombres de funciones: verbos, ej: getUserById, validateEmail
- Nombres de clases: sustantivos, ej: UserService, PaymentProcessor

---

## 2. Funciones Pequeñas y Enfocadas
**Las funciones deben hacer una cosa y hacerla bien**

### ✓ Verificaciones:
- [ ] Las funciones son cortas (preferiblemente <20 líneas)
- [ ] Cada función tiene un propósito claro
- [ ] El nombre de la función describe completamente qué hace
- [ ] Las funciones evitan anidación profunda
- [ ] Máximo 2-3 parámetros

### ❌ Antipatrones:
```scala
// ✗ Mal: Función muy larga con múltiples responsabilidades
def processUserAndSendEmail(user: User, template: String, smtp: SMTPConfig): Boolean = {
  val valid = user.email.matches(emailRegex)
  if (!valid) return false
  
  val connection = SMTPConnection(smtp.host, smtp.port)
  connection.authenticate(smtp.user, smtp.password)
  
  val body = loadTemplate(template)
    .replace("{name}", user.name)
    .replace("{email}", user.email)
  
  connection.send(user.email, "Subject", body)
  connection.close()
  
  // 10 líneas más...
  true
}

// ✓ Bien: Funciones pequeñas y enfocadas
def isValidEmail(email: String): Boolean = 
  email.matches(emailRegex)

def sendWelcomeEmail(user: User, emailService: EmailService): Unit =
  emailService.send(user.email, buildWelcomeEmailBody(user))

def buildWelcomeEmailBody(user: User): String =
  WelcomeEmailTemplate.render(user.name, user.email)
```

---

## 3. Comentarios Innecesarios
**El código debe ser autoexplicativo. Los comentarios deben explicar el "por qué", no el "qué"**

### ✓ Verificaciones:
- [ ] No hay comentarios que repiten el código
- [ ] Los comentarios explican decisiones de diseño
- [ ] No hay código comentado (usar control de versiones)
- [ ] Los comentarios están actualizados

### ❌ Antipatrones:
```scala
// ✗ Mal: Comentarios innecesarios
// Incrementar contador
counter = counter + 1

// Validar que el usuario no sea nulo
if (user != null) {
  // Obtener el email del usuario
  val email = user.getEmail()
}

// ✓ Bien: Código autoexplicativo o comentarios significativos
counter += 1

// Los usuarios deletreados deben ser reactivados dentro de 90 días
// según el RGPD (Regulación de Protección de Datos)
if (!user.isDeleted || daysDeleted <= 90) {
  val email = user.getEmail()
}
```

---

## 4. Manejo de Errores
**El manejo de errores debe ser explícito y correcto**

### ✓ Verificaciones:
- [ ] Se usan excepciones para condiciones excepcionales
- [ ] Los bloques try-catch son específicos
- [ ] Se proporciona contexto en los mensajes de error
- [ ] No se ignoran excepciones silenciosamente
- [ ] Se limpian recursos adecuadamente (try-with-resources)

### ❌ Antipatrones:
```scala
// ✗ Mal
try {
  val user = getUserFromDatabase(id)
} catch (e: Exception) {
  System.out.println("Error")  // Sin contexto
}

// ✓ Bien
try {
  val user = getUserFromDatabase(id)
} catch (e: DatabaseException) => {
  logger.error(s"Failed to fetch user with id=$id: ${e.getMessage}", e)
  throw new UserNotFoundException(s"User not found: $id", e)
}
```

---

## 5. Formato y Estructura
**El código debe ser visualmente consistente y fácil de leer**

### ✓ Verificaciones:
- [ ] La indentación es consistente (2 o 4 espacios)
- [ ] Las líneas no excedan 80-120 caracteres
- [ ] El espaciado entre métodos es consistente
- [ ] El código está organizado lógicamente
- [ ] Se usa un formateador automático (Scalafmt)

### ❌ Antipatrones:
```scala
// ✗ Mal: Inconsistente y desorganizado
def process(x:Int,y:String,z:Boolean):String={
if(z){return x.toString+y}else{
return y+x.toString
}}

// ✓ Bien: Consistente y legible
def process(count: Int, name: String, active: Boolean): String = {
  if (active) {
    s"$count-$name"
  } else {
    s"$name-$count"
  }
}
```

---

## 6. Objetos y Estructuras de Datos
**Mantener la encapsulación. No exponer detalles de implementación**

### ✓ Verificaciones:
- [ ] Los datos privados están protegidos
- [ ] Las interfaces son simples y coherentes
- [ ] No se abusa de getters/setters
- [ ] Se usa inmutabilidad cuando es posible
- [ ] Evitar cambios inesperados en estado

### ❌ Antipatrones:
```scala
// ✗ Mal: Exponer internals
class User {
  var name: String = ""
  var email: String = ""
  var password: String = ""
}

val user = new User()
user.name = "John"
user.password = "admin123"  // ¡Sin validación!

// ✓ Bien: Encapsulación
class User private (val name: String, val email: String, hashedPassword: String) {
  def validatePassword(plainPassword: String): Boolean = 
    BCrypt.checkpw(plainPassword, hashedPassword)
}

object User {
  def create(name: String, email: String, password: String): User = {
    require(email.contains("@"), "Invalid email")
    require(password.length >= 8, "Password too short")
    new User(name, email, BCrypt.hashpw(password, BCrypt.gensalt()))
  }
}
```

---

## 7. DRY: Don't Repeat Yourself
**No repetir código. Extraer a métodos/funciones reutilizables**

### ✓ Verificaciones:
- [ ] No hay código duplicado
- [ ] La lógica común está centralizada
- [ ] Se reutilizan funciones y clases
- [ ] Se evita copiar-pegar

### ❌ Antipatrones:
```scala
// ✗ Mal: Código repetido
def validateUserEmail(email: String): Boolean = {
  if (email.isEmpty) return false
  if (!email.contains("@")) return false
  if (email.length > 255) return false
  true
}

def validateProductEmail(email: String): Boolean = {
  if (email.isEmpty) return false
  if (!email.contains("@")) return false
  if (email.length > 255) return false
  true
}

// ✓ Bien: Código reutilizable
def isValidEmail(email: String): Boolean = {
  email.nonEmpty && email.contains("@") && email.length <= 255
}
```

---

## 8. Evitar Efectos Secundarios
**Las funciones puras son predecibles y fáciles de probar**

### ✓ Verificaciones:
- [ ] Las funciones no modifican estado global
- [ ] No hay efectos secundarios no documentados
- [ ] Se prefieren funciones puras
- [ ] Las mutaciones son controladas y documentadas

### ❌ Antipatrones:
```scala
// ✗ Mal: Efectos secundarios
var globalCounter = 0

def processUser(user: User): User = {
  globalCounter += 1  // Efecto secundario no obvio
  user.copy(processed = true)
}

// ✓ Bien: Función pura
def processUser(user: User): (User, Int) = {
  (user.copy(processed = true), 1)  // Retorna contador en lugar de modificar global
}
```

---

## Checklist de Clean Code

- [ ] **Nombres**: Significativos, claros, sin abreviaturas
- [ ] **Funciones**: Pequeñas, enfocadas, máx 20 líneas
- [ ] **Comentarios**: Solo del "por qué", no del "qué"
- [ ] **Errores**: Manejo explícito y específico
- [ ] **Formato**: Consistente, legible, indentado
- [ ] **Encapsulación**: Datos protegidos, interfaces claras
- [ ] **DRY**: Sin código duplicado
- [ ] **Pureza**: Funciones sin efectos secundarios innecesarios

---

## Recursos
- Libro: "Clean Code" - Robert C. Martin
- Libro: "The Pragmatic Programmer"
- [Google Style Guides](https://google.github.io/styleguide/)
