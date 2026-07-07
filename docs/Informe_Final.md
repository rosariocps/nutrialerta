# INSTRUCCIONES PARA EL FORMATEADOR

**Hola Claude / IA formateadora:**

Este es el **Informe Final de NutriAlerta**, un proyecto universitario del curso de Tecnologías Móviles de la UCSM. Necesito que lo conviertas a **formato Word (.docx)** con las siguientes especificaciones:

## Requisitos de formato

1. **Portada** al inicio con:
   - Título: "NutriAlerta: Aplicación móvil de análisis nutricional personalizado"
   - Universidad Católica de Santa María
   - Facultad de Ciencias e Ingenierías Físicas y Formales
   - Escuela Profesional de Ingeniería de Sistemas
   - Curso: Tecnologías Móviles
   - Docente: Norbel Villaverde Yumbato
   - Integrantes: Rosario de los Ángeles Cahuana Pari y Maria Fernanda Linares Limache
   - Semestre VII - 2026

2. **Tipografía**: Times New Roman 12 pt, interlineado 1.5, texto justificado.

3. **Márgenes**: 3 cm izquierdo, 2.5 cm los demás.

4. **Numeración de secciones automática** (usando estilos de encabezado Heading 1, 2, 3).

5. **Tabla de contenido automática** después de la portada.

6. **Todas las tablas de requisitos** (RF-XX y RNF-XX) deben ser **tablas de verdad de Word**, no texto separado por tabuladores. Deben tener:
   - Encabezado con fondo verde suave (#66BB6A o similar)
   - Bordes visibles
   - Columna ID centrada y en negrita
   - Ajuste de texto en la columna Descripción

7. **La tabla comparativa 4.1.6** debe también ser tabla real de Word, con encabezado verde y bordes.

8. **Referencias bibliográficas** al final, en formato APA 7.

9. **Encabezado de página** con "NutriAlerta - Informe Final" y **pie de página** con número de página centrado.

10. **Guardar como**: `Informe_Final_NutriAlerta.docx`

Todo el contenido está listo abajo. Solo respetá la estructura de encabezados y aplicá el formato. **No cambies el contenido**, solo formatealo profesionalmente.

---
---

# INFORME FINAL DEL PROYECTO

## NutriAlerta: Aplicación móvil de análisis nutricional personalizado

---

## 1. RESUMEN

El presente informe documenta el desarrollo de **NutriAlerta**, una aplicación móvil nativa Android desarrollada como proyecto final del curso de Tecnologías Móviles. La aplicación tiene como propósito principal facilitar la toma de decisiones alimentarias informadas por parte de usuarios con condiciones médicas específicas como diabetes, hipertensión arterial y colesterol elevado, mediante el análisis nutricional personalizado de productos alimenticios.

A diferencia de las aplicaciones disponibles actualmente en el mercado, NutriAlerta integra los umbrales oficiales del Ministerio de Salud del Perú establecidos en el Decreto Supremo N° 017-2017-SA y las guías internacionales de la Organización Mundial de la Salud, generando un veredicto adaptado al perfil médico del usuario. El proyecto emplea un stack tecnológico integral que incluye Kotlin, arquitectura MVVM, Firebase Authentication, MySQL, Retrofit, Google ML Kit, Docker y Kubernetes, alineado con los estándares profesionales de desarrollo móvil moderno.

---

## 2. INTRODUCCIÓN

La transición nutricional que ha experimentado el Perú en las últimas dos décadas se caracteriza por un aumento del consumo de alimentos ultraprocesados, ricos en azúcar, sodio y grasas saturadas, en detrimento de dietas tradicionales basadas en productos frescos. Esta transformación de los hábitos alimentarios ha coincidido con el crecimiento sostenido de enfermedades crónicas no transmisibles, situación que representa uno de los principales desafíos para la salud pública en el país.

En este contexto, la aparición de herramientas tecnológicas orientadas a la nutrición ha permitido a los consumidores acceder de manera inmediata a información nutricional de miles de productos. Sin embargo, la mayoría de estas herramientas presentan la información de forma genérica, sin considerar las particularidades médicas del usuario individual. Esta desconexión entre la información disponible y las necesidades específicas del consumidor es el vacío que NutriAlerta busca cubrir.

---

## 3. CAPÍTULO I: PLANTEAMIENTO DEL PROBLEMA Y OBJETIVOS

### 3.1 Contexto del Problema

#### 3.1.1 Panorama epidemiológico peruano

De acuerdo con la Encuesta Demográfica y de Salud Familiar (ENDES) publicada por el Instituto Nacional de Estadística e Informática (INEI) en el año 2022:

- El **39.1% de peruanos** mayores de 15 años presenta hipertensión arterial, con una tendencia creciente respecto a años anteriores.
- El **7% de la población adulta** ha sido diagnosticada con diabetes mellitus tipo 2, cifra que se estima superior debido al subdiagnóstico existente.
- Aproximadamente **25.6% de adultos** presenta obesidad, principal factor de riesgo para el desarrollo de enfermedades cardiovasculares.
- Las enfermedades cardiovasculares constituyen la **primera causa de mortalidad** en el país según reportes del Ministerio de Salud.

Estas cifras reflejan un problema estructural de salud pública que requiere intervenciones a nivel individual y colectivo, siendo la alimentación uno de los factores modificables más relevantes.

#### 3.1.2 Marco normativo peruano

Frente a este panorama, el Estado Peruano promulgó la **Ley N° 30021** - Ley de Promoción de la Alimentación Saludable para Niños, Niñas y Adolescentes, aprobada en el año 2013, y su reglamento operativo, el **Decreto Supremo N° 017-2017-SA**, publicado el 16 de junio de 2017 en el Diario Oficial El Peruano.

Este marco normativo estableció la obligatoriedad de incluir advertencias publicitarias, comúnmente denominadas "octógonos negros", en productos procesados y ultraprocesados. Los umbrales establecidos por el Manual de Advertencias Publicitarias son los siguientes:

**Para alimentos sólidos:**
- Alto en azúcar: más de 22.5 gramos por 100 gramos (fase inicial) / más de 10 gramos por 100 gramos (fase definitiva vigente desde septiembre 2019)
- Alto en sodio: más de 800 miligramos por 100 gramos (fase inicial) / más de 400 miligramos por 100 gramos (fase definitiva)
- Alto en grasas saturadas: más de 6 gramos por 100 gramos (fase inicial) / más de 4 gramos por 100 gramos (fase definitiva)
- Contiene grasas trans: cualquier cantidad de origen industrial

**Para bebidas líquidas:**
- Alto en azúcar: más de 6 gramos por 100 mililitros / más de 5 gramos por 100 mililitros (fase definitiva)
- Alto en sodio: más de 100 miligramos por 100 mililitros
- Alto en grasas saturadas: más de 3 gramos por 100 mililitros

#### 3.1.3 Limitaciones del sistema actual de octógonos

Si bien el sistema de octógonos ha representado un avance importante en la comunicación nutricional al consumidor, presenta limitaciones estructurales que justifican el desarrollo de herramientas complementarias:

1. **Universalidad de los umbrales**: los octógonos aplican los mismos criterios a todos los consumidores sin considerar condiciones médicas específicas. Un producto sin advertencia de "alto en azúcar" según la norma peruana puede aún resultar inadecuado para un paciente diabético.

2. **Binariedad de la advertencia**: los octógonos indican únicamente si el producto supera o no un umbral, sin proveer información cuantitativa o comparativa que permita al consumidor evaluar el grado de exposición.

3. **Ausencia de recomendaciones**: cuando un producto tiene una advertencia, el consumidor no recibe sugerencias de alternativas más adecuadas.

4. **Cobertura limitada**: no todos los productos, especialmente los de importación reciente o de nichos específicos, cuentan con las advertencias correspondientes.

### 3.2 Planteamiento del Problema

Los usuarios peruanos con condiciones médicas crónicas enfrentan diariamente decisiones de consumo que impactan directamente en su salud. Esta problemática se manifiesta concretamente en tres dimensiones:

#### 3.2.1 Dimensión informativa

La información nutricional presente en las etiquetas requiere conocimientos técnicos para su interpretación adecuada. Términos como "carbohidratos disponibles", "grasas trans", "sodio equivalente" o "azúcares añadidos" no forman parte del vocabulario cotidiano del consumidor promedio, generando una barrera de acceso a la información relevante.

#### 3.2.2 Dimensión de personalización

Un paciente diagnosticado con diabetes tipo 2 requiere controlar estrictamente su ingesta de azúcares simples. Un paciente hipertenso debe monitorear su consumo de sodio. Un paciente con dislipidemia debe limitar las grasas saturadas. Sin embargo, la información nutricional disponible en las etiquetas y en las aplicaciones existentes es la misma para todos los consumidores, independientemente de su condición clínica.

#### 3.2.3 Dimensión de toma de decisiones

Frente a la góndola del supermercado, el consumidor debe procesar en segundos información compleja: leer la etiqueta, identificar los valores relevantes según su condición, compararlos con umbrales que probablemente desconoce, y decidir la compra. Este proceso cognitivo es demandante y con frecuencia se resuelve por hábitos o impulsos, sin considerar el impacto en la salud.

### 3.3 Formulación del Problema

**¿De qué manera se puede facilitar la toma de decisiones alimentarias informadas por parte de usuarios peruanos con condiciones médicas específicas mediante el uso de una aplicación móvil que integre análisis nutricional personalizado y umbrales oficiales del Ministerio de Salud del Perú?**

### 3.4 Justificación

#### 3.4.1 Justificación social

De acuerdo con las cifras del INEI, más de doce millones de peruanos padecen o están en riesgo de padecer enfermedades cardiovasculares o metabólicas asociadas a la alimentación. La disponibilidad de una herramienta gratuita, accesible desde cualquier smartphone con Android, que facilite el análisis nutricional personalizado, contribuye directamente a la prevención de complicaciones asociadas y al empoderamiento del paciente sobre su propia salud.

#### 3.4.2 Justificación tecnológica

El proyecto integra un stack completo de tecnologías móviles modernas, permitiendo demostrar el dominio integral de las herramientas del curso: desarrollo nativo con Kotlin, arquitectura MVVM con separación en capas, consumo de APIs REST mediante Retrofit, base de datos relacional MySQL desplegada en el clúster Kubernetes, autenticación con Firebase Authentication, escaneo de códigos de barras con Google ML Kit, containerización con Docker, orquestación con Kubernetes y conectividad segura mediante VPN WireGuard. Esta integración es representativa de los proyectos reales del mercado laboral actual.

#### 3.4.3 Justificación académica

El proyecto responde íntegramente a los requerimientos establecidos por el curso de Tecnologías Móviles:

- Aplicación móvil funcional con lenguaje moderno (Kotlin).
- Base de datos relacional (MySQL 8.0 desplegada en Kubernetes).
- Consumo de web services (Open Food Facts API y microservicio propio).
- Manejo de seguridad multicapa (Firebase Auth, HTTPS/TLS, VPN, aislamiento de datos).

Adicionalmente, incorpora aspectos que van más allá del alcance mínimo, como la implementación estricta del patrón MVVM en las once actividades, la organización profesional en paquetes semánticos, y el despliegue de un microservicio institucional en infraestructura Kubernetes.

#### 3.4.4 Justificación económica

NutriAlerta se distribuye como aplicación gratuita, sin publicidad, sin recolección de datos con fines comerciales y sin dependencia de servicios de pago. El uso de Firebase Authentication en su plan gratuito (Spark Plan) para la gestión de credenciales, junto con MySQL desplegado en la infraestructura Kubernetes institucional de la UCSM, permite operar la aplicación con costo cero para los usuarios finales, garantizando la sostenibilidad económica del proyecto en su fase inicial.

### 3.5 Objetivos

#### 3.5.1 Objetivo General

Desarrollar una aplicación móvil Android denominada NutriAlerta que permita a usuarios con condiciones médicas específicas analizar productos alimenticios de forma personalizada mediante el escaneo de códigos de barras y búsqueda por nombre, generando un veredicto nutricional adaptado a su perfil de salud y basado en los umbrales oficiales del Ministerio de Salud del Perú y las guías internacionales de la Organización Mundial de la Salud.

#### 3.5.2 Objetivos Específicos

1. Implementar un sistema de autenticación de usuarios seguro utilizando **Firebase Authentication**, con soporte para registro e inicio de sesión mediante correo electrónico y contraseña.

2. Diseñar un modelo de datos relacional en **MySQL** con seis tablas normalizadas, foreign keys y constraints, desplegado en el clúster Kubernetes institucional UCSM y accesible a través del microservicio Node.js con Express.

3. Consumir la API pública de **Open Food Facts** para obtener la información nutricional de productos alimenticios, cubriendo tanto búsqueda por nombre como consulta directa por código de barras.

4. Integrar la funcionalidad de escaneo de códigos de barras en tiempo real utilizando el módulo BarcodeScanner de **Google ML Kit**, con soporte para los formatos internacionales EAN-13, EAN-8, UPC-A y UPC-E.

5. Desarrollar un motor de veredicto propio, denominado **VeredictoEngine**, que evalúe los productos según el perfil médico del usuario, aplicando los umbrales oficiales del Manual de Advertencias Publicitarias del Ministerio de Salud del Perú.

6. Implementar funcionalidades complementarias como historial cronológico de consumos, sistema de favoritos, recomendación de alternativas saludables y estadísticas semanales personalizadas.

7. Aplicar el patrón arquitectónico **Model-View-ViewModel (MVVM)** en las once actividades de la aplicación, siguiendo principios de Clean Architecture mediante la organización del código en paquetes semánticos con responsabilidades bien delimitadas.

8. Desarrollar y desplegar un microservicio complementario en la infraestructura **Kubernetes** institucional de la UCSM, ofreciendo funcionalidades exclusivas para la comunidad universitaria.

9. Implementar mecanismos de seguridad en múltiples capas que protejan la información sensible de salud de los usuarios: autenticación, cifrado en tránsito, aislamiento de datos, procesamiento local del veredicto.

10. Documentar exhaustivamente el proyecto mediante informe final, manual técnico y manual de usuario, siguiendo estándares profesionales de documentación de software.

### 3.6 Alcance

#### 3.6.1 Alcance funcional

- Aplicación móvil nativa Android compatible desde la versión 7.0 (API 24) en adelante.
- Once pantallas funcionales interconectadas: Inicio de Sesión, Registro, Perfil de Salud, Menú principal, Buscar, Detalle de Producto, Favoritos, Historial, Estadísticas, UCSM y Perfil Resumen.
- Análisis nutricional personalizado para tres condiciones médicas prevalentes en Perú: diabetes mellitus, hipertensión arterial y dislipidemias (colesterol elevado).
- Gestión de alergias alimentarias y preferencias dietéticas (vegetariana, vegana, otras).
- Registro histórico cronológico de consumos con veredictos asociados.
- Sistema de favoritos para acceso rápido a productos frecuentes.
- Estadísticas semanales de consumo adaptadas al perfil médico.
- Objetivos diarios de azúcar, sodio y calorías con seguimiento en tiempo real.
- Recomendación automática de alternativas cuando un producto recibe veredicto rojo.
- Sección exclusiva UCSM con consejos nutricionales rotativos y buzón de sugerencias.

#### 3.6.2 Alcance técnico

- Autenticación de usuarios delegada a **Firebase Authentication** como servicio especializado de gestión de credenciales.
- Base de datos relacional **MySQL 8.0** con seis tablas normalizadas (usuarios, condiciones, alergias, preferencias, favoritos, consumos), foreign keys con CASCADE y una vista para consultas con JOIN.
- MySQL desplegado como pod persistente en el clúster **Kubernetes** de la EPIS-UCSM, con PersistentVolumeClaim de 2 GB que garantiza la durabilidad de los datos ante reinicios del pod.
- Backend de acceso a datos implementado en **Node.js con Express**, containerizado con Docker y orquestado con Kubernetes en el mismo namespace institucional. Expone endpoints REST que traducen las peticiones HTTP en consultas SQL parametrizadas.
- Consumo de la API pública de **Open Food Facts** para obtener información nutricional de más de dos millones de productos alimenticios.
- Acceso al microservicio mediante **VPN WireGuard** institucional, con cifrado extremo a extremo mediante ChaCha20-Poly1305.
- Panel administrativo web con autenticación por cookies y tokens criptográficos con expiración horaria, que incluye métricas de uso y un módulo CRUD completo para la gestión visual de los datos en MySQL.

#### 3.6.3 Alcance de documentación

- Informe Final del Proyecto conforme al formato institucional.
- Manual Técnico con arquitectura, modelo de datos, seguridad, estructura de código y guía de despliegue.
- Manual de Usuario con capturas y flujo detallado.
- Presentación en veintitrés diapositivas para exposición oral.
- Código fuente completo debidamente organizado y comentado.

### 3.7 Limitaciones

Se identifican las siguientes limitaciones del alcance del proyecto:

- **Dependencia de datos externos**: la calidad del análisis nutricional depende directamente de la información disponible en Open Food Facts. Aunque esta base de datos supera los dos millones de productos registrados, no todos cuentan con información nutricional completa, particularmente productos de marcas locales de menor difusión.

- **Cobertura de condiciones médicas**: la primera versión de la aplicación contempla únicamente tres condiciones médicas (diabetes, hipertensión, colesterol alto). Otras condiciones prevalentes como enfermedad renal crónica, hipotiroidismo o enfermedad celíaca no están completamente cubiertas por reglas específicas.

- **Dependencia de conectividad**: la aplicación requiere conexión activa a internet para consultar Open Food Facts y para sincronizar el perfil, favoritos, consumos y estadísticas con el backend MySQL institucional. No dispone de un modo offline con almacenamiento local persistente (Room o SQLite).

- **No sustituye asesoría profesional**: la aplicación es una herramienta de apoyo a la decisión, no un instrumento de diagnóstico ni un sustituto de la consulta con nutricionistas o médicos especialistas.

- **Funciones institucionales restringidas**: las funcionalidades exclusivas UCSM (consejos y sugerencias) solo son accesibles desde dispositivos conectados a la VPN institucional, limitando su uso al ámbito de la comunidad universitaria.

- **Único idioma**: la aplicación está disponible únicamente en español, sin soporte para localización en otros idiomas.

---

## 4. CAPÍTULO II: ESTADO DEL ARTE Y MARCO TEÓRICO

### 4.1 Estado del Arte

El desarrollo de aplicaciones móviles orientadas a la nutrición ha experimentado un crecimiento significativo en la última década, motivado por el aumento de la conciencia sanitaria de los consumidores y el avance de tecnologías como el escaneo de códigos de barras y las bases de datos colaborativas de productos. A continuación, se presenta un análisis comparativo de las aplicaciones más representativas del sector.

#### 4.1.1 Yuka (Francia, 2017)

Yuka es una aplicación móvil desarrollada por Yuca SAS que permite escanear productos alimenticios y cosméticos para obtener una calificación en escala de 0 a 100 puntos. Su algoritmo se basa en el sistema Nutri-Score de origen europeo, complementado con evaluaciones de aditivos y presencia de ingredientes considerados problemáticos. Alcanzó rápida popularidad en Europa, con más de treinta millones de usuarios activos al año 2023.

**Limitaciones identificadas:**
- Utiliza el sistema Nutri-Score europeo, no adaptado a la normativa peruana.
- No personaliza la evaluación según condiciones médicas del usuario.
- Sus recomendaciones tienen sesgo hacia productos europeos.

#### 4.1.2 MyFitnessPal (Estados Unidos, 2005)

MyFitnessPal, adquirida por Under Armour en 2015 y posteriormente por Francisco Partners en 2020, es una de las aplicaciones más veteranas en el segmento. Su enfoque principal es el seguimiento calórico diario, mediante el registro manual o por escaneo de todos los alimentos consumidos por el usuario.

**Limitaciones identificadas:**
- Requiere registro manual sistemático, generando alta carga cognitiva.
- No genera veredictos ni advertencias personalizadas ante productos específicos.
- Su base de datos, aunque extensa, tiene alta variabilidad de calidad al ser alimentada por los propios usuarios.

#### 4.1.3 Open Food Facts App (Francia, 2012)

Aplicación oficial del proyecto Open Food Facts, permite escanear productos y obtener toda la información nutricional disponible en su base de datos colaborativa. Es open source y funciona como interfaz de consulta a la base de datos mundial.

**Limitaciones identificadas:**
- Presenta información sin realizar análisis personalizado.
- No incorpora umbrales oficiales de ninguna normativa nacional específica.
- Requiere alto conocimiento nutricional para interpretar los datos.

#### 4.1.4 ScanEat (España, 2019)

Aplicación española que replica el modelo de Yuka con enfoque en el mercado hispanohablante. Utiliza principalmente los sistemas Nutri-Score y NOVA para clasificar los productos.

**Limitaciones identificadas:**
- No adaptada al contexto normativo peruano.
- Sin personalización por condiciones médicas.

#### 4.1.5 Aplicaciones locales peruanas

Se identificaron algunas iniciativas locales de menor escala, principalmente desarrolladas por estudiantes universitarios o proyectos de emprendimiento incipiente. Ninguna de las revisadas al momento del desarrollo del presente proyecto contaba con:

- Base de datos de productos con cobertura significativa.
- Integración con normativa oficial del MINSA.
- Análisis personalizado según perfil médico.
- Despliegue estable y disponibilidad en Play Store.

#### 4.1.6 Análisis comparativo

| Característica | Yuka | MyFitnessPal | OFF App | ScanEat | NutriAlerta |
|----------------|------|--------------|---------|---------|-------------|
| Escaneo de códigos | Sí | Sí | Sí | Sí | Sí |
| Base de datos amplia | Sí | Sí | Sí | Media | Sí (OFF) |
| Personalización médica | No | No | No | No | **Sí** |
| Umbrales peruanos | No | No | No | No | **Sí** |
| Recomendación de alternativas | Limitada | No | No | No | **Sí** |
| Gratuita | Sí (con premium) | Sí (con premium) | Sí | Sí | Sí |
| Enfoque local | No | No | No | No | **Sí (UCSM)** |

#### 4.1.7 Diferenciación de NutriAlerta

A partir del análisis comparativo, NutriAlerta se posiciona con las siguientes diferenciaciones:

1. **Contextualización peruana**: integra los umbrales oficiales del Manual de Advertencias del MINSA, siendo la única aplicación en su categoría que aplica esta normativa nacional.

2. **Personalización médica**: adapta el análisis a las condiciones médicas específicas declaradas por el usuario, generando veredictos diferenciados para diferentes perfiles.

3. **Recomendación proactiva**: cuando un producto recibe veredicto rojo, sugiere activamente alternativas similares que sí sean aptas para el perfil del usuario.

4. **Vinculación institucional**: incorpora una sección exclusiva para la comunidad UCSM, generando identidad y valor agregado para el usuario universitario.

### 4.2 Marco Teórico

#### 4.2.1 Desarrollo móvil nativo con Kotlin

Kotlin es un lenguaje de programación estáticamente tipado desarrollado inicialmente por JetBrains en 2011, con su primera versión estable liberada en 2016. En Google I/O 2017, Google anunció el soporte oficial de Kotlin como lenguaje de primera clase para el desarrollo Android, y en 2019 lo declaró como su lenguaje preferido para nuevas aplicaciones.

**Características técnicas relevantes:**
- **Null safety**: el sistema de tipos distingue entre tipos que admiten valores nulos y los que no, previniendo en tiempo de compilación una categoría amplia de errores en tiempo de ejecución (NullPointerException).
- **Funciones de extensión**: permiten agregar funcionalidad a clases existentes sin heredar de ellas, facilitando la escritura de código idiomático.
- **Corrutinas**: mecanismo nativo para la programación asíncrona, más eficiente y legible que los hilos tradicionales o los callbacks.
- **Interoperabilidad completa con Java**: permite mezclar código Kotlin y Java en un mismo proyecto, facilitando la migración progresiva.
- **Sintaxis concisa**: reduce significativamente la verbosidad respecto a Java, mejorando la legibilidad y velocidad de desarrollo.

#### 4.2.2 Patrón arquitectónico Model-View-ViewModel (MVVM)

El patrón MVVM fue formalizado por John Gossman en Microsoft en el año 2005, en el contexto del desarrollo con Windows Presentation Foundation (WPF). Su propósito es separar las responsabilidades de una aplicación con interfaz gráfica en tres capas bien definidas:

- **Model (Modelo)**: representa los datos y la lógica de negocio. Es independiente de la interfaz de usuario.
- **View (Vista)**: es la capa de presentación, encargada exclusivamente de mostrar información al usuario y capturar sus interacciones. No contiene lógica de negocio ni de aplicación.
- **ViewModel**: actúa como intermediario entre la Vista y el Modelo. Expone estado observable que la Vista consume y ejecuta las operaciones que la Vista solicita, sin conocer detalles específicos de la interfaz.

**Ventajas del patrón MVVM:**
- **Testabilidad**: la lógica en el ViewModel puede probarse de forma unitaria sin dependencias de la interfaz gráfica.
- **Reusabilidad**: un mismo ViewModel puede servir a múltiples Vistas.
- **Mantenibilidad**: la separación clara de responsabilidades facilita la evolución del código.
- **Independencia del ciclo de vida**: en Android, los ViewModels sobreviven a rotaciones de pantalla y otros cambios de configuración.

#### 4.2.3 Clean Architecture

Clean Architecture es un enfoque de diseño de software propuesto por Robert C. Martin (Uncle Bob) en el año 2012. Su idea central es organizar el código en capas concéntricas donde la regla de dependencias establece que las capas internas no deben conocer detalles de las capas externas.

Las capas propuestas, de más externa a más interna, son:

1. **Frameworks y Drivers**: contiene el código que interactúa con detalles externos (interfaz gráfica, base de datos, red).
2. **Adaptadores de Interfaz**: adapta los datos del formato de las capas externas al formato de las capas internas (por ejemplo, ViewModels y Repositorios).
3. **Casos de Uso**: contiene las reglas específicas de la aplicación, describiendo qué hace el sistema.
4. **Entidades**: contiene las reglas de negocio más generales, independientes de la aplicación particular.

En el presente proyecto, se aplican los principios de Clean Architecture sin implementar estrictamente todas sus capas. El motor de veredicto opera de forma completamente independiente de la interfaz, la base de datos y los servicios de red, cumpliendo con la regla de dependencias.

#### 4.2.4 Firebase Authentication como servicio de gestión de credenciales

Firebase Authentication es un servicio gestionado de Google, parte de la plataforma Firebase, especializado en la autenticación segura de usuarios en aplicaciones móviles y web. En el presente proyecto se utiliza **exclusivamente como servicio de autenticación**, no como base de datos.

**Características técnicas relevantes:**
- Gestiona el registro, inicio de sesión y recuperación de credenciales.
- Se encarga del hasheo seguro de contraseñas mediante algoritmos criptográficos estándar de la industria.
- Emite tokens JWT internos con validación automática.
- Soporta múltiples proveedores de autenticación (correo electrónico, Google, Facebook, teléfono).
- Escala automáticamente en la infraestructura de Google Cloud, con SLA superior al 99.95%.

**Ventajas de adopción:**
- Reducción del tiempo de desarrollo al evitar implementar autenticación desde cero.
- Nivel gratuito generoso: el plan Spark permite operar aplicaciones de tamaño mediano sin costo.
- Confiabilidad respaldada por la infraestructura de Google.

#### 4.2.5 MySQL como base de datos relacional principal

MySQL es un sistema de gestión de bases de datos relacionales (RDBMS) de código abierto, originalmente desarrollado por MySQL AB en 1995 y actualmente mantenido por Oracle Corporation. Es una de las bases de datos más utilizadas en el mundo, presente en aplicaciones web de gran escala y sistemas empresariales.

**Características técnicas relevantes para el proyecto:**

- **Modelo relacional**: permite definir tablas con columnas tipadas, restricciones de integridad (PRIMARY KEY, FOREIGN KEY, UNIQUE) y relaciones explícitas entre entidades.
- **Motor InnoDB**: soporta transacciones ACID, garantizando la consistencia de operaciones que involucran múltiples tablas.
- **Foreign keys con CASCADE**: al eliminar un usuario, sus condiciones, alergias, preferencias, favoritos y consumos se eliminan automáticamente.
- **Vistas (VIEW)**: permiten encapsular consultas complejas con JOIN entre múltiples tablas, simplificando el acceso desde el backend.
- **Consultas agregadas**: SUM, AVG, GROUP BY para calcular estadísticas semanales de forma eficiente en el servidor.

En el proyecto, MySQL 8.0 se despliega como un pod de Kubernetes con un **PersistentVolumeClaim de 2 GB** que garantiza la durabilidad de los datos ante reinicios del pod. El acceso desde la aplicación Android se realiza siempre a través del microservicio Node.js con Express, que expone endpoints REST y traduce las peticiones HTTP en consultas SQL parametrizadas.

#### 4.2.6 Retrofit y consumo de APIs REST

Retrofit es una biblioteca open source desarrollada por Square Inc., utilizada para el consumo de APIs REST en aplicaciones Java y Kotlin. Su enfoque declarativo permite convertir interfaces de Kotlin en implementaciones concretas de peticiones HTTP mediante anotaciones.

**Componentes técnicos:**
- **Interfaz de servicio**: declara los endpoints como funciones anotadas con @GET, @POST, @PUT o @DELETE.
- **RetrofitClient**: configura la URL base, el cliente HTTP y los conversores de datos.
- **Conversores**: transforman las respuestas HTTP en objetos del lenguaje. Los más comunes son Gson y Moshi para JSON.
- **OkHttp**: es el cliente HTTP subyacente que utiliza Retrofit, encargado de gestionar las conexiones, caché, interceptores y compresión.

**Uso en NutriAlerta:**

Retrofit se utiliza para consumir dos APIs:
- La **API pública de Open Food Facts**, para búsqueda y consulta de productos alimenticios.
- El **microservicio institucional UCSM**, que expone endpoints REST para la gestión del perfil de usuario, favoritos, historial de consumos, estadísticas, consejos nutricionales y sugerencias, respaldados por la base de datos MySQL.

#### 4.2.7 Google ML Kit

Google ML Kit es un SDK de machine learning para móviles introducido por Google en el año 2018. Permite integrar funcionalidades de inteligencia artificial en aplicaciones Android e iOS sin requerir conocimientos avanzados en el área, mediante modelos preentrenados que ejecutan de forma local en el dispositivo.

**Módulos disponibles:**
- Detección y reconocimiento de texto (OCR).
- Escaneo de códigos de barras.
- Detección de rostros.
- Detección y seguimiento de objetos.
- Traducción entre idiomas.
- Reconocimiento del habla.

En el presente proyecto se utiliza específicamente el módulo **Barcode Scanning**, capaz de detectar y decodificar en tiempo real códigos de barras en los formatos EAN-13, EAN-8, UPC-A, UPC-E, Code 128, Code 39, Code 93, ITF, PDF417, QR Code, Data Matrix, entre otros. NutriAlerta habilita los formatos comúnmente utilizados en productos alimenticios: EAN-13, EAN-8, UPC-A y UPC-E.

#### 4.2.8 Open Food Facts

Open Food Facts es una base de datos colaborativa mundial de productos alimenticios, lanzada en Francia en el año 2012 por Stéphane Gigandet como respuesta a la necesidad de disponer de información nutricional abierta y accesible. Actualmente cuenta con más de dos millones de productos registrados y es alimentada por una comunidad de miles de contribuyentes voluntarios.

**Características técnicas:**
- **Licencia**: Open Database License (ODbL), que permite el uso libre de los datos siempre que se atribuya la fuente.
- **API REST**: disponible en dos versiones (v1 y v2), con endpoints para búsqueda por código de barras, búsqueda por texto y filtrado por facetas.
- **Formato de respuesta**: JSON estructurado con información nutricional, ingredientes, alérgenos, imágenes, categorías y evaluaciones (Nutri-Score, NOVA, Green-Score).
- **Sin autenticación requerida**: la API es de acceso público sin necesidad de API keys ni límites estrictos para uso razonable.

#### 4.2.9 Node.js con Express

Node.js es un entorno de ejecución de JavaScript del lado del servidor, construido sobre el motor V8 de Google Chrome. Lanzado en 2009 por Ryan Dahl, se caracteriza por su modelo de I/O no bloqueante orientado a eventos, ideal para aplicaciones de red de alta concurrencia.

Express es un framework web minimalista para Node.js, ampliamente adoptado en la industria. Ofrece una API simple para el enrutamiento HTTP, gestión de middleware y renderizado de vistas.

En el presente proyecto, el microservicio institucional UCSM se implementó en Node.js con Express, exponiendo endpoints REST agrupados en dos capas:

**Endpoints públicos (consumidos por la app Android):**
- Gestión de perfil de usuario (crear, leer, actualizar).
- Gestión de favoritos (listar, agregar, eliminar, verificar).
- Registro y consulta de historial de consumos.
- Cálculo de estadísticas semanales.
- Consulta del consejo del día y biblioteca de consejos.
- Envío de sugerencias por parte de usuarios.

**Endpoints administrativos (protegidos):**
- Autenticación administrativa con emisión de tokens.
- Panel CRUD para gestión visual de usuarios, favoritos y consumos.
- Consulta de métricas agregadas de uso del sistema.

El microservicio actúa como capa de acceso a la base de datos MySQL, ejecutando consultas SQL parametrizadas de forma segura.

#### 4.2.10 Docker y containerización

Docker es una plataforma open source, lanzada en 2013 por Docker Inc., que permite empaquetar aplicaciones junto con todas sus dependencias en unidades autocontenidas llamadas contenedores. Los contenedores son mucho más ligeros que las máquinas virtuales tradicionales, ya que comparten el kernel del sistema operativo anfitrión.

**Ventajas de la containerización:**
- **Portabilidad**: el contenedor incluye todo lo necesario, funcionando de manera idéntica en cualquier entorno.
- **Aislamiento**: cada contenedor ejecuta en un espacio de nombres aislado.
- **Eficiencia**: consumen menos recursos que las máquinas virtuales.
- **Versionado**: las imágenes tienen etiquetas versionadas, facilitando despliegues consistentes.

En el proyecto, el microservicio UCSM se empaquetó como imagen Docker publicada en Docker Hub (rosarioacp/mi-app), permitiendo su despliegue reproducible en cualquier entorno.

#### 4.2.11 Kubernetes y orquestación de contenedores

Kubernetes es un sistema de orquestación de contenedores open source, originalmente desarrollado por Google (basado en su sistema interno Borg) y donado a la Cloud Native Computing Foundation (CNCF) en 2015. Se ha convertido en el estándar de facto para la gestión de contenedores en producción.

**Funcionalidades principales:**
- **Despliegue automatizado**: permite declarar el estado deseado de la aplicación y Kubernetes se encarga de mantenerlo.
- **Escalado horizontal**: permite aumentar o disminuir el número de réplicas de un servicio dinámicamente.
- **Balanceo de carga**: distribuye el tráfico entre las réplicas de un servicio.
- **Auto-reparación**: reinicia contenedores que fallan y reemplaza los que no responden a las revisiones de salud.
- **Gestión de configuración**: separa la configuración del código mediante ConfigMaps y Secrets.

En el proyecto, el microservicio UCSM se desplegó en el clúster Kubernetes institucional de la Escuela Profesional de Ingeniería de Sistemas (EPIS-UCSM), en el namespace 2023400192, expuesto en el puerto 32486 del IP interno 172.16.10.31.

#### 4.2.12 VPN WireGuard

WireGuard es un protocolo de red privada virtual moderno, diseñado por Jason A. Donenfeld y aprobado en el kernel de Linux desde la versión 5.6 en 2020. Se caracteriza por:

- **Criptografía moderna**: utiliza ChaCha20-Poly1305 para cifrado autenticado, Curve25519 para intercambio de claves, BLAKE2s para hasheo y SipHash24 para tablas hash.
- **Base de código reducida**: aproximadamente 4000 líneas de código, frente a las cientos de miles de OpenVPN o IPsec. Esto facilita la auditoría y reduce la superficie de ataque.
- **Alto rendimiento**: benchmarks demuestran latencias y throughput superiores a alternativas tradicionales.
- **Configuración declarativa**: la configuración es simple, basada en pares de claves pública/privada.

En el proyecto, WireGuard se utiliza como mecanismo para acceder al microservicio institucional UCSM, replicando el escenario de un usuario que se conecta a la red universitaria.

### 4.3 Metodología de Desarrollo

#### 4.3.1 Marco de trabajo aplicado

El proyecto se desarrolló siguiendo una adaptación ágil del marco **SCRUM**, apropiada para el tamaño reducido del equipo (dos integrantes) y el plazo académico definido. Las adaptaciones incluyeron:

- Sprints semanales de siete días de duración.
- Reunión de planificación al inicio de cada sprint, con definición de tareas.
- Reunión de retrospectiva al cierre, para evaluar avances y ajustar el siguiente sprint.
- Comunicación diaria informal para reemplazar el daily standup tradicional.
- Product backlog mantenido en tablero digital con las columnas: Por hacer, En progreso, En revisión, Terminado.

#### 4.3.2 Herramientas de apoyo

- **Android Studio**: IDE oficial para el desarrollo Android.
- **Visual Studio Code**: editor para el desarrollo del microservicio.
- **Git y GitHub**: control de versiones y colaboración.
- **Docker Desktop**: para la containerización local.
- **Postman**: para pruebas de los endpoints REST.
- **Figma**: para el diseño de la interfaz.

---

## 5. CAPÍTULO III: ANÁLISIS DE REQUERIMIENTOS

### 5.1 Actores del Sistema

#### 5.1.1 Usuario final

Persona con o sin condiciones médicas específicas que desea analizar productos alimenticios antes de consumirlos. Es el actor principal del sistema, con acceso a la mayoría de las funcionalidades de la aplicación móvil.

**Perfil:**
- Rango de edad: 15 a 70 años.
- Nivel tecnológico: usuario básico de smartphone Android.
- Motivación principal: cuidar su salud, controlar su alimentación, entender qué está consumiendo.

**Interacciones:**
- Registra su cuenta en la aplicación.
- Completa su perfil de salud.
- Escanea o busca productos.
- Consulta el veredicto y las razones.
- Revisa su historial y estadísticas.
- Marca favoritos.
- Envía sugerencias al equipo UCSM.

#### 5.1.2 Administrador UCSM

Personal autorizado de la Escuela Profesional de Ingeniería de Sistemas de la UCSM, responsable de la gestión del microservicio institucional. Accede exclusivamente al panel administrativo desde dentro de la red universitaria.

**Perfil:**
- Docentes o personal técnico con credenciales autorizadas.
- Requiere conexión a la red UCSM o VPN institucional.

**Interacciones:**
- Autentica en el panel administrativo.
- Visualiza las sugerencias enviadas por los usuarios.
- Consulta el consejo del día actual.
- Revisa las métricas de uso del microservicio.
- Cierra sesión al finalizar.

### 5.2 Requisitos Funcionales

Los requisitos funcionales describen las capacidades específicas que el sistema debe proveer. Se organizan en seis grupos temáticos.

#### 5.2.1 Autenticación y gestión de perfil

| ID | Nombre | Descripción |
|----|--------|-------------|
| RF-01 | Registro de usuarios | El sistema deberá permitir el registro de nuevos usuarios mediante correo electrónico y contraseña utilizando Firebase Authentication. |
| RF-02 | Inicio de sesión | El sistema deberá autenticar a los usuarios registrados validando sus credenciales contra Firebase Authentication. |
| RF-03 | Cierre de sesión | El sistema deberá permitir al usuario cerrar sesión desde cualquier pantalla del menú principal. |
| RF-04 | Gestión del perfil de salud | El sistema deberá permitir al usuario registrar y modificar sus datos personales, condiciones médicas, alergias, tipo de dieta y preferencias alimentarias. |
| RF-05 | Visualización del perfil resumen | El sistema deberá mostrar un resumen de solo lectura del perfil del usuario, incluyendo IMC calculado y chips visuales de sus condiciones. |

#### 5.2.2 Consulta de productos

| ID | Nombre | Descripción |
|----|--------|-------------|
| RF-06 | Búsqueda por nombre | El sistema deberá permitir buscar productos alimenticios por nombre consumiendo la API pública de Open Food Facts. |
| RF-07 | Escaneo de códigos de barras | El sistema deberá permitir escanear códigos de barras EAN-13, EAN-8, UPC-A y UPC-E en tiempo real utilizando Google ML Kit. |
| RF-08 | Detalle del producto | El sistema deberá mostrar la información nutricional detallada del producto consultado, incluyendo imagen, marca, categorías, ingredientes y valores nutricionales por 100 gramos. |

#### 5.2.3 Análisis nutricional personalizado

| ID | Nombre | Descripción |
|----|--------|-------------|
| RF-09 | Análisis nutricional personalizado | El sistema deberá generar un veredicto con color (verde, amarillo o rojo) y razones explicativas, basado en las condiciones médicas del usuario y los umbrales del Manual de Advertencias Publicitarias del MINSA. |
| RF-10 | Recomendación de alternativas | El sistema deberá sugerir productos alternativos más saludables cuando el veredicto del producto consultado sea rojo. |

#### 5.2.4 Seguimiento y estadísticas

| ID | Nombre | Descripción |
|----|--------|-------------|
| RF-11 | Registro histórico de consumos | El sistema deberá guardar cronológicamente todos los productos consultados por el usuario con su veredicto correspondiente y timestamp. |
| RF-12 | Gestión de favoritos | El sistema deberá permitir al usuario marcar productos como favoritos y consultarlos en una sección dedicada de acceso rápido. |
| RF-13 | Estadísticas semanales personalizadas | El sistema deberá mostrar gráficos de consumo semanal adaptados al perfil médico del usuario, priorizando la métrica más relevante para su condición. |
| RF-14 | Objetivos diarios | El sistema deberá mostrar el seguimiento diario de azúcar, sodio y calorías consumidas respecto a los límites diarios recomendados por la Organización Mundial de la Salud. |

#### 5.2.5 Sección exclusiva UCSM

| ID | Nombre | Descripción |
|----|--------|-------------|
| RF-15 | Consejo destacado del día | El sistema deberá mostrar diariamente un consejo nutricional destacado, obtenido desde el microservicio institucional UCSM. |
| RF-16 | Biblioteca de consejos | El sistema deberá permitir al usuario consultar la biblioteca completa de consejos nutricionales disponibles en el microservicio. |
| RF-17 | Envío de sugerencias | El sistema deberá permitir a los usuarios enviar sugerencias al equipo administrador UCSM. |

#### 5.2.6 Panel administrativo

| ID | Nombre | Descripción |
|----|--------|-------------|
| RF-18 | Autenticación administrativa | El panel administrativo deberá autenticar a los administradores mediante usuario y contraseña, emitiendo un token criptográfico con expiración horaria. |
| RF-19 | Visualización de sugerencias | El panel deberá permitir al administrador visualizar todas las sugerencias enviadas por los usuarios. |
| RF-20 | Métricas de uso | El panel deberá mostrar métricas de uso del microservicio, incluyendo cantidad de consultas por endpoint. |
| RF-21 | Panel CRUD MySQL | El panel deberá permitir al administrador visualizar, editar y eliminar usuarios, favoritos y consumos de la base de datos MySQL a través de una interfaz web. |

### 5.3 Requisitos No Funcionales

Los requisitos no funcionales describen las cualidades y restricciones del sistema.

#### 5.3.1 Seguridad

| ID | Descripción |
|----|-------------|
| RNF-01 | El sistema deberá gestionar las credenciales de los usuarios mediante Firebase Authentication, garantizando el hasheo seguro y la protección de contraseñas. |
| RNF-02 | Toda comunicación entre la aplicación y los servicios externos (Firebase, Open Food Facts) deberá realizarse mediante HTTPS/TLS. |
| RNF-03 | El acceso a la base de datos MySQL deberá realizarse exclusivamente a través del microservicio Node.js, que filtra todas las consultas por el firebase_uid del usuario autenticado, garantizando el aislamiento de datos entre usuarios. |
| RNF-04 | El acceso al panel administrativo institucional deberá requerir autenticación adicional mediante tokens criptográficos con expiración horaria. |
| RNF-05 | El acceso al microservicio institucional deberá estar restringido mediante VPN WireGuard con cifrado punto a punto. |
| RNF-06 | La configuración Network Security Config de Android deberá restringir el tráfico HTTP en texto plano exclusivamente al IP del backend UCSM, requiriendo HTTPS para el resto de comunicaciones. |

#### 5.3.2 Privacidad

| ID | Descripción |
|----|-------------|
| RNF-07 | Los datos sensibles de salud del usuario deberán procesarse localmente en el dispositivo mediante el motor de veredicto, sin ser enviados a servidores externos para su análisis. |
| RNF-08 | El sistema no deberá recolectar datos personales con fines comerciales ni compartirlos con terceros. |

#### 5.3.3 Rendimiento

| ID | Descripción |
|----|-------------|
| RNF-09 | El escaneo de códigos de barras deberá procesarse en tiempo real, con una respuesta al usuario en menos de dos segundos desde la detección. |
| RNF-10 | La consulta a la API de Open Food Facts deberá completarse en menos de cinco segundos con conexión estable. |
| RNF-11 | La aplicación deberá cargar la pantalla principal en menos de tres segundos desde el inicio. |

#### 5.3.4 Escalabilidad

| ID | Descripción |
|----|-------------|
| RNF-12 | La aplicación deberá apoyarse en Firebase Authentication (que escala automáticamente en la infraestructura de Google) y en MySQL desplegado en Kubernetes con capacidad de escalado horizontal mediante la creación de réplicas adicionales del pod cuando la carga lo requiera. |
| RNF-13 | El microservicio institucional deberá estar containerizado con Docker y desplegado en Kubernetes, permitiendo escalado horizontal según demanda. |

#### 5.3.5 Mantenibilidad

| ID | Descripción |
|----|-------------|
| RNF-14 | El código fuente deberá organizarse en paquetes semánticos con responsabilidades bien definidas, siguiendo el patrón MVVM. |
| RNF-15 | Cada Activity deberá tener su ViewModel correspondiente, garantizando la separación estricta entre la interfaz y la lógica. |
| RNF-16 | La lógica de negocio (VeredictoEngine) deberá ser independiente de la interfaz y los servicios externos, permitiendo su reutilización. |

#### 5.3.6 Usabilidad

| ID | Descripción |
|----|-------------|
| RNF-17 | La interfaz deberá seguir los lineamientos de Material Design 3 y utilizar un lenguaje visual coherente en toda la aplicación. |
| RNF-18 | La paleta de colores deberá basarse en tonos verdes que evocan salud y frescura. |
| RNF-19 | Los textos deberán estar disponibles en español con uso correcto de tildes y caracteres especiales. |
| RNF-20 | Los mensajes al usuario deberán ser claros, evitando tecnicismos innecesarios. |

#### 5.3.7 Compatibilidad

| ID | Descripción |
|----|-------------|
| RNF-21 | La aplicación deberá ser compatible con dispositivos Android desde la versión 7.0 (API 24) en adelante. |
| RNF-22 | La aplicación deberá adaptarse a diferentes tamaños de pantalla, desde smartphones hasta tablets pequeñas. |

#### 5.3.8 Disponibilidad

| ID | Descripción |
|----|-------------|
| RNF-23 | Firebase Authentication garantiza una disponibilidad superior al 99.95% según el SLA de Google. El microservicio Node.js con MySQL, desplegado en Kubernetes, cuenta con reinicio automático ante fallos y persistencia de datos mediante PersistentVolumeClaim. |
| RNF-24 | El microservicio institucional deberá contar con reinicio automático mediante Kubernetes en caso de falla del contenedor. |

### 5.4 Restricciones del Sistema

#### 5.4.1 Restricciones técnicas

- La aplicación es exclusivamente para plataforma Android, sin versión para iOS ni web.
- Requiere conexión activa a internet para consultas y sincronización.
- Requiere permisos de cámara para el escaneo de códigos de barras.
- Requiere aproximadamente 50 MB de almacenamiento en el dispositivo.
- Las funcionalidades UCSM solo son accesibles desde la red universitaria o mediante VPN WireGuard.

#### 5.4.2 Restricciones normativas

- El sistema se apoya en los umbrales establecidos por el Decreto Supremo N° 017-2017-SA del Ministerio de Salud del Perú.
- Las guías de consumo diario se basan en las recomendaciones de la Organización Mundial de la Salud.
- El uso de datos de Open Food Facts se rige por la Open Database License (ODbL).

#### 5.4.3 Restricciones de alcance

- La aplicación no reemplaza la consulta con nutricionistas ni médicos.
- No emite diagnósticos ni realiza indicaciones terapéuticas.
- No tiene fines comerciales ni publicitarios en su versión académica.

### 5.5 Supuestos

Para el correcto funcionamiento del sistema, se asumen los siguientes supuestos:

- Los usuarios cuentan con dispositivos Android compatibles y conexión a internet.
- Los usuarios ingresan información veraz en su perfil de salud.
- La API de Open Food Facts se mantiene disponible y estable durante el uso de la aplicación.
- Los datos nutricionales de Open Food Facts son razonablemente precisos, dentro de los márgenes propios de una base de datos colaborativa.
- La infraestructura Kubernetes de la EPIS-UCSM permanece disponible para el microservicio institucional.

---

## 6. CONCLUSIONES

Al cierre del desarrollo del proyecto NutriAlerta, se plantean las siguientes reflexiones críticas:

### 6.1 La personalización médica cumple lo que promete

Un veredicto adaptado al perfil de salud cambia el valor de la información nutricional. La misma etiqueta de un producto se lee distinto para un diabético, un hipertenso o alguien con colesterol alto. La personalización dejó de ser una promesa de diseño para volverse un resultado tangible en cada pantalla de la aplicación.

### 6.2 Una herramienta de bolsillo para el supermercado

El escaneo de códigos de barras en tiempo real convierte a NutriAlerta en algo que cabe en la rutina real del usuario. Apuntar la cámara al producto y recibir un veredicto en segundos definió el proyecto. La usabilidad frente a la góndola fue el factor que marcó la diferencia respecto a otras herramientas de consulta nutricional.

### 6.3 Una API muy útil, pero con datos incompletos

Open Food Facts entregó más de dos millones de productos gratuitos, una fuente invaluable para un proyecto universitario. Aún así, no todos los productos tienen información nutricional completa, particularmente los de marcas locales de menor difusión. Es una herramienta potente cuya calidad depende de la comunidad que la alimenta.

### 6.4 Reconocer lo que la app no hace

NutriAlerta no diagnostica, no cura y no reemplaza a un nutricionista. Su rol es acompañar al usuario en decisiones cotidianas, no sustituir la evaluación profesional. Saber lo que la aplicación no debe hacer fue tan importante como decidir lo que sí hace. Este límite convierte una herramienta útil en una herramienta responsable.

### 6.5 Trabajo futuro

Se identifican las siguientes líneas de mejora para versiones posteriores:

- Implementación de notificaciones push con Firebase Cloud Messaging.
- Comparación de dos productos lado a lado.
- Migración arquitectural a Repository Pattern más estricto.
- Consulta directa con nutricionistas de la UCSM.
- Modo offline con almacenamiento local persistente.

---

## 7. REFERENCIAS BIBLIOGRÁFICAS

- Congreso de la República del Perú. (2013). *Ley N° 30021 - Ley de Promoción de la Alimentación Saludable para Niños, Niñas y Adolescentes*. Diario Oficial El Peruano.

- Donenfeld, J. A. (2020). *WireGuard: Next Generation Kernel Network Tunnel*. USENIX Security Symposium.

- Fowler, M. (2004). *Presentation Model*. Martin Fowler Blog. https://martinfowler.com/eaaDev/PresentationModel.html

- Google Developers. (2023). *Kotlin for Android Developers*. https://developer.android.com/kotlin

- Google Developers. (2024). *Firebase Authentication Documentation*. https://firebase.google.com/docs/auth

- Google Developers. (2024). *ML Kit Documentation*. https://developers.google.com/ml-kit

- Instituto Nacional de Estadística e Informática. (2022). *Encuesta Demográfica y de Salud Familiar - ENDES 2022*. Lima, Perú.

- JetBrains. (2024). *Kotlin Language Documentation*. https://kotlinlang.org/docs

- Kubernetes Documentation. (2024). *Concepts Overview*. https://kubernetes.io/docs/concepts

- Martin, R. C. (2012). *The Clean Architecture*. Clean Coder Blog.

- Ministerio de Salud del Perú. (2017). *Decreto Supremo N° 017-2017-SA - Reglamento de la Ley N° 30021*. Diario Oficial El Peruano, 16 de junio de 2017.

- Ministerio de Salud del Perú. (2019). *Manual de Advertencias Publicitarias*. Dirección General de Intervenciones Estratégicas en Salud Pública.

- Open Food Facts. (2024). *API Documentation v2*. https://openfoodfacts.github.io/openfoodfacts-server/api

- Oracle Corporation. (2024). *MySQL 8.0 Reference Manual*. https://dev.mysql.com/doc/refman/8.0/en/

- Organización Mundial de la Salud. (2015). *Guideline: Sugars intake for adults and children*. Ginebra: WHO Press.

- Organización Mundial de la Salud. (2020). *Guideline: Sodium intake for adults and children*. Ginebra: WHO Press.

- Square Inc. (2023). *Retrofit — A type-safe HTTP client for Android and Java*. https://square.github.io/retrofit

---

**FIN DEL INFORME**
