# Verificación de Arquitectura MVC y MVVM

## Descripción
Este skill verifica que el código sigue la arquitectura MVC (Model-View-Controller) o MVVM (Model-View-ViewModel) para garantizar separación de responsabilidades y mantenibilidad.

---

## Arquitectura MVC (Model-View-Controller)

### Componentes

#### 1. Model (Modelo)
**Responsabilidad: Lógica de negocio y acceso a datos**

### ✓ Verificaciones:
- [ ] El Model contiene la lógica de negocio central
- [ ] El Model es independiente de la UI
- [ ] El Model maneja la persistencia de datos
- [ ] El Model notifica cambios a través de observers/listeners
- [ ] El Model NO tiene referencias a Controller o View

### ❌ Antipatrones:
```scala
// ✗ Mal: Model acoplado a View
class User {
  var name: String = ""
  
  def displayInUI(): String = {  // El Model no debe saber de UI
    s"<div>$name</div>"
  }
  
  def sendEmail(): Unit = {  // Responsabilidad de otro componente
    // Enviar email
  }
}

// ✓ Bien: Model enfocado en datos y lógica
case class User(id: Int, name: String, email: String) {
  def isValid: Boolean = {
    name.nonEmpty && email.contains("@")
  }
  
  def canProceedToCheckout: Boolean = {
    // Lógica de negocio
    isValid && email.nonEmpty
  }
}

class UserRepository {
  def save(user: User): Unit = {
    // Persistencia
  }
  
  def findById(id: Int): Option[User] = {
    // Recuperar del storage
  }
}
```

---

#### 2. View (Vista)
**Responsabilidad: Presentación e interacción con el usuario**

### ✓ Verificaciones:
- [ ] La View solo contiene código de presentación
- [ ] La View NO contiene lógica de negocio
- [ ] La View se actualiza automáticamente según cambios del Model
- [ ] La View delega acciones del usuario al Controller
- [ ] La View es desacoplada del Model directo (usa intermediarios)

### ❌ Antipatrones:
```scala
// ✗ Mal: View con lógica de negocio
class UserView {
  def displayUser(user: User): Unit = {
    if (user.age > 18 && user.country == "US") {  // Lógica de negocio
      println(s"User: ${user.name}")
    } else {
      println("User not eligible")
    }
  }
  
  def calculateDiscount(): Double = {  // Lógica de negocio
    val basePrice = 100.0
    basePrice * 0.9
  }
}

// ✓ Bien: View solo presenta datos
class UserView {
  def displayUser(user: UserDTO): Unit = {
    println(s"Name: ${user.name}")
    println(s"Email: ${user.email}")
    println(s"Status: ${user.status}")
  }
  
  def displayError(message: String): Unit = {
    println(s"Error: $message")
  }
}

case class UserDTO(name: String, email: String, status: String)
```

---

#### 3. Controller (Controlador)
**Responsabilidad: Coordinar entre View y Model**

### ✓ Verificaciones:
- [ ] El Controller recibe input de la View
- [ ] El Controller invoca acciones en el Model
- [ ] El Controller actualiza la View con resultados
- [ ] El Controller NO contiene lógica de negocio compleja
- [ ] El Controller es delgado (thin controller)

### ❌ Antipatrones:
```scala
// ✗ Mal: Controller gordo con lógica de negocio
class UserController(view: UserView) {
  def createUser(name: String, email: String): Unit = {
    // Validación de negocio (debe estar en Model)
    if (name.length < 3) {
      view.displayError("Nombre muy corto")
      return
    }
    
    // Cálculos complejos (debe estar en Model)
    val score = calculateUserScore(name, email)
    val level = if (score > 100) "Premium" else "Basic"
    
    // Acceso a datos (debe estar en Repository)
    val db = new Database()
    val user = User(0, name, email, level)
    db.save(user)
    
    view.displaySuccess("Usuario creado")
  }
  
  def calculateUserScore(name: String, email: String): Int = {
    // Lógica de negocio compleja
    name.length * 10 + email.length * 5
  }
}

// ✓ Bien: Controller delgado (Thin Controller)
class UserController(userService: UserService, view: UserView) {
  def createUser(name: String, email: String): Unit = {
    try {
      val user = userService.createUser(name, email)
      view.displaySuccess(s"Usuario creado: ${user.name}")
    } catch {
      case e: ValidationException => view.displayError(e.getMessage)
      case e: Exception => view.displayError("Error al crear usuario")
    }
  }
  
  def getUser(id: Int): Unit = {
    val user = userService.getUserById(id)
    user match {
      case Some(u) => view.displayUser(u)
      case None => view.displayError("Usuario no encontrado")
    }
  }
}
```

---

## Arquitectura MVVM (Model-View-ViewModel)

### Componentes

#### 1. Model
**Igual que en MVC: Datos y lógica de negocio**

---

#### 2. View (Vista)
**Presentación, con binding a ViewModel**

### ✓ Verificaciones:
- [ ] La View realiza binding automático con ViewModel
- [ ] La View NO tiene lógica de negocio
- [ ] La View NO tiene referencias directas al Model
- [ ] Los datos fluyen automáticamente desde ViewModel

### ❌ Antipatrones:
```scala
// ✗ Mal: View con lógica
class UserView {
  def updateUI(user: User): Unit = {
    val displayName = if (user.isPremium) user.name.toUpperCase else user.name
    nameLabel.text = displayName  // Lógica en View
  }
}
```

---

#### 3. ViewModel
**Responsabilidad: Preparar datos para la View, intermediario entre Model y View**

### ✓ Verificaciones:
- [ ] El ViewModel expone datos en formato listo para View
- [ ] El ViewModel maneja validaciones de entrada
- [ ] El ViewModel coordina con el Model
- [ ] El ViewModel notifica cambios a la View (ObservableProperty, LiveData)
- [ ] El ViewModel NO contiene referencias a View
- [ ] El ViewModel es testeable

### ❌ Antipatrones:
```scala
// ✗ Mal: ViewModel acoplado a View
class UserViewModel(view: UserView) {
  def loadUser(id: Int): Unit = {
    val user = userService.getUserById(id)
    view.updateUI(user)  // ViewModel referencia View
  }
}

// ✓ Bien: ViewModel desacoplado, notifica cambios
class UserViewModel(userService: UserService) {
  private val _userLiveData = MutableLiveData[UserDTO]()
  val userLiveData: LiveData[UserDTO] = _userLiveData
  
  private val _errorLiveData = MutableLiveData[String]()
  val errorLiveData: LiveData[String] = _errorLiveData
  
  fun loadUser(id: Int) {
    try {
      val user = userService.getUserById(id)
      val dto = UserDTO.from(user)
      _userLiveData.value = dto
    } catch (e: Exception) {
      _errorLiveData.value = e.message ?: "Error desconocido"
    }
  }
  
  fun validateEmail(email: String): Boolean = {
    email.contains("@") && email.isNotEmpty
  }
}
```

---

## Comparativa MVC vs MVVM

### MVC
- **Controller** activo: Recibe eventos de View
- **Comunicación**: Bidireccional
- **Binding**: Manual (Controller actualiza View)
- **Caso de uso**: Aplicaciones web, monolíticas

### MVVM
- **ViewModel** pasivo: Solo expone datos
- **Comunicación**: Unidireccional (flujo de datos)
- **Binding**: Automático (data binding)
- **Caso de uso**: Aplicaciones móviles, escritorio (WPF, Android)

---

## Estructura de Directorios Recomendada

```
src/
├── models/
│   ├── User.scala
│   ├── Product.scala
│   └── Order.scala
├── repositories/
│   ├── UserRepository.scala
│   ├── ProductRepository.scala
│   └── Database.scala
├── services/
│   ├── UserService.scala
│   ├── PaymentService.scala
│   └── ValidationService.scala
├── views/
│   ├── UserView.scala
│   ├── ProductView.scala
│   └── OrderView.scala
├── controllers/ (o viewmodels/)
│   ├── UserController.scala
│   ├── ProductController.scala
│   └── OrderController.scala
└── dto/
    ├── UserDTO.scala
    └── ProductDTO.scala
```

---

## Ejemplo Completo: MVC para crear un Usuario

```scala
// 1. MODEL
case class User(id: Int, name: String, email: String)

trait UserRepository {
  def save(user: User): Int  // Retorna ID generado
  def findById(id: Int): Option[User]
}

class UserService(repository: UserRepository) {
  def createUser(name: String, email: String): User = {
    require(name.nonEmpty, "Name cannot be empty")
    require(email.contains("@"), "Invalid email")
    
    val user = User(0, name, email)
    val id = repository.save(user)
    user.copy(id = id)
  }
}

// 2. VIEW
trait UserView {
  def displayUser(user: User): Unit
  def displayError(message: String): Unit
  def displaySuccess(message: String): Unit
}

class ConsoleUserView extends UserView {
  def displayUser(user: User): Unit = 
    println(s"User: ${user.name} (${user.email})")
  
  def displayError(message: String): Unit = 
    println(s"ERROR: $message")
  
  def displaySuccess(message: String): Unit = 
    println(s"SUCCESS: $message")
}

// 3. CONTROLLER
class UserController(userService: UserService, view: UserView) {
  def handleCreateUser(name: String, email: String): Unit = {
    try {
      val user = userService.createUser(name, email)
      view.displaySuccess(s"User created with ID: ${user.id}")
      view.displayUser(user)
    } catch {
      case e: IllegalArgumentException => view.displayError(e.getMessage)
      case e: Exception => view.displayError("Unexpected error")
    }
  }
}

// 4. USO
val repository = new InMemoryUserRepository()
val service = new UserService(repository)
val view = new ConsoleUserView()
val controller = new UserController(service, view)

controller.handleCreateUser("John Doe", "john@example.com")
```

---

## Checklist de Validación MVC/MVVM

### MVC
- [ ] **Model**: Lógica de negocio, sin UI
- [ ] **View**: Solo presentación, sin lógica
- [ ] **Controller**: Delgado, coordina acciones
- [ ] **Separación**: Cada componente tiene responsabilidad clara
- [ ] **Testabilidad**: Componentes testeables en aislamiento

### MVVM
- [ ] **Model**: Datos y lógica de negocio
- [ ] **View**: Solo presentación, bindings automáticos
- [ ] **ViewModel**: Expone datos, sin referencias a View
- [ ] **Flujo de datos**: Unidireccional
- [ ] **Reactividad**: ViewModel notifica cambios

---

## Recursos
- [Microsoft: MVVM Pattern](https://docs.microsoft.com/en-us/xamarin/xamarin-forms/enterprise-application-patterns/mvvm)
- [Spring MVC Documentation](https://spring.io/guides/gs/serving-web-content/)
- [Android Architecture Guide](https://developer.android.com/guide/architecture)
- Libro: "Clean Architecture" - Robert C. Martin
