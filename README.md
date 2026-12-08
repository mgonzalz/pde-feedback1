# MiCompra — Lista de la compra

![Java](https://img.shields.io/badge/Java-Android-orange)
![Android](https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-Database-003B57?logo=sqlite&logoColor=white)

## 1. Descripción del proyecto

**MiCompra** es una aplicación móvil Android que permite gestionar una lista de la compra de forma sencilla. El usuario puede registrar, consultar, modificar y eliminar productos, marcarlos como comprados y consultar el importe total estimado y el progreso de la compra.

La aplicación ha sido desarrollada como parte del **Ejercicio de Feedback 1 de Programación Dirigida por Eventos**, del Grado en Ingeniería Informática de la Universidad Alfonso X el Sabio (UAX).

El objetivo es aplicar los conceptos estudiados en las primeras unidades de la asignatura, especialmente la gestión de Activities, los eventos, los Intents, los adaptadores y la persistencia de datos mediante SQLite.

## 2. Funcionalidades

- Añadir productos indicando su nombre, categoría, cantidad y precio unitario.
- Visualizar los productos mediante un `ListView` con un diseño personalizado.
- Mostrar imágenes asociadas a los productos según su categoría.
- Consultar los detalles de cada producto.
- Modificar los datos de productos existentes.
- Eliminar productos mediante un diálogo de confirmación.
- Marcar y desmarcar productos como comprados mediante un `CheckBox`.
- Mostrar los productos comprados con el nombre tachado.
- Calcular automáticamente el importe total estimado de la compra.
- Visualizar el número de productos comprados y el porcentaje de progreso.
- Almacenar permanentemente los productos y su estado mediante SQLite.
- Acceder a las acciones de cada pantalla mediante menús de opciones.
- Consultar la información de la aplicación mediante el diálogo «Acerca de».
- Validar los datos introducidos en el formulario.

## 3. Pantallas de la aplicación

| Activity | Descripción |
| --- | --- |
| `MainActivity` | Muestra la lista de productos, el importe total estimado y el progreso de la compra. |
| `ProductFormActivity` | Permite registrar nuevos productos y modificar los existentes mediante un mismo formulario. |
| `ProductDetailActivity` | Muestra la información detallada de un producto y permite editarlo, eliminarlo o cambiar su estado. |

| Lista de la compra | Formulario | Detalles |
| :---: | :---: | :---: |
| <img src="imgs/main.png" width="240"> | <img src="imgs/form.png" width="240"> | <img src="imgs/detail.png" width="240"> |

## 4. Modo de uso

1. Abrir la aplicación y pulsar **Añadir producto**.
2. Introducir el nombre, seleccionar una categoría e indicar la cantidad y el precio unitario.
3. Pulsar **Guardar producto** para incorporarlo a la lista.
4. Marcar la casilla de un producto cuando se haya comprado. El contador y la barra de progreso se actualizarán automáticamente.
5. Pulsar sobre un producto de la lista para consultar sus detalles.
6. Desde la pantalla de detalles, pulsar **Editar producto** para modificar sus datos o **Eliminar producto** para retirarlo de la lista previa confirmación.
7. Utilizar el menú de opciones para acceder a las acciones disponibles en cada pantalla.

Los datos se conservan al cerrar y volver a abrir la aplicación gracias a la base de datos local.

## 5. Tecnologías y conceptos utilizados

| Tecnología o componente | Uso |
| --- | --- |
| Java | Lógica y comportamiento de la aplicación. |
| XML | Diseño de las interfaces gráficas y los menús. |
| Android Studio | Entorno de desarrollo. |
| SQLite | Almacenamiento local de los productos. |
| `SQLiteOpenHelper` | Creación y gestión de la base de datos. |
| `ArrayList` | Almacenamiento de los productos en memoria durante la ejecución. |
| `ListView` y `ArrayAdapter` | Representación de los objetos en una lista gráfica. |
| `Intent` y `putExtra()` | Navegación y envío de identificadores entre Activities. |
| `AlertDialog` y `Toast` | Confirmaciones, información y mensajes al usuario. |
| Listeners | Gestión de los eventos generados por el usuario. |
| `onCreate()` y `onResume()` | Inicialización y actualización de las Activities. |

El adaptador de la pantalla principal utiliza una clase anónima que sobrescribe el método `getView()` para asignar los datos de cada producto a los componentes gráficos de `item_product.xml`.

## 6. Estructura del proyecto

```text
app/src/main/
├── java/com/mgonzalz/feedback1/
│   ├── MainActivity.java
│   ├── activities/
│   │   ├── ProductFormActivity.java
│   │   └── ProductDetailActivity.java
│   ├── db/
│   │   └── ProductsSqliteManager.java
│   └── models/
│       └── Product.java
├── res/
│   ├── drawable/
│   ├── layout/
│   │   ├── activity_main.xml
│   │   ├── activity_product_form.xml
│   │   ├── activity_product_detail.xml
│   │   └── item_product.xml
│   ├── menu/
│   │   ├── menu_main.xml
│   │   ├── menu_product_form.xml
│   │   └── menu_product_detail.xml
│   ├── mipmap-*/
│   └── values/
└── AndroidManifest.xml
```

La aplicación separa el modelo de datos, la gestión de la base de datos, la lógica de las Activities y los recursos gráficos.

## 7. Base de datos

La persistencia se realiza mediante una base de datos SQLite denominada `products.db`, gestionada por la clase `ProductsSqliteManager`, que hereda de `SQLiteOpenHelper` y utiliza el patrón Singleton.

### Tabla `products`

| Campo | Tipo | Descripción |
| --- | --- | --- |
| `id` | INTEGER | Clave primaria autoincremental. |
| `name` | TEXT | Nombre del producto. |
| `category` | TEXT | Categoría del producto. |
| `image` | TEXT | Nombre del recurso gráfico asociado. |
| `purchased` | INTEGER | Estado del producto: 0 pendiente, 1 comprado. |
| `price` | REAL | Precio unitario. |
| `quantity` | INTEGER | Número de unidades. |

### Operaciones CRUD

| Operación | Método |
| --- | --- |
| Crear | `addProduct()` |
| Consultar | `getAllProducts()` y `getProduct()` |
| Actualizar | `updateProduct()` |
| Eliminar | `deleteProduct()` |

Se utilizan objetos `ContentValues` para insertar y actualizar registros, y `Cursor` para recorrer los resultados de las consultas.

El precio total de cada producto se calcula mediante `getTotalPrice()`, multiplicando su precio unitario por la cantidad. No es necesario almacenar ese valor calculado en la base de datos.

## 8. Instalación y ejecución

### Desde Android Studio

1. Clonar o descargar este repositorio.
2. Abrir el proyecto en Android Studio.
3. Sincronizar las dependencias de Gradle.
4. Seleccionar un dispositivo físico o emulador compatible con Android 7.0 (API 24) o superior.
5. Pulsar **Run** para compilar e instalar la aplicación.

### Desde el archivo APK

Una vez publicada la versión instalable en la sección **Releases** del repositorio, se podrá descargar el archivo APK e instalarlo en un dispositivo Android compatible.

<!-- Añadir aquí el enlace directo al APK publicado antes de realizar la entrega. -->

## 9. Posibles mejoras futuras

- Incorporar listas de la compra independientes.
- Establecer un presupuesto máximo y mostrar avisos cuando se supere.
- Permitir seleccionar fotografías personalizadas para los productos.
- Exportar o compartir la lista de la compra.
- Consultar un historial de compras y estadísticas de gasto.
- Incorporar sincronización de listas entre dispositivos.

## 10. Autor

**[María González](https://github.com/mgonzalz)**

| Información | Detalle |
| :--- | :--- |
| Titulación | Grado en Ingeniería Informática |
| Universidad | Universidad Alfonso X el Sabio (UAX) |
| Asignatura | Programación Dirigida por Eventos |
| Proyecto | Ejercicio de Feedback 1 |
| Curso académico | 2026/2027 |
| GitHub | [@mgonzalz](https://github.com/mgonzalz) |
