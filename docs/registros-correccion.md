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
