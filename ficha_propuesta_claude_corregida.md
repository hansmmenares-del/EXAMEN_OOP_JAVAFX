# Ficha de propuesta:

## Integrantes

- Integrantes: Hans Alejandro Menares Matamala

## Nombre del negocio y descripción en tres a cinco líneas

Laboratorio dental dedicado a la recepción, elaboración y distribución de trabajos solicitados por distintas clínicas dentales. Su funcionamiento contempla el retiro de trabajos desde las clínicas, su registro administrativo, la asignación a técnicos especializados, el seguimiento de los procesos de fabricación y la posterior entrega a la clínica correspondiente. Se requiere una aplicación de escritorio con una base de datos local (MySQL u Oracle) que permita administrar los trabajos, registrar sus estados, identificar a los trabajadores involucrados y calcular automáticamente los valores de los servicios realizados.

## Elemento principal, sus datos comunes y sus tipos, con los datos propios de cada tipo y su rango o lista de opciones (C1)

**Elemento principal:**

Trabajo dental, representado por la clase abstracta `TrabajoDental`.

Cada trabajo dental corresponde a un encargo solicitado por una clínica dental para un paciente determinado.

**Datos comunes:**

- Identificador del trabajo.
- Código del trabajo.
- Paciente.
- Clínica dental solicitante.
- Dentista asociado.
- Descripción del trabajo.
- Descripción de problemas o indicaciones especiales.
- Fecha y hora de retiro desde la clínica.
- Fecha y hora de recepción en el laboratorio.
- Fecha de término del trabajo.
- Fecha de despacho a la clínica.
- Estado.

**Tipos de trabajo:**

Los trabajos se clasifican en dos tipos concretos, que heredan los datos comunes de `TrabajoDental` y tienen datos propios:

**Prótesis fija (`ProtesisFija`):**

- Material de fabricación: zirconia, disilicato de litio o metal-porcelana.
- Cantidad de unidades: entre 1 y 14.

**Prótesis removible (`ProtesisRemovible`):**

- Tipo de estructura: acrílica o metálica.
- Cantidad de piezas dentales: entre 1 y 14.

## Valor calculado y regla de cálculo de cada tipo (C2)

**Valor calculado:**

Precio total del trabajo dental.

El precio se determina automáticamente mediante el método `calcularPrecio()`, que cada tipo de trabajo implementa con su propia regla de cálculo.

**Regla de cálculo de cada tipo:**

- Prótesis fija: **Precio = $30.000 + (cantidad de unidades × valor según material).**
- Prótesis removible: **Precio = $35.000 + (cantidad de piezas × valor según estructura).**

Los valores son ejemplos ficticios para el ejercicio académico, no tarifas reales de mercado. Los valores unitarios de cada material y estructura deberán definirse posteriormente.

## Comportamiento común y tipos que lo comparten (C3)

Los dos tipos de trabajo (`ProtesisFija` y `ProtesisRemovible`) implementan una interfaz común, `Trazable`, que establece un contrato para registrar eventos del trabajo mediante el método `registrarEvento(String descripcion, LocalDateTime fecha)`.

Todos los trabajos dentales comparten un ciclo operativo común, independientemente de su clasificación:

1. Retiro del trabajo desde la clínica dental.
   - Registrando la fecha.
   - Hora.
   - Trabajador responsable.
2. Recepción del trabajo en el laboratorio dental, registrando su fecha y hora de llegada.
3. Registro administrativo en secretaría, incorporando los datos del paciente, descripción, tipo de trabajo, cantidades y valor calculado.
4. Asignación y ejecución del trabajo por parte de los técnicos del laboratorio.
5. Registro de los técnicos involucrados, permitiendo un máximo de tres personas por trabajo.
6. Finalización del trabajo y devolución a secretaría.
7. Preparación y despacho del trabajo hacia la clínica dental correspondiente.
8. Registro de la entrega del trabajo en la clínica.

Los trabajos pueden requerir diferentes procesos de fabricación, entre ellos:

- Vaciado.
- Utilización de horno.
- Impresión 3D y terminación

La selección de estos procesos dependerá de las características de cada trabajo. Los procesos de fabricación se modelan como actividades asociadas a los trabajos, no como tipos de trabajo.

## Entidad relacionada y sus datos (C4)

**Entidad principal relacionada:**

Clínica dental.

**Datos:**

- Identificador único de la clínica.
- Nombre o razón social.
- Dirección.
- Comuna.
- Teléfono de contacto.
- Dentistas asociados.

Relación 1:N: una clínica dental puede solicitar múltiples trabajos al laboratorio y tener asociados uno o varios dentistas. Cada trabajo está asociado a una sola clínica dental.

**Otras entidades relacionadas:**

**Paciente:**

- Identificador único del paciente en la clínica dental.
- Identificador único del paciente en el laboratorio.
- Nombre completo.

Un paciente puede tener múltiples trabajos registrados en el laboratorio. Su identificación deberá considerar la correspondencia entre el identificador externo de la clínica y el identificador interno del laboratorio.

**Trabajador:**

- Identificador único e irrepetible.
- Nombre completo.
- Función o cargo.

Los trabajadores pueden participar en el retiro, procesamiento, administración o entrega de los trabajos, según sus responsabilidades.

## Identificador único: formato y dos ejemplos válidos (C5)

**Identificador del trabajo dental:**

Se propone utilizar un código correlativo único generado por el sistema, con el siguiente formato:

LAB-000001.

Ejemplos válidos:

- LAB-000001.
- LAB-000002.

El código será irrepetible, será validado por el sistema y no podrá modificarse después del registro. Permitirá diferenciar cada trabajo registrado en la base de datos del laboratorio.

Los pacientes también tendrán identificadores propios: uno asignado por la clínica dental y otro por el laboratorio.

## Valores del estado, en orden (C6)

1. **Retirado:** el trabajo fue recogido desde la clínica dental.
2. **Recibido:** el trabajo ingresó físicamente al laboratorio.
3. **Registrado:** secretaría ingresó los antecedentes del trabajo al sistema.
4. **En proceso:** el trabajo se encuentra en elaboración por parte de los técnicos.
5. **Terminado:** los técnicos finalizaron las tareas correspondientes.
6. **En secretaría:** el trabajo fue devuelto al área administrativa para su preparación.
7. **En despacho:** el trabajo fue entregado a la persona encargada de llevarlo a la clínica.
8. **Entregado:** el trabajo llegó a la clínica dental correspondiente.

Cada trabajo inicia en el estado «Retirado» y avanza según esta secuencia ordenada hasta el estado final «Entregado».

## Para las variantes: límite de elementos por entidad relacionada (R2) y capacidad máxima de cada tipo (R3)

### R2 – Límite de elementos por entidad relacionada:

Cada clínica dental podrá mantener un máximo de 10 trabajos no entregados simultáneamente en el laboratorio. Una vez que un trabajo alcance el estado «Entregado», dejará de contabilizarse dentro de este límite, permitiendo que la clínica solicite nuevos trabajos.

Cada trabajo podrá tener asociados un máximo de 3 técnicos responsables de su elaboración.

### R3 – Capacidad máxima de cada tipo:

El laboratorio tendrá una capacidad máxima de 50 trabajos no entregados simultáneamente, distribuidos según las siguientes categorías:

- Prótesis fija: máximo 30 trabajos no entregados.
- Prótesis removible: máximo 20 trabajos no entregados.

Cuando una categoría alcance su capacidad máxima, el sistema no permitirá registrar nuevos trabajos de ese tipo hasta que alguno de los trabajos pendientes sea entregado a su respectiva clínica dental.

Los trabajos que se encuentren en cualquier estado anterior a «Entregado» se contabilizarán dentro de estos límites.

**Consideraciones sobre el transporte:**

La persona encargada de retirar o entregar un trabajo podrá ser un trabajador del laboratorio, un técnico, el secretario o una persona externa contratada para el transporte, sin integración con plataformas externas. Por lo tanto, no será obligatorio que todas las personas responsables del traslado pertenezcan a la organización.
