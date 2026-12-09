# 🛒 Aplicación de Listas de la Compra

##  Descripción

Esta aplicación para dispositivos Android permite crear y gestionar listas de la compra de forma sencilla y organizada. Su objetivo es facilitar la planificación de las compras y permitir que varias personas puedan compartir sus listas para organizarse mejor.

La aplicación está desarrollada con **Kotlin** utilizando **Android Studio**.

##  Funcionalidades

-  **Crear listas:** crear listas de la compra personalizadas.
-  **Añadir productos:** añadir los productos que se necesitan comprar.
-  **Editar listas:** modificar las listas y sus productos.
-  **Marcar productos:** indicar qué productos ya se han comprado.
-  **Compartir listas:** compartir las listas con otras personas para organizar la compra conjuntamente.
-  **Recetas inteligentes:** buscar recetas reales, montar menús y añadir sus ingredientes a una lista.

##  Recetas inteligentes

La pestaña **Recetas** permite buscar recetas reales en [TheMealDB](https://www.themealdb.com/) según lo que necesite el usuario.

### Modos disponibles

- **Receta individual:** propone una receta que encaja con el presupuesto y los filtros.
- **Menú diario:** propone desayuno, comida y cena para un día.
- **Menú semanal:** propone desayuno, comida y cena para los 7 días de la semana.

### Filtros del formulario

- Presupuesto máximo.
- Número de personas (de 1 a 20).
- Alergias e intolerancias: gluten, lactosa, frutos secos, huevo, pescado, marisco, soja, mostaza, sésamo y otras alergias escritas por el usuario.
- Alimentos que no gustan.
- Preferencia alimentaria: sin preferencias, mediterránea, vegetariana, vegana, saludable o alta en proteínas.
- Tiempo máximo de preparación (ver limitaciones).

### Coste estimado

El coste se calcula con un pequeño catálogo orientativo de precios y se ajusta al número de personas. Cuando un ingrediente o una medida no se puede interpretar, el coste se marca como **incompleto** y la aplicación no afirma que se cumpla el presupuesto.

Los precios son orientativos: no incluyen ofertas, marcas ni tiendas concretas.

### Añadir ingredientes a una lista

Desde el detalle de una receta se pueden añadir todos sus ingredientes a una lista existente. La aplicación:

- evita duplicar productos que ya estén en la lista,
- guarda los productos nuevos en la categoría **Recetas**,
- mantiene la medida original que devuelve la API.

### Limitaciones y avisos

- TheMealDB no proporciona precio, tiempo de preparación, número de raciones ni datos nutricionales. Por eso el tiempo de preparación es un filtro informativo que no se puede aplicar realmente y las preferencias "saludable" y "alta en proteínas" son orientativas.
- Las alergias se aplican como exclusiones estrictas, pero **la aplicación no puede garantizar que una receta esté libre de alérgenos**. Revisa siempre los ingredientes, las etiquetas y las posibles trazas.
- Se necesita conexión a internet para buscar recetas y cargar sus imágenes.

##  Tecnologías utilizadas

- **Lenguaje:** Kotlin
- **Entorno de desarrollo:** Android Studio
- **Plataforma:** Android
- **Interfaz:** Jetpack Compose
- **Base de datos:** Firebase Firestore
- **Recetas:** TheMealDB (API pública) con Retrofit
- **Imágenes:** Coil

##  Estructura del módulo de recetas

```
recipes/
├── data/      Conexión con TheMealDB, DTOs y repositorio
├── logic/     Filtros, alérgenos, precios, medidas y generación de menús
├── model/     Modelos de receta, filtros, coste y menú
└── ui/        Formulario, resultados, detalle y ViewModel
```

##  Instalación y ejecución

1. Clona o descarga este repositorio.
2. Abre Android Studio.
3. Selecciona la opción **Open** y elige la carpeta del proyecto.
4. Espera a que Gradle sincronice las dependencias.
5. Ejecuta la aplicación en un emulador o en un dispositivo Android compatible.

> El proyecto incluye su propia configuración de Firebase (`google-services.json`). Si quieres usar otro proyecto de Firebase, tendrás que sustituir ese archivo.

##  Equipo de desarrollo

Proyecto desarrollado por estudiantes de **Desarrollo de Aplicaciones Multiplataforma (DAM)**:
★ Haiat Ghaddari 
☆ Júlia Rizo

##  Estado del proyecto

✅ Funcionalidades principales implementadas: listas de la compra, compartir listas y recetas inteligentes.

---

*Organiza tu compra, comparte tus listas y no te olvides de nada.* 🛒
