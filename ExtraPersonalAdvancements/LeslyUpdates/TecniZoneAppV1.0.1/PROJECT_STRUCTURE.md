# TecniZoneApp – estructura de paquetes

El código está organizado en **4 paquetes** dentro de `ec.edu.espe.tecnizoneapp`:

| Paquete | Contenido |
|---|---|
| `model` | Clases de datos: `Client`, `Equipment`, `Invoice`, `Part`, `RepairOrder`, `SystemUser`, `Supplier`, `Technician`, `ServiceCatalog`, `StockAlert`, `PurchaseOrder`, `AuditLog` y las auxiliares que antes estaban en `domain` (`DirectSale`, `IntakeChecklist`, `InvoiceLine`, `InvoicePrintData`, `MonthlyReport`, `OrderPartDetail`, `StatusLog`, `WarrantyChecklist`). |
| `view` | Todo lo que sale en pantalla: frames, paneles, diálogos y componentes visuales (`SidebarMenu`, `DatePickerField`, `PageSwitcher`). |
| `controller` | Lógica de negocio: `TecniZoneApp` (arranque), `TecniZoneController`, `ServiceOrderController`, `InventoryController`, `BillingController`, `AnalyticsController`, `MenuHandler` y `CostCalculator` (cálculo de costos). |
| `utils` | CRUD de MongoDB (`MongoDBConnection`, `MongoController`, `CrudController`, `DataPersistController`, `AuditLogController`, `MongoMigrationController` y los `Mongo*Controller` de usuarios, inventario, facturas, órdenes, costos, reportes y garantías), generación de documentos (`InvoicePdfExporter`, `UniversalReportExporter`, `CsvManager`, `JsonManager`) y utilidades (`AppConstants`, `PasswordCipher`, `RecoveryKey`, `BrandLogo`, `UiTask`, `MongoDBTest`). |

## Menú lateral

`SidebarMenu` usa un `JScrollPane` con barra vertical que solo aparece cuando las opciones no caben en la ventana. Los botones fijos del pie (cerrar sesión, salir) quedan siempre visibles.

## Nota

Los tests (`src/test`) siguen en el paquete raíz `ec.edu.espe.tecnizoneapp`, con los imports actualizados.
