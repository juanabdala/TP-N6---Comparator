# RESPUESTAS.md

**TP — Ordenamiento de objetos: Comparable, Comparator y polimorfismo en acción**
**Programación III — UNLaR — 2026**

---

## Pregunta 1 (Ejercicio 1)

> ¿Por qué `Collections.sort()` no compila cuando le pasamos una `List<Estudiante>`? ¿Qué contrato exige Java que nuestra clase no está cumpliendo?

`Collections.sort(List<T> list)` está declarado en Java como:

```java
public static <T extends Comparable<? super T>> void sort(List<T> list)
```

La firma del método exige que el tipo `T` cumpla el límite genérico `T extends Comparable<? super T>`. Es decir, `sort()` solo acepta listas cuyos elementos sepan compararse a sí mismos a través del método `compareTo()`. Cuando `Estudiante` no implementa `Comparable`, el compilador no puede instanciar `T` con `Estudiante` porque no satisface esa cota, y el chequeo de tipos genéricos falla en tiempo de compilación (no en tiempo de ejecución).

El error real obtenido al compilar (ver comentario en `Ejercicio1_ErrorCompilacion.java`) es exactamente eso: el compilador reporta que no encuentra un método `sort` aplicable, porque la variable de inferencia de tipo tiene como cota superior `Comparable<? super T>` pero el tipo concreto (`EstudianteSinComparable`) no la cumple.

La razón de fondo es conceptual: Java no puede inventar un criterio de orden para una clase de dominio arbitraria. `Integer`, `String` o `LocalDate` ya traen su propio orden natural definido (ellos mismos implementan `Comparable`), pero una clase como `Estudiante` puede ordenarse de muchas formas distintas (por promedio, por edad, por nombre...), así que Java exige que el programador declare explícitamente cuál es ese orden, implementando la interfaz `Comparable<T>` y su método `compareTo()`.

---

## Pregunta 2 (Ejercicio 2)

> ¿Por qué elegiste el atributo `promedio` como orden natural? ¿Qué pasaría si mañana un nuevo requisito pide ordenar por `cantidadMateriasAprobadas`? ¿Modificarías `compareTo`? ¿Qué consecuencias tendría?

Elegí `promedio` como orden natural porque, dentro del dominio universitario que modela esta clase, es el criterio más "obvio" y universalmente entendido para responder la pregunta implícita de "¿quién va primero?": el mérito académico. Es el campo que con mayor frecuencia se usa por defecto en listados, rankings y reportes (por ejemplo, al mostrar un cuadro de mejores promedios), por lo que tiene sentido que sea *el* orden por defecto de la clase, sin necesidad de pasar un comparator adicional.

Si mañana apareciera un nuevo requisito que pidiera ordenar por `cantidadMateriasAprobadas`, **no modificaría `compareTo()`**. Hacerlo tendría dos consecuencias negativas:

1. **Rompería el contrato implícito en todo el código existente.** Cualquier parte del sistema que ya dependa de `Collections.sort(listaEstudiantes)` o de estructuras que usan el orden natural (por ejemplo, un `TreeSet<Estudiante>`) cambiaría de comportamiento silenciosamente, sin que su propio código haya cambiado. Eso es un acoplamiento oculto y peligroso.
2. **No escala.** Si después aparece un tercer criterio, y un cuarto, terminaríamos con un único `compareTo()` que se reescribe cada vez que cambia un requisito de negocio, en lugar de convivir varios criterios en paralelo.

La solución correcta es exactamente lo que hace este TP en la Parte 3: dejar `compareTo()` tal cual (con el orden natural por promedio) y crear un `Comparator<Estudiante>` externo para `cantidadMateriasAprobadas` (Ejercicio 4), que se aplica puntualmente con `list.sort(comparator)` donde se necesite, sin tocar la clase de dominio.

---

## Pregunta 3 (Ejercicio 3)

> `Comparable` nos ata a un único criterio de ordenamiento. ¿Qué problemas de diseño introduce esto si nuestro sistema necesitara ordenar la misma lista de estudiantes de 4 formas distintas según el contexto? Relacioná tu respuesta con los principios de responsabilidad única (SRP) y abierto/cerrado (OCP).

Si solo tuviéramos `Comparable` y necesitáramos 4 criterios de orden distintos, las únicas opciones serían igual de malas:

- Cambiar el cuerpo de `compareTo()` cada vez que cambia el contexto de uso (imposible: solo puede haber un `compareTo()` por clase, y además rompería a todo el que dependa del orden natural existente).
- Crear 4 subclases de `Estudiante`, una por cada criterio, solo para sobrescribir `compareTo()` (un sinsentido conceptual: esas subclases no representan tipos distintos de estudiante, son la misma entidad con distinta forma de comparar).
- Escribir métodos de ordenamiento ad-hoc fuera de la clase, sin usar `Comparable` ni `Comparator`, reimplementando lógica de sort a mano.

Las tres alternativas violan principios básicos de diseño orientado a objetos:

- **SRP (responsabilidad única):** `Estudiante` es una clase de dominio; su responsabilidad es modelar los datos de un estudiante, no decidir los infinitos criterios bajo los cuales el sistema podría querer ordenar listas de estudiantes. Forzar todos esos criterios dentro de `compareTo()` mezcla "qué es un estudiante" con "cómo lo quiere ordenar cada pantalla/reporte del sistema", que son responsabilidades distintas y que cambian por razones distintas.
- **OCP (abierto/cerrado):** la clase debería estar abierta a extensión (agregar nuevos criterios de orden) pero cerrada a modificación (no debería ser necesario tocar el código fuente de `Estudiante` cada vez que aparece un nuevo criterio). Con un único `compareTo()`, cada nuevo requisito de orden obliga a modificar la clase existente, exactamente lo que OCP busca evitar.

`Comparator<T>` resuelve ambos problemas: cada criterio vive en su propio objeto (lambda, method reference o clase), externo a `Estudiante`. Agregar un quinto criterio de orden es simplemente escribir un `Comparator` nuevo, sin tocar una sola línea de la clase de dominio. Es, en esencia, una aplicación directa del patrón Strategy (ver también Pregunta 5).

---

## Pregunta 4 (Ejercicio 6)

> Explicá con tus palabras qué es un overflow de enteros, por qué el "truco de la resta" lo provoca, qué parte del contrato de `Comparator` rompe, y por qué `Integer.compare()` no sufre este problema.

Un **overflow de enteros** ocurre cuando el resultado de una operación aritmética excede el rango de valores que el tipo de dato puede representar. En Java, `int` es de 32 bits con signo, así que su rango va de `-2147483648` (`Integer.MIN_VALUE`) a `2147483647` (`Integer.MAX_VALUE`). Si una operación da un resultado matemático fuera de ese rango, no se lanza ninguna excepción: el valor simplemente "da la vuelta" (wrap-around), usando aritmética modular en complemento a dos. El resultado pasa a tener un signo distinto del esperado, sin ningún aviso.

El "truco de la resta" (`(e1, e2) -> e1.getEdad() - e2.getEdad()`) provoca overflow porque calcula la diferencia entre dos enteros confiando en que el resultado siempre va a caber en un `int` y va a tener el signo correcto. Pero si, por ejemplo, `e1.getEdad()` es `Integer.MAX_VALUE` (2147483647) y `e2.getEdad()` es `-1`, la resta matemática da `2147483648`, un valor que necesita 33 bits y no entra en un `int`. Al desbordar, el resultado real que devuelve Java es `-2147483648`: un número **negativo**, cuando el resultado matemático real es positivo. Lo comprobé directamente invocando `compare(edadMaxima, edadNegativa)` en el código de la demo y obtuve exactamente ese valor negativo erróneo.

Esto rompe el contrato de `Comparator` en su cláusula más básica: el signo del resultado de `compare(a, b)` debe reflejar fielmente si `a` va antes, igual o después que `b`. Acá el comparator le miente al algoritmo de ordenamiento: le dice que el estudiante con edad `Integer.MAX_VALUE` va *antes* que el de edad `-1`, cuando en realidad debería ir claramente después. Como el contrato está roto, cualquier algoritmo de ordenamiento que confíe en ese comparator (incluido el `TimSort` que usa Java internamente) puede producir resultados incorrectos, inconsistentes o, en casos límite, lanzar `IllegalArgumentException: Comparison method violates its general contract!` al detectar la inconsistencia.

`Integer.compare(int x, int y)` no sufre este problema porque **no resta los valores**. Internamente compara `x` y `y` directamente (`return (x < y) ? -1 : ((x == y) ? 0 : 1)`), sin ninguna operación aritmética que pueda desbordar. Por eso siempre devuelve el signo correcto, sin importar cuán extremos sean los valores de entrada.

---

## Pregunta 5 (Ejercicio 8)

> ¿Qué patrón de diseño estás aplicando al usar un `Map<String, Comparator<T>>` en lugar de un `switch`? Explicá cómo se relaciona este patrón con el polimorfismo y por qué es preferible a la alternativa procedural.

El patrón aplicado es **Strategy**. Cada `Comparator<Estudiante>` del mapa es una "estrategia" intercambiable que encapsula un algoritmo concreto de comparación (por promedio, por edad, por nombre, etc.), todas ellas implementaciones de la misma interfaz funcional `Comparator<T>`. El `Map<String, Comparator<Estudiante>>` actúa como un catálogo de estrategias, y el código cliente (`EstudianteService.ordenar()`) no necesita saber *cómo* compara cada estrategia: solo necesita pedirle al mapa la estrategia correspondiente a la clave (`sortBy`) y aplicarla con `list.sort(comparator)`.

La relación con el polimorfismo es directa: aunque cada comparator se construye con una lambda o un method reference distinto, todos comparten el mismo tipo (`Comparator<Estudiante>`). El código que los usa (`list.sort(comparator)`) llama siempre al mismo método (`compare()`) sin que le importe cuál implementación concreta hay detrás. Es polimorfismo de comportamiento: distintas estrategias, misma interfaz, mismo punto de invocación. El mapa es simplemente el mecanismo que selecciona, en tiempo de ejecución, *qué* implementación polimórfica de `Comparator` corresponde a la clave pedida.

Esto es preferible a un `switch`/`if-else` por varias razones, otra vez relacionadas con SRP y OCP:

- **OCP:** agregar un nuevo criterio de orden significa agregar una entrada al mapa (en el constructor del service). Un `switch` en cambio obliga a abrir el método existente y agregar un nuevo `case`, modificando código que ya funcionaba y ya fue probado.
- **Cohesión:** con el mapa, la responsabilidad de "qué comparators existen" está centralizada y declarada de forma uniforme, en un solo lugar y con una sola forma (todas son entradas `clave -> Comparator`). Un `switch` mezcla la lógica de selección con la lógica de cada criterio dentro del propio bloque condicional, lo cual tiende a crecer de forma desordenada.
- **Testeable y extensible en runtime:** un mapa puede, en teoría, recibir nuevas estrategias dinámicamente (por ejemplo, registradas por otros módulos), algo que un `switch` no permite por estar fijado en tiempo de compilación.
- **Menos propenso a errores:** un `switch` mal mantenido puede olvidar un `break`, o el `default` puede quedar mal manejado. La búsqueda en un `Map` con `Map.get()` es uniforme y su caso "no encontrado" (`null`) se maneja en un único lugar (de ahí surge la excepción `CriterioOrdenamientoInvalidoException` del Ejercicio 9).

En definitiva, el `Map<String, Comparator<T>>` es una forma idiomática y muy liviana de implementar Strategy en Java moderno, aprovechando que `Comparator` ya es una interfaz funcional y que las lambdas/method references permiten declarar cada estrategia en una sola línea, sin necesidad de crear una clase concreta por cada criterio (como sí exigiría una implementación "clásica" de Strategy en libros como el de Gamma et al.).

---

*Cátedra Programación III — UNLaR, 2026.*
