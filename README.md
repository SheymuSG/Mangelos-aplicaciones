# Tienda MangelOS - Aplicación Android

Esta es una aplicación de comercio electrónico para Android desarrollada como parte de un proyecto de evaluación. La aplicación se conecta a un backend de Xano y ofrece dos roles de usuario: Cliente y Administrador, cada uno con sus propias funcionalidades.

---

## 🚀 Funcionalidades Implementadas

### 👤 Rol: Cliente

- **Inicio de Sesión:** Autenticación de usuarios contra el backend.
- **Catálogo de Productos:** Visualización de todos los productos disponibles con imágenes, nombre y precio.
- **Añadir al Carrito:** Funcionalidad para añadir productos al carrito de compras desde el catálogo.
- **Gestión del Carrito:** Pantalla dedicada para ver, modificar la cantidad y eliminar productos del carrito.
- **Finalizar Compra:** Proceso para convertir el carrito en una nueva orden de compra.
- **Historial de Pedidos:** Visualización del historial de todas las órdenes realizadas por el usuario, con su estado actual (pendiente, aprobado, enviado, etc.).
- **Cerrar Sesión:** Opción para salir de la cuenta de forma segura.

### 👑 Rol: Administrador

- **Panel de Administrador:** Vista centralizada con acceso a todas las funciones de gestión.
- **Gestión de Productos (CRUD Completo):**
  - **Listar** todos los productos.
  - **Crear** nuevos productos con subida de múltiples imágenes.
  - **Editar** la información de productos existentes.
  - **Eliminar** productos de la base de datos con diálogo de confirmación.
- **Gestión de Usuarios:**
  - **Listar** todos los usuarios registrados.
  - **Bloquear/Desbloquear** usuarios cambiando su estado (activo/bloqueado).
- **Gestión de Órdenes:**
  - **Listar** todas las órdenes pendientes o aprobadas.
  - **Cambiar el estado** de las órdenes (Aprobar, Rechazar, Marcar como Enviado).

---

## 🛠️ Pasos de Configuración

1.  **Clonar el Repositorio:**
    ```bash
    git clone <URL_DEL_REPOSITORIO>
    ```

2.  **Configurar la URL del Backend:**
    - Abre el fichero: `app/src/main/java/com/mangelos/mangelos/network/RetrofitClient.kt`.
    - Modifica la constante `BASE_URL` con la URL de tu API de Xano.
    ```kotlin
    
    private const val BASE_URL = "https://x8ki-letl-twmt.n7.xano.io/api:p8gz43yf"
    ```

3.  **Compilar y Ejecutar:**
    - Abre el proyecto en Android Studio.
    - Sincroniza el proyecto con Gradle.
    - Ejecuta la aplicación en un emulador o dispositivo físico.

---

## 🧪 Credenciales de Prueba

Para probar la aplicación, puedes usar las siguientes credenciales de ejemplo. 
- **Usuario Administrador:**
  - **Email:** `admin@mangelos.com`
  - **Contraseña:** `admin1234`

- **Usuario Cliente:**
  - **Email:** `cliente@tienda.com`
  - **Contraseña:** `password123`
