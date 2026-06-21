# TP N6 - Comparable-Comparator

TP de Programación III (UNLaR) — Ordenamiento de objetos: `Comparable`, `Comparator` y polimorfismo en acción, sobre el dominio `Estudiante`.


Integrantes:

De la Fuente Abdala Juan Ignacio
Crespo Thomas
Quintero Paez Alejo Samuel
Balverdi Santiago

ISI

## Requisitos

- Java 21
- Maven 3.9+ (o el wrapper `./mvnw` si lo agregás con `mvn -N wrapper:wrapper`)

> Nota: el proyecto usa Spring Boot **3.5.14**, la última versión estable de
> la rama 3.x al momento de armar este TP (cumple el "3.4.x o superior" de
> la consigna). Se evitó saltar a Spring Boot 4.x a propósito, porque trae
> cambios de Spring Framework 7 que no aportan nada a los objetivos de este
> TP y podrían generar fricción innecesaria al evaluarlo.

## Cómo correr el proyecto

```bash
mvn spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

## Cómo correr los tests

```bash
mvn test
```

Incluye tests JUnit 5 para el anti-patrón de la resta (Ejercicio 6) y para `EstudianteService` (orden simple, multinivel y manejo del criterio inválido), con tests parametrizados (`@CsvSource`).

## Cómo correr las demos de consola (Ejercicios 1, 2, 4, 5 y 6)

Cada ejercicio de la Parte 1 a 3 tiene una clase con `main` independiente en el paquete `demos`, pensada para ejecutarse y observar la salida por consola sin necesidad de levantar el servidor Spring. La forma más simple, sin agregar plugins extra al `pom.xml`:

```bash
mvn compile
java -cp target/classes ar.edu.unlar.prog3.tpcomparablecomparator.demos.Ejercicio2_ComparableDemo
```

(O, más cómodo: abrir la clase en el IDE —VS Code o IntelliJ— y darle Run al método `main` directamente, clic derecho → Run.)

Clases disponibles (reemplazá el nombre en el comando de arriba):

- `Ejercicio1_ErrorCompilacion` — reproduce y documenta el error de compilación.
- `Ejercicio2_ComparableDemo` — orden natural por promedio descendente.
- `Ejercicio4_ComparatorsDemo` — comparators con lambda y method references.
- `Ejercicio5_CriteriosCompuestosDemo` — `thenComparing()` y `reversed()`.
- `Ejercicio6_AntiPatronRestaDemo` — bug de la resta vs. `Integer.compare()`.

## Endpoint REST (Ejercicios 7, 8, 9 y 10)

```
GET /api/estudiantes?sortBy={criterio}&order={asc|desc}
```

| Query param | Valores aceptados |
|---|---|
| `sortBy` | `promedio`, `edad`, `nombre`, `materiasAprobadas`, `legajo` |
| `order` | `asc` (default), `desc` |

### Ejemplos

```bash
# Default: promedio ascendente
curl "http://localhost:8080/api/estudiantes"

# Por edad, descendente
curl "http://localhost:8080/api/estudiantes?sortBy=edad&order=desc"

# Por nombre, ascendente
curl "http://localhost:8080/api/estudiantes?sortBy=nombre&order=asc"

# Criterio inválido -> HTTP 400 con JSON descriptivo
curl -i "http://localhost:8080/api/estudiantes?sortBy=colorFavorito"
```

### Orden multinivel (Ejercicio 10 — Opción A)

Separando `sortBy` y `order` por comas, el primer criterio es el principal y los siguientes desempatan en orden:

```bash
curl "http://localhost:8080/api/estudiantes?sortBy=promedio,edad&order=desc,asc"
```

## Estructura del proyecto

```
src/main/java/ar/edu/unlar/prog3/tpcomparablecomparator/
├── TpComparableComparatorApplication.java
├── model/Estudiante.java                  (Ejercicio 2 — Comparable)
├── repository/EstudianteRepository.java    (datos en memoria, Ejercicio 5.2)
├── service/EstudianteService.java          (Ejercicios 7, 8 y 10 — Strategy)
├── controller/EstudianteController.java    (Ejercicio 7)
├── exception/                              (Ejercicio 9 — manejo de errores)
└── demos/                                  (Ejercicios 1, 2, 4, 5 y 6 — mains de verificación)

src/test/java/.../
├── demos/Ejercicio6AntiPatronRestaTest.java
└── service/EstudianteServiceTest.java
```

Las respuestas a las 5 preguntas conceptuales están en [`RESPUESTAS.md`](./RESPUESTAS.md).
