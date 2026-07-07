# NutriAlerta

Aplicacion movil de analisis nutricional personalizado para usuarios con condiciones medicas especificas.

**Proyecto Final - Curso de Tecnologias Moviles**
Escuela Profesional de Ingenieria de Sistemas - Universidad Catolica de Santa Maria

---

## Integrantes

- Rosario de los Angeles Cahuana Pari
- Maria Fernanda Linares Limache

**Docente:** Norbel Villaverde Yumbato
**Semestre:** VII - 2026

---

## Descripcion

NutriAlerta es una aplicacion Android que permite a usuarios con condiciones medicas especificas (diabetes, hipertension, colesterol alto) analizar productos alimenticios de forma personalizada. Mediante el escaneo de codigos de barras o busqueda por nombre, genera un veredicto adaptado al perfil medico del usuario, basado en los umbrales oficiales del Ministerio de Salud del Peru y las guias de la Organizacion Mundial de la Salud.

---

## Estructura del repositorio

```
NutriAlerta/
├── app-android/     Aplicacion Android nativa en Kotlin
├── backend/         Microservicio Node.js + Express + MySQL en Kubernetes
└── docs/            Documentacion: informe final, manual tecnico, manual de usuario
```

---

## Stack tecnologico

### Movil
- **Kotlin** - Lenguaje de programacion
- **Android Studio** - IDE de desarrollo
- **MVVM** - Patron arquitectonico
- **Android Jetpack** - ViewModel, LiveData
- **Retrofit + OkHttp + Gson** - Consumo de APIs REST
- **Google ML Kit** - Escaneo de codigos de barras
- **MPAndroidChart** - Graficos estadisticos
- **Glide** - Carga de imagenes

### Servicios en la nube
- **Firebase Authentication** - Gestion de credenciales
- **Open Food Facts API** - Base de datos de productos alimenticios

### Backend institucional
- **Node.js + Express** - Microservicio REST
- **MySQL 8.0** - Base de datos relacional
- **Docker** - Containerizacion
- **Kubernetes** - Orquestacion
- **WireGuard VPN** - Acceso seguro

---

## Funcionalidades principales

- Registro e inicio de sesion con Firebase Authentication
- Perfil de salud personalizado (condiciones, alergias, dieta, preferencias)
- Escaneo de codigos de barras EAN-13, EAN-8, UPC-A y UPC-E
- Busqueda de productos por nombre
- Analisis nutricional personalizado con veredicto (verde, amarillo, rojo)
- Recomendacion de alternativas cuando el veredicto es rojo
- Historial cronologico de consumos
- Sistema de favoritos
- Estadisticas semanales adaptadas al perfil medico
- Objetivos diarios con seguimiento visual
- Seccion exclusiva UCSM con consejos nutricionales y buzon de sugerencias
- Panel administrativo web con metricas y CRUD MySQL

---

## Modelo de datos MySQL

6 tablas relacionales con foreign keys:

- **usuarios** - Datos personales del usuario
- **condiciones_usuario** - Condiciones medicas (1:N)
- **alergias_usuario** - Alergias alimentarias (1:N)
- **preferencias_usuario** - Preferencias dieteticas (1:N)
- **favoritos** - Productos favoritos del usuario (1:N)
- **consumos** - Historial cronologico de consultas (1:N)

Ademas una vista `perfil_completo_usuario` que hace JOIN de todas las relaciones.

---

## Requisitos del sistema

- Android 7.0 (API 24) o superior
- Conexion a internet
- Permiso de camara para escaneo
- Aproximadamente 50 MB de almacenamiento

---

## Documentacion

Ver la carpeta `docs/` para:

- Informe Final del Proyecto
- Manual Tecnico
- Manual de Usuario
- Guia de despliegue MySQL

---

## Licencia

Proyecto academico. Todos los derechos reservados a los autores.
