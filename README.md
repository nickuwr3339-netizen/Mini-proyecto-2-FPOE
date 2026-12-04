# Mini Proyecto 2 Hangman

### Proyecto propuesto por la profesora Paola Johanna Rodriguez Carrillo y realizado por Nicolás Revelo Noreña (2537974) y Douglas Velez Monginaite (2516737) en la clase de Fundamentos de Programación Orientada a Eventos, Universidad del Valle 2026-II.

# Matriz de pruebas · Hangman

**Resultado de la ejecución final: 29 de 29 casos pasan.** Durante el proceso la matriz encontró dos fallos, que se corrigieron (ver [Historial de ejecuciones](#historial-de-ejecuciones)).

## Cómo se ejecutaron

- Cada caso se ejecutó sobre la **vista real** de la aplicación: el mismo `hangman-view.fxml`, `hangman.css` y `HangmanController` que usa el juego, en una ventana abierta.
- Las teclas de los casos P02 a P25 se enviaron como eventos `KEY_TYPED` de JavaFX, que es el mismo evento que recibe el controlador cuando se pulsa una tecla.
- P26 y P27 usan **pulsaciones reales del sistema operativo** (`javafx.scene.robot.Robot`). Así se comprueba que la letra llega al tablero sin escribirla en un campo.
- `palabras.txt` e `historial.txt` se crearon, vaciaron, borraron o bloquearon en una carpeta temporal para cada caso. Los archivos del proyecto no se tocaron.
  - «Inaccesible»: se le quitó al usuario el permiso de lectura con `icacls /deny` y se devolvió al terminar.
  - «Solo lectura»: se marcó el archivo como de solo lectura.
- El **resultado observado** es el texto que muestra la interfaz **tal como se ve en pantalla**. Si una etiqueta corta el texto con «...», el caso se marca como fallido aunque el texto interno sea correcto.
- La **evidencia** es una captura de la ventana tomada justo después de la acción, guardada en [`evidencias/`](evidencias/).
- Fecha de la ejecución final: 2 de diciembre de 2026.

## Matriz

### 1. Iniciar partida con palabras.txt válido

| ID | Caso | Condiciones iniciales | Acción | Resultado esperado | Resultado observado | Estado | Evidencia |
|---|---|---|---|---|---|---|---|
| P01 | Iniciar partida con palabras.txt válido | palabras.txt con 20 palabras. Nombre «Sara». | Pulsar **Nueva partida**. | Una casilla vacía por cada letra de la palabra elegida al azar y «Intentos restantes: 6 de 6». | Palabra elegida: «vista» (5 letras). Casillas: [ ][ ][ ][ ][ ]. «Intentos restantes: 6 de 6». |  Pasa | [P01.png](evidencias/P01.png) |
| P02 | Letra repetida en la palabra: se revelan todas sus posiciones | palabras.txt temporal con una sola palabra: «palabra». Partida nueva, 6 de 6. | Teclear **a**. | «_ A _ A _ _ A», mensaje «La letra A aparece 3 veces.», intentos 6 de 6. | Casillas: [ ][A][ ][A][ ][ ][A]. Mensaje: «La letra A aparece 3 veces.». «Intentos restantes: 6 de 6». |  Pasa | [P02.png](evidencias/P02.png) |

### 2. Letra incorrecta, letra repetida y dato inválido

| ID | Caso | Condiciones iniciales | Acción | Resultado esperado | Resultado observado | Estado | Evidencia |
|---|---|---|---|---|---|---|---|
| P03 | Letra incorrecta por primera vez | Partida con «palabra», A ya probada, 6 de 6. | Teclear **x**. | Se descuenta un intento: 6 de 6 → 5 de 6. Mensaje que informa que la X no está. | Antes: «Intentos restantes: 6 de 6». Después: «Intentos restantes: 5 de 6». Mensaje: «La letra X no está en la palabra. Pierdes un intento.». |  Pasa | [P03.png](evidencias/P03.png) |
| P04 | Repetir una letra incorrecta ya probada | La X ya se probó. 5 de 6. | Teclear **x** otra vez. | Los intentos no cambian (5 de 6). Mensaje «Ya probaste la letra X…». | Antes: «Intentos restantes: 5 de 6». Después: «Intentos restantes: 5 de 6». Mensaje: «Ya probaste la letra X. No se descuenta ningún intento.». |  Pasa | [P04.png](evidencias/P04.png) |
| P05 | Repetir una letra correcta ya probada | La A ya se probó y está revelada. 5 de 6. | Teclear **a** otra vez. | Casillas e intentos sin cambios. Mensaje «Ya probaste la letra A…». | Antes: «Intentos restantes: 5 de 6». Después: «Intentos restantes: 5 de 6». Casillas: [ ][A][ ][A][ ][ ][A]. Mensaje: «Ya probaste la letra A. No se descuenta ningún intento.». |  Pasa | [P05.png](evidencias/P05.png) |
| P06 | Dato inválido: un número (5) | Partida en curso. 5 de 6. Letras probadas: A, X. | Teclear un número (**5**). | Los intentos y las letras probadas no cambian. Mensaje que informa que no es una letra válida. | Antes: «Intentos restantes: 5 de 6». Después: «Intentos restantes: 5 de 6». Mensaje: ««5» no es una letra válida. Usa letras de la A a la Z, sin tildes. No se descuenta ningún intento.». |  Pasa | [P06.png](evidencias/P06.png) |
| P07 | Dato inválido: un espacio | Partida en curso. 5 de 6. Letras probadas: A, X. | Teclear un **espacio**. | Los intentos y las letras probadas no cambian. Mensaje que informa que no es una letra válida. | Antes: «Intentos restantes: 5 de 6». Después: «Intentos restantes: 5 de 6». Mensaje: «El espacio no es una letra válida. Usa letras de la A a la Z, sin tildes. No se descuenta ningún intento.». |  Pasa | [P07.png](evidencias/P07.png) |
| P08 | Dato inválido: una letra con tilde (á) | Partida en curso. 5 de 6. Letras probadas: A, X. | Teclear una letra con tilde (**á**). | Los intentos y las letras probadas no cambian. Mensaje que informa que no es una letra válida. | Antes: «Intentos restantes: 5 de 6». Después: «Intentos restantes: 5 de 6». Mensaje: ««á» no es una letra válida. Usa letras de la A a la Z, sin tildes. No se descuenta ningún intento.». |  Pasa | [P08.png](evidencias/P08.png) |
| P09 | Letra en mayúscula | Partida en curso con «palabra». | Teclear **P** (con Shift). | Se trata igual que «p»: se revela la P y no se descuenta intento. | Casillas: [P][A][ ][A][ ][ ][A]. Mensaje: «La letra P aparece 1 vez.». «Intentos restantes: 5 de 6». |  Pasa | [P09.png](evidencias/P09.png) |

### 3. Victoria, derrota y teclas después del resultado

| ID | Caso | Condiciones iniciales | Acción | Resultado esperado | Resultado observado | Estado | Evidencia |
|---|---|---|---|---|---|---|---|
| P10 | Victoria | Faltan L, B y R. historial.txt no existe. | Teclear **l**, **b**, **r**. | «Victoria», palabra revelada y una línea «Sara,palabra,Victoria,1» en historial.txt. | Estado: «Victoria». Casillas: [P][A][L][A][B][R][A]. «La palabra secreta era: PALABRA». «Resultado guardado en historial.txt». historial.txt: [Sara,palabra,Victoria,1]. |  Pasa | [P10.png](evidencias/P10.png) |
| P11 | Teclear después de la victoria | Partida ganada. historial.txt con 1 línea. | Teclear **z**. | La partida no cambia y no se agrega otro registro. | Casillas: [P][A][L][A][B][R][A]. Estado: «Victoria». Mensaje: «La partida terminó. Pulsa Nueva partida para jugar otra vez.». Líneas en historial.txt: 1. |  Pasa | [P11.png](evidencias/P11.png) |
| P12 | Derrota al sexto error | Partida nueva con «palabra». historial.txt con 1 línea. | Teclear seis letras que no están: **q w t y u i**. | «Derrota» al sexto error, palabra revelada, 0 de 6 y nueva línea «Sara,palabra,Derrota,6». | Estado: «Derrota». «Intentos restantes: 0 de 6». Casillas: [P][A][L][A][B][R][A] (en rojo). historial.txt: [Sara,palabra,Victoria,1, Sara,palabra,Derrota,6]. |  Pasa | [P12.png](evidencias/P12.png) |
| P13 | Teclear después de la derrota | Partida perdida. historial.txt con 2 líneas. | Teclear **a** (que sí está en la palabra). | No se revela la A, la partida no cambia y no se agrega otro registro. | Casillas: [P][A][L][A][B][R][A]. Estado: «Derrota». Mensaje: «La partida terminó. Pulsa Nueva partida para jugar otra vez.». Líneas en historial.txt: 2. |  Pasa | [P13.png](evidencias/P13.png) |

### 4. Historial

| ID | Caso | Condiciones iniciales | Acción | Resultado esperado | Resultado observado | Estado | Evidencia |
|---|---|---|---|---|---|---|---|
| P14 | Ver historial después de dos partidas | Se terminaron dos partidas (P10 y P12). | Pulsar **Ver historial**. | Se muestran 2 registros, una línea por partida, y se conserva la primera. | Título: «Historial de partidas (2)». Lista: [Sara · palabra · Victoria · 1 error, Sara · palabra · Derrota · 6 errores]. |  Pasa | [P14.png](evidencias/P14.png) |
| P14b | Volver a consultar el historial | Historial ya abierto con 2 registros. | Pulsar **Ver historial** otra vez. | La última partida aparece una sola vez (siguen siendo 2 registros). | Título: «Historial de partidas (2)». Registros: 2. |  Pasa | [P14b.png](evidencias/P14b.png) |
| P15 | Ver historial antes de que exista el archivo | historial.txt no existe. | Abrir la aplicación y pulsar **Ver historial**. | Mensaje «No hay partidas guardadas.» | Mensaje: «No hay partidas guardadas.». ¿Se creó historial.txt? no. |  Pasa | [P15.png](evidencias/P15.png) |
| P25 | Agregar al historial cuando la última línea no termina en salto de línea | historial.txt editado a mano: «Ana,sol,Victoria,0» sin salto de línea al final. | Ganar una partida. | El nuevo registro queda en su propia línea y se conserva el anterior. | historial.txt: [Ana,sol,Victoria,0, Sara,palabra,Victoria,0]. |  Pasa | [P25.png](evidencias/P25.png) |
| P25b | historial.txt inaccesible al consultar | historial.txt existe con 1 registro, pero se le quitó el permiso de lectura (icacls /deny). | Pulsar **Ver historial**. | Mensaje de error de lectura (no «No hay partidas guardadas.», porque el archivo sí existe). | Mensaje: «No se pudo leer historial.txt: acceso denegado.». |  Pasa | [P25b.png](evidencias/P25b.png) |

### 5. Nombre inválido, errores de palabras.txt y fallo al guardar

| ID | Caso | Condiciones iniciales | Acción | Resultado esperado | Resultado observado | Estado | Evidencia |
|---|---|---|---|---|---|---|---|
| P16 | Nombre vacío | palabras.txt válido. Campo de nombre vacío. | Pulsar **Nueva partida**. | No inicia la partida y muestra «Escribe el nombre del jugador.». | Error: «Escribe el nombre del jugador.». Casillas creadas: ninguna. |  Pasa | [P16.png](evidencias/P16.png) |
| P17 | Nombre con solo espacios | palabras.txt válido. Campo de nombre con solo espacios. | Pulsar **Nueva partida**. | No inicia la partida y muestra «Escribe el nombre del jugador.». | Error: «Escribe el nombre del jugador.». Casillas creadas: ninguna. |  Pasa | [P17.png](evidencias/P17.png) |
| P18 | Nombre con coma («Sara,Luis») | palabras.txt válido. Campo de nombre con coma («Sara,Luis»). | Pulsar **Nueva partida**. | No inicia la partida y muestra «El nombre no puede contener comas.». | Error: «El nombre no puede contener comas.». Casillas creadas: ninguna. |  Pasa | [P18.png](evidencias/P18.png) |
| P19 | palabras.txt ausente | palabras.txt no existe. Nombre «Sara». | Pulsar **Nueva partida**. | Mensaje de error y **Nueva partida** sigue disponible. | Estado: «No se pudo iniciar la partida». Mensaje: «No se encontró palabras.txt en la carpeta «run».». Botón habilitado: true. |  Pasa | [P19.png](evidencias/P19.png) |
| P20 | palabras.txt vacío | palabras.txt existe pero solo tiene líneas en blanco. | Pulsar **Nueva partida**. | Mensaje que indica que el archivo está vacío. Nueva partida sigue disponible. | Estado: «No se pudo iniciar la partida». Mensaje: «palabras.txt está vacío o no tiene palabras válidas.». |  Pasa | [P20.png](evidencias/P20.png) |
| P21 | palabras.txt inaccesible | palabras.txt existe, pero se le quitó el permiso de lectura al usuario (icacls /deny). | Pulsar **Nueva partida**. | Mensaje de error que indica que no se pudo leer. Nueva partida sigue disponible. | Estado: «No se pudo iniciar la partida». Mensaje: «No se pudo leer palabras.txt: acceso denegado.». |  Pasa | [P21.png](evidencias/P21.png) |
| P22 | Reintentar después de un error de archivo | Venía de P21 (error). Se devolvió el permiso de lectura a palabras.txt. | Pulsar **Nueva partida** otra vez. | La partida inicia normalmente. | Estado: «Pulsa una letra en el teclado». Casillas: [ ][ ][ ][ ][ ][ ][ ]. «Intentos restantes: 6 de 6». |  Pasa | [P22.png](evidencias/P22.png) |
| P23 | Nueva partida reinicia el tablero | Partida en curso: [ ][A][ ][A][ ][ ][A] · Intentos restantes: 5 de 6 · Letras probadas: A, X. | Pulsar **Nueva partida**. | Casillas vacías, sin letras probadas y 6 de 6. | Casillas: [ ][ ][ ][ ][ ][ ][ ]. «Intentos restantes: 6 de 6». Letras probadas: «». |  Pasa | [P23.png](evidencias/P23.png) |
| P24 | Fallo al escribir el historial | historial.txt con 1 línea y marcado como solo lectura. | Ganar una partida (teclear **p a l b r**). | Se informa el error de guardado y el resultado «Victoria» sigue visible. | Estado: «Victoria». Casillas: [P][A][L][A][B][R][A]. Aviso: «No se pudo guardar en historial.txt: historial.txt (Acceso denegado)». historial.txt: [Ana,sol,Victoria,0]. |  Pasa | [P24.png](evidencias/P24.png) |

### 6. Teclado físico

| ID | Caso | Condiciones iniciales | Acción | Resultado esperado | Resultado observado | Estado | Evidencia |
|---|---|---|---|---|---|---|---|
| P26 | Teclado físico: la letra se procesa sin escribirla en un campo | Partida nueva con «palabra». Ventana con el foco. | Pulsar la tecla **A** del teclado (evento real del sistema operativo). | Se revelan las A. No se escribe nada en el campo de nombre ni hace falta pulsar un botón. | Casillas: [ ][A][ ][A][ ][ ][A]. Campo de nombre: «Sara». Mensaje: «La letra A aparece 3 veces.». |  Pasa | [P26.png](evidencias/P26.png) |
| P27 | Teclado físico: escribir en el campo de nombre no cuenta como jugada | Partida en curso. El usuario hace clic en el campo de nombre. | Pulsar la tecla **L** del teclado. | La L se escribe en el nombre y no se procesa como jugada. | Campo de nombre: «Saral». Casillas: [ ][A][ ][A][ ][ ][A]. «Letras probadas: A» → «Letras probadas: A». |  Pasa | [P27.png](evidencias/P27.png) |

## Historial de ejecuciones

La matriz pide anotar el resultado real aunque la prueba falle. Estas fueron las ejecuciones:

| Ejecución | Casos | Resultado | Qué pasó |
|---|---|---|---|
| 1 | 28 | 27 pasan, **P21 falla** | Con `palabras.txt` sin permiso de lectura, la aplicación decía «No se encontró palabras.txt», aunque el archivo sí existía. Evidencia: [P21-antes-de-corregir.png](evidencias/P21-antes-de-corregir.png), [registro de la ejecución 1](evidencias/registro-pruebas-ejecucion1.txt). |
| 2 | 29 | 29 pasan según el texto interno | Se corrigió P21 y se agregó P25b. Pero al revisar las capturas se vio que los mensajes largos aparecían cortados con «...» en pantalla. Evidencia: [P06-antes-de-corregir.png](evidencias/P06-antes-de-corregir.png). |
| 3 | 29 | 25 pasan, **P06, P07, P08 y P19 fallan** | Primer intento de corrección (solo el FXML). Además, el ejecutor ahora compara el texto **visible**. Los cuatro mensajes seguían cortados: el intento no bastó. |
| 4 (final) | 29 | **29 pasan** | Después de la corrección 2. Las capturas de las tablas son de esta ejecución; el registro completo está en [registro-pruebas.txt](evidencias/registro-pruebas.txt). |

### Fallos encontrados y corregidos

El detalle completo (cómo reproducirlos, la causa, el cambio y el resultado al repetir la prueba) está en [registros-correccion.md](registros-correccion.md).

1. **Archivo inaccesible reportado como ausente (P21).**
   - Causa: `Files.exists()` devuelve `false` tanto si el archivo no existe como si no hay permiso para consultarlo.
   - Cambio en [WordRepository.java](../src/main/java/model/WordRepository.java):
     - usar `Files.notExists()`, que solo es `true` cuando es seguro que el archivo no existe;
     - capturar `AccessDeniedException` para mostrar «acceso denegado».
   - Se hizo lo mismo en [HistoryRepository.java](../src/main/java/model/HistoryRepository.java). Sin eso, un `historial.txt` inaccesible se mostraba como «No hay partidas guardadas» (caso P25b).
2. **Mensajes largos cortados con «...» (P06, P07, P08, P19).**
   - Causa: la ventana toma su alto una sola vez, al abrir. Cuando un mensaje necesita dos renglones no hay espacio, y JavaFX encoge la etiqueta a uno y recorta el texto.
   - Cambios:
     - en [hangman-view.fxml](../src/main/resources/ninguno/trabajo_revelo/view/hangman-view.fxml), las etiquetas de mensajes ahora ocupan el ancho del tablero (`prefWidth="0"`, `maxWidth="Infinity"`, `wrapText="true"`);
     - en [HangmanController.java](../src/main/java/controller/HangmanController.java), el nuevo método `fitWindowHeight()` agranda la ventana cuando el contenido ya no cabe;
     - el mensaje de archivo ausente muestra el nombre de la carpeta en vez de la ruta completa.

## Pruebas unitarias del modelo

# Registros de corrección · Hangman

Los dos problemas salieron al ejecutar la [matriz de pruebas](matriz-pruebas.md). Cada registro tiene el problema, cómo reproducirlo, la causa, el cambio y lo que se observó al repetir la prueba, con enlaces al código y a la evidencia.

> **Pendiente:** cuando suban el repositorio, agreguen en cada registro el enlace al commit de la corrección.

---

## Registro 1 · Un archivo inaccesible se reportaba como «no encontrado»

**Casos de la matriz:** P21 (`palabras.txt`) y P25b (`historial.txt`).

### Problema
Si `palabras.txt` existe pero el usuario no tiene permiso para leerlo, al pulsar **Nueva partida** la aplicación decía:

> No se encontró palabras.txt en …

El mensaje es falso: el archivo sí está. El enunciado distingue los dos casos («si el archivo falta, no se puede leer o está vacío»), y quien juega necesita saber cuál de ellos le pasó para poder arreglarlo.

### Cómo reproducirlo
1. Cerrar la aplicación y, en PowerShell, desde la carpeta del proyecto, quitarle al usuario el permiso de lectura de `palabras.txt`:
   ```powershell
   icacls palabras.txt /deny "$($env:USERNAME):(R)"
   ```
2. Ejecutar la aplicación, escribir un nombre y pulsar **Nueva partida**.
3. Resultado: «No se encontró palabras.txt…». Evidencia: [P21-antes-de-corregir.png](evidencias/P21-antes-de-corregir.png) y la línea P21 de [registro-pruebas-ejecucion1.txt](evidencias/registro-pruebas-ejecucion1.txt).
4. Devolver el permiso al terminar:
   ```powershell
   icacls palabras.txt /remove:d $env:USERNAME
   ```

### Causa
`WordRepository.loadWords()` revisaba primero si el archivo existía:

```java
if (!Files.exists(file)) {
    throw new IOException("No se encontró " + fileName + " en " + file.toAbsolutePath().getParent() + ".");
}
```

`Files.exists()` devuelve `false` en dos situaciones: cuando el archivo no existe y cuando **no se puede determinar** si existe. Sin permiso de lectura, Java no puede consultar los atributos del archivo, así que `exists()` devolvía `false` y el código entraba por la rama de «no se encontró». Nunca llegaba a intentar leerlo.

`HistoryRepository.readAll()` tenía el mismo error. Con un `historial.txt` bloqueado, **Ver historial** decía «No hay partidas guardadas» en vez de informar que no se pudo leer.

### Cambio
- [WordRepository.java, línea 43](../src/main/java/model/WordRepository.java#L43):
  - se usa `Files.notExists()`, que solo devuelve `true` cuando es **seguro** que el archivo no existe. En cualquier otro caso se intenta leer, y si falla se informa el error de lectura;
  - se captura `AccessDeniedException` para dar un mensaje claro.

  ```java
  if (Files.notExists(file)) {
      ...
      throw new IOException("No se encontró " + fileName + " en la carpeta «" + folder + "».");
  }
  ...
  } catch (AccessDeniedException e) {
      throw new IOException("No se pudo leer " + fileName + ": acceso denegado.", e);
  } catch (IOException e) {
      throw new IOException("No se pudo leer " + fileName + ": " + e.getMessage(), e);
  }
  ```
- [HistoryRepository.java, línea 58](../src/main/java/model/HistoryRepository.java#L58): el mismo cambio en `readAll()` y en la revisión de la última línea antes de agregar un registro.
- Se agregó a la matriz el caso **P25b** (`historial.txt` inaccesible al pulsar **Ver historial**), que antes no se probaba.

### Resultado al repetir la prueba
| Caso | Antes | Después |
|---|---|---|
| P21 | «No se encontró palabras.txt en …»  | «No se pudo leer palabras.txt: acceso denegado.»  ([P21.png](evidencias/P21.png)) |
| P25b | No existía el caso | «No se pudo leer historial.txt: acceso denegado.»  ([P25b.png](evidencias/P25b.png)) |

También se repitieron P19 (archivo ausente) y P20 (archivo vacío) para confirmar que el cambio no los afectó: los dos siguen pasando. Las 15 pruebas unitarias del modelo también pasan. Registro completo: [registro-pruebas.txt](evidencias/registro-pruebas.txt).

---

## Registro 2 · Los mensajes largos se cortaban con «...»

**Casos de la matriz:** P06, P07 y P08 (datos inválidos) y P19 (`palabras.txt` ausente).

### Problema
Los mensajes que no caben en un renglón se veían cortados. Por ejemplo, al teclear «5»:

> «5» no es una letra válida. Usa letras de la A a la Z, sin tildes. No se ...

Justo la parte que el enunciado exige informar (que **no se descuenta ningún intento**) quedaba oculta. Con `palabras.txt` ausente solo se leía «No se encontró palabras.txt en ...», sin decir dónde.

### Cómo reproducirlo
1. Ejecutar la aplicación, escribir un nombre y pulsar **Nueva partida**.
2. Teclear **5** (o un espacio, o **á**).
3. Resultado: el mensaje termina en «No se ...». Evidencia: [P06-antes-de-corregir.png](evidencias/P06-antes-de-corregir.png).

La primera revisión de la matriz no lo detectó, porque comparaba el texto interno de la etiqueta (`getText()`), que sí estaba completo. Se vio al revisar las capturas. Desde entonces el ejecutor de la matriz compara el texto **tal como se ve en pantalla** y marca como fallido cualquier caso donde aparezca «...».

### Causa
Eran dos problemas juntos:

1. **El ancho de la etiqueta.** La etiqueta tenía `wrapText="true"`, pero su ancho preferido es el del texto completo en un solo renglón. Como no cabe en el tablero, JavaFX la recorta en vez de partir el texto.
2. **El alto de la ventana.** La ventana toma su alto **una sola vez**, al abrir, cuando el mensaje está vacío. Si después el mensaje necesita dos renglones no hay espacio vertical, y el `VBox` encoge la etiqueta a un renglón, lo que también agrega «...».

### Cambio
**Primer intento (no bastó):** en [hangman-view.fxml](../src/main/resources/ninguno/trabajo_revelo/view/hangman-view.fxml#L39) las etiquetas de mensajes toman el ancho del tablero:

```xml
<Label fx:id="messageLabel" wrapText="true" textAlignment="CENTER" alignment="CENTER"
       prefWidth="0" maxWidth="Infinity"/>
```

Se repitió la matriz y **P06, P07, P08 y P19 siguieron fallando**. Eso mostró que también faltaba el alto (punto 2 de la causa).

**Segundo cambio:** el nuevo método [`fitWindowHeight()`](../src/main/java/controller/HangmanController.java#L189) en `HangmanController` agranda la ventana cuando el contenido ya no cabe. Solo la agranda, nunca la achica, para que no salte de tamaño con cada tecla. Se llama después de cada jugada, de **Nueva partida** y de **Ver historial**:

```java
private void fitWindowHeight() {
    Scene scene = root.getScene();
    if (scene == null || scene.getWindow() == null) {
        return;
    }
    root.applyCss();
    double missing = root.prefHeight(scene.getWidth()) - scene.getHeight();
    if (missing > 0.5) {
        scene.getWindow().setHeight(scene.getWindow().getHeight() + Math.ceil(missing));
    }
}
```

Además, el mensaje de archivo ausente ahora dice el nombre de la carpeta (por ejemplo, «No se encontró palabras.txt en la carpeta «Trabajo_Revelo».») en vez de la ruta completa. Una ruta no tiene espacios, así que no se puede partir en renglones.

### Resultado al repetir la prueba
| Caso | Antes | Después |
|---|---|---|
| P06 | «…sin tildes. No se ...»  | Mensaje completo en dos renglones  ([P06.png](evidencias/P06.png)) |
| P07 | «…sin tildes. ...»  | Mensaje completo  ([P07.png](evidencias/P07.png)) |
| P08 | «…sin tildes. No se ...»  | Mensaje completo  ([P08.png](evidencias/P08.png)) |
| P19 | «No se encontró palabras.txt en ...»  | «No se encontró palabras.txt en la carpeta «…».»  ([P19.png](evidencias/P19.png)) |

La matriz completa se volvió a ejecutar después del cambio y los 29 casos pasan, incluidos los que agregan mensajes debajo del tablero (P12, P24) y el panel de historial (P14). Registro: [registro-pruebas.txt](evidencias/registro-pruebas.txt).

Además de la matriz, el modelo tiene 15 pruebas JUnit, que pasan con `mvn test`:
- [HangmanGameTest](../src/test/java/model/HangmanGameTest.java): 7 pruebas. Revelar letras repetidas, intentos, datos inválidos, victoria, derrota y partida congelada al terminar.
- [FilesTest](../src/test/java/model/FilesTest.java): 8 pruebas. `palabras.txt` ausente o vacío, historial que no existe, conservar las líneas anteriores, línea final sin salto y validación del nombre.
