# Restaurant Order Management System

Sistema de gestión de pedidos, menú, mesas y cuentas para restaurantes, desarrollado en Java 25 LTS bajo los principios de Programación Orientada a Objetos (POO) y una arquitectura en capas (`domain`, `ui`, `data`, `util`).

---

## Integrantes

- **Integrante 1:** `Alejandro Aguirre Torres` — **Código:** `74455` — **GitHub:** `@AERYTHIXU`

**Repositorio GitHub:** `POO_FinalProject_AguirreTorres`

---

## Descripción General del Sistema

La aplicación está pensada como una herramienta de uso interno para el personal del restaurante (meseros, cajeros, administradores o cocina). Permite:

- Administrar los productos del menú distinguiendo entre platos preparados (`FoodItem`) y bebidas (`BeverageItem`), con control de precios, descripción, disponibilidad (`Disponible` / `Agotado`), volumen en mililitros y presencia de alcohol.
- Gestionar mesas permanentes (`PermanentTable`) y mesas temporales (`TemporaryTable`) con capacidad, estado (`AVAILABLE` / `OCCUPIED`) y notas opcionales.
- Abrir cuentas (`Bill`) asociadas a mesas disponibles, agregar ítems (`BillItem`) guardando el precio unitario al momento del pedido, modificar cantidades, quitar productos, consultar cuentas abiertas y cerrar cuentas calculando el total.
- Realizar búsquedas y reportes por mesa, estado (`OPEN` / `CLOSED`), fecha (`AAAA-MM-DD`), rango de fechas de ventas e historial de cuentas cerradas.
- Apoyar la toma de decisiones mediante la priorización de pedidos abiertos según el tiempo transcurrido (`getElapsedMinutes()`), clasificando alertas en `[NORMAL]`, `[ATENCION]` (15+ min) y `[URGENTE]` (30+ min).
- Persistir el estado completo mediante serialización Java (`ObjectOutputStream` / `ObjectInputStream` en `data/restaurant_data.ser`) e importar/exportar información en formato CSV (`data/menu_items.csv`, `data/tables.csv` y `data/sales_report.csv`).

---

## CRUD, Reglas del Negocio y Restricciones

### 1. Menú y Productos (`Menu`, `MenuItem`, `FoodItem`, `BeverageItem`, `Restaurant`)
- **Crear:** Se agregan platos (`FI001`, `FI002`...) y bebidas (`BI001`, `BI002`...) asignando automáticamente el menor número consecutivo disponible según su `PREFIX`. Nombre y descripción no pueden estar vacíos; el precio y el volumen en ml (`BeverageItem`) deben ser mayores que `0`.
- **Consultar y Listar:** Permite listar todos los productos, filtrar solo los disponibles y buscar por coincidencia parcial de nombre (insensible a mayúsculas/minúsculas).
- **Actualizar y Cambiar Estado:** Permite modificar nombre, descripción, precio, disponibilidad y, en bebidas, estado alcohólico y volumen.
- **Eliminar / Desactivar:** Si un producto ya aparece en al menos una cuenta (`isMenuItemInAnyBill`), **no se elimina** para preservar la trazabilidad de pedidos y cuentas; en su lugar se marca como **agotado** (`available = false`) y `removeMenuItemById` retorna `false`. Si no está referenciado en ninguna cuenta, se elimina y se libera su ID del registro en memoria.

### 2. Mesas (`Table`, `PermanentTable`, `TemporaryTable`, `Restaurant`)
- **Crear:** Se crean mesas permanentes (`P_TAB001`...) y temporales (`T_TAB001`...) con capacidad positiva (`> 0`) e iniciando en estado `AVAILABLE`.
- **Consultar y Listar:** Permite listar todas las mesas, las disponibles y las ocupadas.
- **Eliminar:** Se prohíbe eliminar una mesa si su estado es `OCCUPIED` (lanza `IllegalStateException`). Además, al cerrar la cuenta de una mesa temporal (`TemporaryTable`), esta se elimina automáticamente de la lista de mesas del restaurante.

### 3. Pedidos y Cuentas (`Bill`, `BillItem`, `Restaurant`)
- **Abrir Cuenta:** Solo puede abrirse sobre una mesa existente y disponible (`isAvailable() == true`); la mesa pasa automáticamente a `OCCUPIED` y la cuenta inicia en estado `OPEN`.
- **Agregar / Modificar / Quitar Ítems:** Solo se permiten mientras la cuenta esté `OPEN` (si está `CLOSED`, lanza `IllegalStateException`). Al agregar un producto ya presente en la cuenta, se acumula su cantidad. Si se actualiza la cantidad a `0`, el ítem se retira de la cuenta. Cada `BillItem` conserva el `unitPrice` al momento de crearse.
- **Cerrar Cuenta:** Cambia el estado a `CLOSED`, registra `closedAt`, calcula el total y libera la mesa (`AVAILABLE`) o elimina la mesa si es temporal. Las cuentas cerradas permanecen en el historial sin permitirse modificaciones posteriores sobre ellas.

### 4. Persistencia e Intercambio de Datos (`DataPersistence`, `CsvExporter`, `CsvImporter`)
- **Serialización principal:** Guarda y carga `Restaurant` en `data/restaurant_data.ser` y re-registra los IDs cargados (`registerLoadedId`) para evitar colisiones de identificadores tras deserializar.
- **CSV:** Exporta `menu_items.csv`, `tables.csv` y `sales_report.csv` (con encabezados y fila `TOTAL`), e importa `menu_items.csv` y `tables.csv` al iniciar si los archivos existen, evitando duplicados por ID.

---

## Diagrama de Clases

```mermaid
classDiagram
    direction TB

    class OrderStatus {
        <<enumeration>>
        OPEN
        CLOSED
    }

    class TableStatus {
        <<enumeration>>
        AVAILABLE
        OCCUPIED
    }

    class MenuItem {
        <<abstract>>
        -long serialVersionUID$ = 1L
        -List~String~ REGISTERED_IDENTIFIERS$
        #String id
        -String name
        -String description
        -double price
        -boolean available
        +MenuItem(int numericId, String name, String description, double price)
        +getId() String
        +setId(int numericId) void
        +getName() String
        +setName(String name) void
        +getDescription() String
        +setDescription(String description) void
        +getPrice() double
        +setPrice(double price) void
        +isAvailable() boolean
        +setAvailable(boolean available) void
        +updateDetails(String name, String description, double price, boolean available) void
        +unregisterId(String id)$ void
        +registerLoadedId(String id)$ void
        #getPrefix()* String
        +getItemDetails()* String
    }

    class FoodItem {
        -long serialVersionUID$ = 1L
        +String PREFIX$ = "FI"
        +FoodItem(int numericIdentifier, String itemName, String itemDescription, double itemPrice)
        +getPrefix() String
        +getItemDetails() String
    }

    class BeverageItem {
        -long serialVersionUID$ = 1L
        +String PREFIX$ = "BI"
        -boolean alcoholic
        -double volumeMl
        +BeverageItem(int numericId, String name, String description, double price, boolean alcoholic, double volumeMl)
        +isAlcoholic() boolean
        +setAlcoholic(boolean alcoholic) void
        +getVolumeMl() double
        +setVolumeMl(double volumeMl) void
        +updateBeverageDetails(String name, String description, double price, boolean available, boolean alcoholic, double volumeMl) void
        #getPrefix() String
        +getItemDetails() String
    }

    class Menu {
        -long serialVersionUID$ = 1L
        -List~MenuItem~ menuItems
        +Menu()
        +addItem(MenuItem item) void
        +searchItemById(String id) MenuItem
        +searchItemsByName(String query) List~MenuItem~
        +getAvailableItems() List~MenuItem~
        +getAllItems() List~MenuItem~
        +deactivateItem(String id) void
        +removeItem(String id) void
    }

    class Table {
        <<abstract>>
        -long serialVersionUID$ = 1L
        -List~String~ REGISTERED_IDENTIFIERS$
        -String id
        -int capacity
        -TableStatus currentStatus
        +Table(int numericId, int capacity)
        +getId() String
        +setId(int numericId) void
        +getCapacity() int
        +setCapacity(int capacity) void
        +getStatus() TableStatus
        +setStatus(TableStatus tableStatus) void
        +isAvailable() boolean
        +unregisterId(String id)$ void
        +registerLoadedId(String id)$ void
        +getPrefix()* String
        +getTableType()* String
        +getTableDetails()* String
    }

    class PermanentTable {
        -long serialVersionUID$ = 1L
        +String PREFIX$ = "P_TAB"
        +PermanentTable(int numericId, int capacity)
        +getPrefix() String
        +getTableType() String
        +getTableDetails() String
    }

    class TemporaryTable {
        -long serialVersionUID$ = 1L
        +String PREFIX$ = "T_TAB"
        -String note
        +TemporaryTable(int numericId, int capacity, String note)
        +getNote() String
        +setNote(String note) void
        +getPrefix() String
        +getTableType() String
        +getTableDetails() String
    }

    class BillItem {
        -long serialVersionUID$ = 1L
        -MenuItem menuItem
        -int quantity
        -double unitPrice
        +BillItem(MenuItem menuItem, int quantity)
        +getMenuItem() MenuItem
        +setMenuItem(MenuItem menuItem) void
        +getQuantity() int
        +setQuantity(int quantity) void
        +getUnitPrice() double
        +setUnitPrice(double unitPrice) void
        +getSubtotal() double
        +calculateSubtotal() double
        +getLineSummary() String
    }

    class Bill {
        -long serialVersionUID$ = 1L
        -String PREFIX$ = "BLL"
        -List~String~ REGISTERED_IDENTIFIERS$
        -String id
        -Table table
        -List~BillItem~ items
        -LocalDateTime createdAt
        -LocalDateTime closedAt
        -OrderStatus status
        +Bill(int numericId, Table table)
        +getId() String
        +setId(int numericId) void
        +unregisterId(String id)$ void
        +registerLoadedId(String id)$ void
        +getTable() Table
        +setTable(Table table) void
        +getItems() List~BillItem~
        +getCreatedAt() LocalDateTime
        +setCreatedAt(LocalDateTime createdAt) void
        +getClosedAt() LocalDateTime
        +setClosedAt(LocalDateTime closedAt) void
        +getStatus() OrderStatus
        +setStatus(OrderStatus status) void
        +addItem(MenuItem item, int quantity) void
        +updateItemQuantity(String itemId, int quantity) void
        +removeItem(String itemId) void
        +calculateTotal() double
        +getElapsedMinutes() long
        +closeBill() double
    }

    class Restaurant {
        -long serialVersionUID$ = 1L
        -String name
        -Menu menu
        -List~MenuItem~ menuItems
        -List~Table~ tables
        -List~Bill~ bills
        +Restaurant(String name)
        +getName() String
        +setName(String name) void
        +getMenu() Menu
        +getMenuItems() List~MenuItem~
        +getAvailableMenuItems() List~MenuItem~
        +getTables() List~Table~
        +getAvailableTables() List~Table~
        +getOccupiedTables() List~Table~
        +getBills() List~Bill~
        +getOpenBills() List~Bill~
        +getClosedBills() List~Bill~
        +getNextAvailableMenuItemNumber(String prefix) int
        +getNextAvailableMenuItemNumber() int
        -isMenuItemNumberUsed(int targetNumber, String prefix) boolean
        +getNextAvailableTableNumber(String prefix) int
        +getNextAvailableTableNumber() int
        -isTableNumberUsed(int targetNumber, String prefix) boolean
        +getNextAvailableBillNumber() int
        -isBillNumberUsed(int targetNumber) boolean
        -extractTrailingNumber(String formattedId) int
        +addFoodItem(int numericId, String name, String description, double price) FoodItem
        +addBeverageItem(int numericId, String name, String description, double price, boolean alcoholic, double volumeMl) BeverageItem
        +searchMenuItemById(String id) MenuItem
        +searchMenuItemsByName(String query) List~MenuItem~
        +setMenuItemAvailability(String id, boolean available) void
        +removeMenuItemById(String id) boolean
        -isMenuItemInAnyBill(String itemId) boolean
        +createPermanentTable(int numericId, int capacity) Table
        +createTemporaryTable(int numericId, int capacity, String note) Table
        +searchTableById(String id) Table
        +removeTableById(String id) void
        +createBillForTable(int numericId, String tableId) Bill
        +searchBillById(String id) Bill
        +addItemToBill(String billId, String itemId, int quantity) void
        +updateBillItemQuantity(String billId, String itemId, int quantity) void
        +removeItemFromBill(String billId, String itemId) void
        +closeBill(String billId) double
        -requireOpenBill(String billId) Bill
        +getBillsByTable(String tableId) List~Bill~
        +getBillsByStatus(OrderStatus status) List~Bill~
        +getBillsByDate(LocalDate date) List~Bill~
        +getClosedBillsInPeriod(LocalDate startDate, LocalDate endDate) List~Bill~
        +calculateSalesInPeriod(LocalDate startDate, LocalDate endDate) double
        +calculateTotalSales() double
        +getPrioritizedDelayedOpenBills() List~Bill~
    }

    class IdManager {
        +generateAndRegisterId(int numericId, String prefix, String currentId, List~String~ classExistingIds)$ String
    }

    class InputReader {
        +readString(String prompt) String
        +readInt(String prompt) int
        +readDouble(String prompt) double
        +readYesNo(String prompt) boolean
    }

    class DataPersistence {
        +String DEFAULT_DATA_PATH$ = "data/restaurant_data.ser"
        -DataPersistence()
        +saveRestaurant(Restaurant restaurant, String filePath)$ void
        +loadRestaurant(String filePath)$ Restaurant
        -syncRegisteredIds(Restaurant restaurant)$ void
    }

    class CsvExporter {
        -CsvExporter()
        +exportMenuCsv(Restaurant restaurant, String filePath)$ void
        +exportTablesCsv(Restaurant restaurant, String filePath)$ void
        +exportSalesReportCsv(Restaurant restaurant, LocalDate startDate, LocalDate endDate, String filePath)$ void
        -prepareFile(String filePath, String fallbackPath)$ File
        -escapeCsv(String value)$ String
    }

    class CsvImporter {
        +String DEFAULT_MENU_CSV$ = "data/menu_items.csv"
        +String DEFAULT_TABLES_CSV$ = "data/tables.csv"
        -CsvImporter()
        +importMenuCsv(Restaurant restaurant, String filePath)$ void
        +importTablesCsv(Restaurant restaurant, String filePath)$ void
        -extractNumericId(String id, int fallback)$ int
        -parseCsvLine(String line)$ List~String~
    }

    class ConsoleUI {
        -Restaurant restaurant
        -InputReader reader
        +ConsoleUI(Restaurant restaurant)
        +start() void
        -showMainMenu() void
        -menuSection() void
        -tableSection() void
        -orderSection() void
        -searchAndReportSection() void
        -decisionSupportSection() void
        -selectMenuItem(List~MenuItem~ items, String title) MenuItem
        -selectTable(List~Table~ tables, String title) Table
        -selectBill(List~Bill~ bills, String title) Bill
        -selectBillItem(List~BillItem~ lines, String title) BillItem
        -selectOrderStatus() OrderStatus
        +autoSaveAndExport() void
        -printMenuItems(List~MenuItem~ items) void
        -printTables(List~Table~ tables) void
        -printBills(List~Bill~ bills) void
    }

    class Main {
        +main(String[] args)$ void
    }

    MenuItem <|-- FoodItem
    MenuItem <|-- BeverageItem
    Table <|-- PermanentTable
    Table <|-- TemporaryTable
    Table --> TableStatus
    Bill --> OrderStatus
    Restaurant *-- "1" Menu
    Restaurant *-- "0..*" MenuItem
    Restaurant *-- "0..*" Table
    Restaurant *-- "0..*" Bill
    Menu o-- "0..*" MenuItem
    Bill "0..*" --> "1" Table
    Bill *-- "0..*" BillItem
    BillItem "0..*" --> "1" MenuItem
    MenuItem ..> IdManager
    Table ..> IdManager
    Bill ..> IdManager
    ConsoleUI --> "1" Restaurant
    ConsoleUI *-- "1" InputReader
    ConsoleUI ..> DataPersistence
    ConsoleUI ..> CsvExporter
    ConsoleUI ..> CsvImporter
    Main ..> Restaurant
    Main ..> DataPersistence
    Main ..> CsvImporter
    Main ..> ConsoleUI
    DataPersistence ..> Restaurant
    CsvExporter ..> Restaurant
    CsvImporter ..> Restaurant
```

---

## Instrucciones para Compilar y Ejecutar

### Requisitos previos
- **Java 25 LTS (OpenJDK 25)** instalado y configurado en el `PATH`.
- Visual Studio Code o terminal de consola. Sin librerías externas ni bases de datos.

### Compilación y ejecución desde consola (asumiendo código fuente en `src/` y salida en `out/`)

```bash
# 1. Compilar todos los archivos .java
javac -d out $(find src -name "*.java")

# 2. Ejecutar la aplicación
java -cp out ui.Main
```

*(En Windows PowerShell, puedes usar:)*
```powershell
Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName } | Out-File sources.txt -Encoding utf8
javac -d out @sources.txt
java -cp out ui.Main
```

---

## Ejemplo de Entrada / Salida

```text
=== RESTAURANT ORDER MANAGEMENT ===
1. Gestion de Menu
2. Gestion de Mesas
3. Gestion de Pedidos y Cuentas
4. Busquedas y Reportes
5. Apoyo a Decisiones (Pedidos Demorados)
0. Guardar y salir
Seleccione una opcion: 1

--- MENU ---
1. Agregar plato
...
0. Volver
Opcion: 1
Nombre (0 para cancelar): Bandeja Paisa
Descripcion: Plato tradicional con frijol, arroz, carne molida, chicharron, huevo y aguacate
Precio: 28000
Agregado: [FI001] Plato - Bandeja Paisa | $28000.00 | Disponible | Plato tradicional con frijol, arroz, carne molida, chicharron, huevo y aguacate

Opcion: 0
Seleccione una opcion: 2

--- MESAS ---
1. Crear mesa permanente
...
0. Volver
Opcion: 1
Capacidad (0 para cancelar): 4
Creada: P_TAB001 [Permanente] | Capacidad: 4 | Estado: AVAILABLE

Opcion: 0
Seleccione una opcion: 3

--- PEDIDOS Y CUENTAS ---
1. Abrir cuenta para una mesa
2. Agregar producto a cuenta abierta
3. Cambiar cantidad de un producto
4. Quitar producto de cuenta abierta
5. Listar cuentas abiertas
6. Cerrar cuenta
0. Volver
Opcion: 1
Seleccione una mesa disponible:
1. P_TAB001 [Permanente] | Capacidad: 4 | Estado: AVAILABLE
0. Volver
Seleccione un numero: 1
Cuenta abierta: BLL001 en mesa P_TAB001

Opcion: 2
Seleccione una cuenta abierta:
1. BLL001 | Mesa: P_TAB001 | Estado: OPEN | Total: $0.00
0. Volver
Seleccione un numero: 1
Seleccione un producto disponible:
1. [DISPONIBLE] [FI001] Plato - Bandeja Paisa | $28000.00 | Disponible | Plato tradicional con frijol, arroz, carne molida, chicharron, huevo y aguacate
0. Volver
Seleccione un numero: 1
Cantidad (0 para cancelar): 2
Producto agregado.

Opcion: 3
Seleccione una cuenta abierta:
1. BLL001 | Mesa: P_TAB001 | Estado: OPEN | Total: $56000.00
0. Volver
Seleccione un numero: 1
Seleccione el producto de la cuenta:
1. Bandeja Paisa x2 ($28000.00 c/u) -> Subtotal: $56000.00
0. Volver
Seleccione un numero: 1
Nueva cantidad (0 para quitar): 1
Cantidad actualizada.

Opcion: 6
Seleccione la cuenta a cerrar:
1. BLL001 | Mesa: P_TAB001 | Estado: OPEN | Total: $28000.00
0. Volver
Seleccione un numero: 1
Cuenta cerrada y mesa liberada. Total: $28000.00
```