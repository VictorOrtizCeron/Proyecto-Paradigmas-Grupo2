# Sistema de Control de Entregas

Aplicación de escritorio en Java (Swing) para registrar, priorizar, asignar y dar seguimiento a las entregas de una pequeña empresa de reparto.

**Universidad Fidélitas** · Curso: Paradigmas de Programación · Tercer cuatrimestre de 2026
**Profesor:** Bernardo Alonso Kinderson Rojas

## Integrantes (Grupo 2)

- José Daniel Ramírez Aguilar
- Ezequiel Barboza Corrales
- Víctor Andrés Ortiz Cerón
- Sebastián Castillo Murillo
- Esteban Abel Valverde Fallas

## Funcionalidades

- **Registrar entregas** con cliente, dirección, descripción, fecha (dd/mm/aaaa) y prioridad (ALTA, MEDIA, BAJA).
- **Ver detalle** de una entrega, incluido si está atrasada.
- **Asignar responsable** automáticamente: se elige al colaborador con menor carga en la fecha de la entrega, respetando su capacidad diaria.
- **Cambiar estado** según las transiciones permitidas:
  - PENDIENTE → EN_RUTA o CANCELADA
  - EN_RUTA → ENTREGADA, PENDIENTE o CANCELADA
  - ENTREGADA y CANCELADA son estados finales
  - Una entrega no puede pasar a EN_RUTA sin responsable.
- **Cambiar prioridad** y **reprogramar** entregas abiertas.
- **Ordenar por prioridad** con un puntaje = peso de la prioridad (3/2/1) + urgencia (hoy o atrasada: 3, mañana: 2, después: 1). En caso de empate se ordena por la fecha más próxima.
- **Filtrar por estado** las entregas de la tabla.
- **Resumen del día**: totales por estado, porcentaje de avance, carga por responsable y lista de entregas atrasadas.
- **Validaciones** con mensajes claros mediante `ValidacionException`.

## Estructura del proyecto

```
src/
├── Main.java                 Punto de entrada; carga los datos de prueba y abre la ventana
├── VentanaPrincipal.java     Interfaz gráfica (JFrame) que delega las acciones al gestor
├── GestorEntregas.java       Lógica principal: registro, asignación, estados y consultas
├── Entrega.java              Entidad entrega y cálculo de puntaje
├── Colaborador.java          Colaborador con capacidad diaria
├── EstadoEntrega.java        Enum de estados y transiciones permitidas
├── Prioridad.java            Enum de prioridades con su peso
├── ComparadorPrioridad.java  Comparator usado para ordenar por prioridad
├── ResumenDiario.java        Cálculo del resumen de un día
├── Formato.java              Lectura y formato de fechas dd/mm/aaaa
├── ValidacionException.java  Excepción para errores de validación
└── Pruebas.java              Casos de prueba P1–P11 por consola
```

## Requisitos

- Java 17 o superior (JDK).

## Cómo ejecutar

Desde la raíz del proyecto:

```bash
javac -d out src/*.java
java -cp out Main
```

Para ejecutar los casos de prueba por consola:

```bash
java -cp out Pruebas
```

> **Nota:** la fecha del sistema está fijada en el 16/11/2026 (`Main.HOY`) para que coincida con los datos de prueba del documento del proyecto.

## Datos de prueba

Al iniciar, el sistema carga 3 colaboradores (Ana Mora, Luis Vargas y Sofía Jiménez) y 10 entregas de ejemplo en distintos estados y prioridades.

## Casos de prueba

| Caso | Descripción | Resultado esperado |
|------|-------------|--------------------|
| P1 | Registrar una entrega válida | Se crea E11 en estado PENDIENTE y sin responsable |
| P2 | Listar ordenadas por prioridad | E01 encabeza la lista con puntaje 6 |
| P3 | Asignar responsable a E01 | Se asigna a C03 (Sofía Jiménez), la de menor carga |
| P4 | Pasar E02 a EN_RUTA | Cambio aceptado |
| P5 | Resumen del 16/11/2026 | 5 entregas, 20 % de avance, E04 atrasada |
| P6 | Registrar sin cliente | "Cliente y dirección son obligatorios" |
| P7 | Registrar con fecha pasada | "La fecha debe ser hoy o posterior" |
| P8 | Fecha inexistente (31/02/2026) | "Fecha inválida: use el formato dd/mm/aaaa" |
| P9 | Asignar cuando todos están llenos | "No hay colaboradores disponibles" |
| P10 | Reabrir una entrega ENTREGADA | "Cambio de estado no permitido" |
| P11 | Despachar sin responsable | "Asigne un responsable antes de despachar" |

### Pruebas en la interfaz gráfica

Además de los casos por consola, se verificó el funcionamiento en la ventana principal (ver capturas más abajo).

| Prueba | Acción | Resultado obtenido |
|--------|--------|--------------------|
| Carga inicial | Abrir el programa | La tabla muestra las 10 entregas de prueba |
| Ordenar por prioridad | Botón "Ordenar por prioridad" | Se ocultan las entregas cerradas y E01 queda primero |
| Asignar responsable | Seleccionar E10 y "Asignar responsable" | Se asigna a C03 - Sofía Jiménez, la de menor carga |
| Resumen del día | "Resumen del día" con 16/11/2026 | 5 entregas, 20 % de avance, E04 atrasada |
| Filtro PENDIENTE | Elegir PENDIENTE en el filtro | Se muestran E01, E02, E03, E04, E05, E07 y E10 |
| Filtro EN_RUTA | Elegir EN_RUTA en el filtro | Se muestra solo E06 |
| Filtro ENTREGADA | Elegir ENTREGADA en el filtro | Se muestra solo E08 |
| Filtro CANCELADA | Elegir CANCELADA en el filtro | Se muestra solo E09 |
| Acción sin selección | Pulsar un botón sin seleccionar una entrega | "Seleccione una entrega de la tabla" |

## Capturas de pruebas

### Casos de prueba por consola (P1–P11)

Salida de `java -cp out Pruebas`: los once casos producen el resultado esperado.

![Pruebas por consola](capturas/pruebas-consola.png)

### Ventana principal

Al iniciar, la tabla muestra las 10 entregas de los datos de prueba.

![Ventana principal](capturas/ventana-principal.png)

### Ordenar por prioridad (P2)

Solo se muestran las entregas abiertas, ordenadas por puntaje y, en empate, por fecha. E01 queda primero.

![Ordenar por prioridad](capturas/ordenar-prioridad.png)

### Asignar responsable (P3)

La entrega se asigna automáticamente al colaborador con menor carga del día: C03 - Sofía Jiménez.

![Asignar responsable](capturas/asignar-responsable.png)

### Resumen del día (P5)

Resumen del 16/11/2026 con totales por estado, avance, carga por responsable y entregas atrasadas. Se tomó después de la asignación anterior, por eso Sofía Jiménez ya aparece con una entrega.

![Resumen del día](capturas/resumen-dia.png)

### Filtrar por estado

El filtro de la parte superior muestra solo las entregas en el estado elegido.

| PENDIENTE | EN_RUTA |
|---|---|
| ![Filtro PENDIENTE](capturas/filtro-pendiente.png) | ![Filtro EN_RUTA](capturas/filtro-en-ruta.png) |

| ENTREGADA | CANCELADA |
|---|---|
| ![Filtro ENTREGADA](capturas/filtro-entregada.png) | ![Filtro CANCELADA](capturas/filtro-cancelada.png) |

### Validación en la interfaz

Si se intenta una acción sin seleccionar una entrega, el sistema muestra un mensaje de error en lugar de fallar.

![Error de validación](capturas/error-validacion.png)

## Pendiente por implementar

El sistema cumple con los casos de prueba planteados, pero todavía tiene estas limitaciones:

- **Persistencia de datos:** no hay base de datos ni archivos. Todo se guarda en memoria (listas dentro de `GestorEntregas`), así que al cerrar el programa se pierden los cambios y al abrirlo se vuelven a cargar los mismos datos de prueba.
- **Asignación manual de responsable:** el botón "Asignar responsable" siempre elige automáticamente al colaborador con menor carga. No existe una forma de escoger a un colaborador específico para una entrega.
- **Gestión de colaboradores:** los tres colaboradores están definidos en el código. El método `agregarColaborador()` existe, pero la interfaz no permite agregar, editar ni eliminar colaboradores.
- **Fecha del sistema fija:** la fecha de referencia es el 16/11/2026 (`Main.HOY`) para coincidir con los datos de prueba. Para un uso real debería tomarse la fecha actual con `LocalDate.now()`.
