# TecniZoneApp – organización y verificación

## Cambios aplicados

- Se conserva el proyecto Maven y el punto de entrada `ec.edu.espe.tecnizoneapp.TecniZoneApp`.
- `view` contiene únicamente pantallas Swing; la clase de arranque se ubicó en el paquete raíz. Los componentes reutilizables (`DatePickerField`, `PageSwitcher`, `SidebarMenu`) se trasladaron a `components`.
- El paquete `model` quedó con 12 entidades principales, alineadas con las 12 colecciones ya definidas en `AppConstants`:
  `Client`, `Equipment`, `Invoice`, `Part`, `RepairOrder`, `SystemUser`, `Supplier`, `Technician`, `ServiceCatalog`, `StockAlert`, `PurchaseOrder` y `AuditLog`.
- Las estructuras auxiliares/embebidas y de presentación se trasladaron a `domain` sin eliminar su lógica: `DirectSale`, `IntakeChecklist`, `InvoiceLine`, `InvoicePrintData`, `MonthlyReport`, `OrderPartDetail`, `StatusLog` y `WarrantyChecklist`.
- `PurchaseOrder` y `AuditLog` representan las estructuras que ya se guardaban en `purchaseOrders` y `auditLogs`. Sus conversiones a BSON conservan los nombres y valores de los campos existentes.
- Se incorporó `CrudController` como fachada del CRUD existente. Delega en `DataPersistController`; no duplica las operaciones ni reemplaza su lógica de persistencia.
- Se incorporó `MongoController` como punto de acceso central a la base y colecciones. La conexión original continúa en `MongoDBConnection`.
- El menú lateral quedó organizado en 9 opciones principales y 19 entradas en total (incluye las opciones desplegables). Las dos entradas de acceso rápido de reparaciones reutilizan pantallas ya existentes.
- `MongoDBTest`, que era una utilidad de prueba de conexión y no una pantalla, se trasladó a `utils`.

## Clases conservadas fuera de `model`

No se borró ninguna clase. Las ocho clases auxiliares listadas arriba se conservaron y se reubicaron para que `model` represente las entidades persistentes principales, sin perder los tipos que usan las órdenes, facturas, garantías, reportes y registros de estado.

## Colecciones MongoDB

Se conservó el conjunto de 12 nombres ya definido por el proyecto. No se agregó ni eliminó ninguna colección. Las clases `PurchaseOrder` y `AuditLog` se conectaron a las estructuras BSON que ya escribían `AnalyticsController` y `AuditLogController`.

## Requerimientos funcionales del backlog

El refactor no elimina ni sustituye los flujos existentes asociados al registro de equipos, estados de órdenes, fecha estimada, listas de verificación, consulta de órdenes, inventario y alertas, costos, portal del cliente y reportes. Los cambios de estructura son de organización y delegación, no una reimplementación de esas funciones.

## Verificación

- Archivos Java en `src/main/java`: 71.
- Archivos Java directamente en `model`: 12.
- Archivos Java directamente en `view`: 15 (pantallas Swing; el mínimo solicitado era 13).
- Menú lateral: 9 opciones principales y 19 entradas contando subopciones.
- `MongoDBConnection.java` y `mongodb.uri` deben permanecer idénticos a la versión original.

La ejecución de `mvn test` no pudo realizarse en el entorno de preparación porque Maven no está instalado. El proyecto debe abrirse en NetBeans con JDK 21 y ejecutar Clean and Build / Test para completar la validación en el equipo de desarrollo.
