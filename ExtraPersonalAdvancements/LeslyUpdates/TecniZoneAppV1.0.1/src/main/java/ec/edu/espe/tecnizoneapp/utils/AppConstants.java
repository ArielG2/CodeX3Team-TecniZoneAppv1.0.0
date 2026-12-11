package ec.edu.espe.tecnizoneapp.utils;

import java.awt.Color;
import java.io.File;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Central application constants: version, owner, VAT, MongoDB collections,
 * export paths, UI palette, and bidirectional status mapping (English in DB,
 * Spanish in UI).
 *
 * @author CodeX3Team, @ESPE
 */
public final class AppConstants {

    public static final String APP_NAME = "TecniZoneApp";
    public static final String APP_VERSION = "1.0.0";
    public static final String COMPANY_NAME = "TECNIZONE EC";
    public static final String OWNER_FULL_NAME = "David Oquendo";
    public static final String OWNER_ROLE = "OWNER";

    public static final BigDecimal DEFAULT_VAT_RATE = new BigDecimal("15");

    // PB-06: a part is in low stock when it has fewer than 3 units
    public static final int LOW_STOCK_THRESHOLD = 3;

    // UI Palette
    public static final Color COLOR_PRIMARY = new Color(27, 54, 93);
    public static final Color COLOR_SECONDARY = new Color(74, 141, 183);
    public static final Color COLOR_ACCENT_RED = new Color(200, 55, 45);
    public static final Color COLOR_BACKGROUND = new Color(244, 246, 249);
    public static final Color COLOR_SUCCESS = new Color(0, 130, 70);

    // 12 MongoDB Collections
    public static final String COL_CLIENTS = "clients";
    public static final String COL_EQUIPMENTS = "equipments";
    public static final String COL_INVOICES = "invoices";
    public static final String COL_PARTS = "parts";
    public static final String COL_REPAIR_ORDERS = "repairOrders";
    public static final String COL_SYSTEM_USERS = "systemUsers";
    public static final String COL_SUPPLIERS = "suppliers";
    public static final String COL_TECHNICIANS = "technicians";
    public static final String COL_SERVICE_CATALOG = "serviceCatalog";
    public static final String COL_STOCK_ALERTS = "stockAlerts";
    public static final String COL_PURCHASE_ORDERS = "purchaseOrders";
    public static final String COL_AUDIT_LOGS = "auditLogs";

    // Order Statuses (English stored in MongoDB)
    public static final String ORDER_REGISTERED = "REGISTERED";
    public static final String ORDER_IN_DIAGNOSIS = "IN_DIAGNOSIS";
    public static final String ORDER_IN_REPAIR = "IN_REPAIR";
    public static final String ORDER_READY = "READY";
    public static final String ORDER_DELIVERED = "DELIVERED";
    public static final String ORDER_CANCELLED = "CANCELLED";

    public static final String INVOICE_TYPE_REPAIR = "REPAIR";
    public static final String INVOICE_TYPE_DIRECT_SALE = "DIRECT_SALE";

    // Invoice Statuses (English stored in MongoDB)
    public static final String INVOICE_ISSUED = "ISSUED";
    public static final String INVOICE_PAID = "PAID";
    public static final String INVOICE_PENDING = "PENDING";
    public static final String INVOICE_CANCELLED = "CANCELLED";

    public static final String[] ORDER_STATUS_LABELS_ES = {
        "Registrada",
        "En Diagnostico",
        "Reparacion",
        "Lista",
        "Entregada",
        "Cancelada"
    };

    private static final Map<String, String> ORDER_CODE_TO_ES = new LinkedHashMap<>();
    private static final Map<String, String> ORDER_ES_TO_CODE = new LinkedHashMap<>();
    private static final Map<String, String> INVOICE_CODE_TO_ES = new LinkedHashMap<>();
    private static final Map<String, String> INVOICE_ES_TO_CODE = new LinkedHashMap<>();

    static {
        ORDER_CODE_TO_ES.put(ORDER_REGISTERED, "Registrada");
        ORDER_CODE_TO_ES.put(ORDER_IN_DIAGNOSIS, "En Diagnostico");
        ORDER_CODE_TO_ES.put(ORDER_IN_REPAIR, "Reparacion");
        ORDER_CODE_TO_ES.put(ORDER_READY, "Lista");
        ORDER_CODE_TO_ES.put(ORDER_DELIVERED, "Entregada");
        ORDER_CODE_TO_ES.put(ORDER_CANCELLED, "Cancelada");

        ORDER_ES_TO_CODE.put("Registrada", ORDER_REGISTERED);
        ORDER_ES_TO_CODE.put("Ingresado", ORDER_REGISTERED);
        ORDER_ES_TO_CODE.put("En Diagnostico", ORDER_IN_DIAGNOSIS);
        ORDER_ES_TO_CODE.put("En Diagnóstico", ORDER_IN_DIAGNOSIS);
        ORDER_ES_TO_CODE.put("Reparacion", ORDER_IN_REPAIR);
        ORDER_ES_TO_CODE.put("Reparación", ORDER_IN_REPAIR);
        ORDER_ES_TO_CODE.put("Lista", ORDER_READY);
        ORDER_ES_TO_CODE.put("Entregada", ORDER_DELIVERED);
        ORDER_ES_TO_CODE.put("Cancelada", ORDER_CANCELLED);

        INVOICE_CODE_TO_ES.put(INVOICE_ISSUED, "Emitida");
        INVOICE_CODE_TO_ES.put(INVOICE_PAID, "Pagada");
        INVOICE_CODE_TO_ES.put(INVOICE_PENDING, "Pendiente");
        INVOICE_CODE_TO_ES.put(INVOICE_CANCELLED, "Anulada");

        INVOICE_ES_TO_CODE.put("Emitida", INVOICE_ISSUED);
        INVOICE_ES_TO_CODE.put("Pagada", INVOICE_PAID);
        INVOICE_ES_TO_CODE.put("Pendiente", INVOICE_PENDING);
        INVOICE_ES_TO_CODE.put("Anulada", INVOICE_CANCELLED);
    }

    private AppConstants() {
    }

    public static String toOrderStatusCode(String value) {
        if (value == null || value.isBlank()) {
            return ORDER_REGISTERED;
        }
        String trimmed = value.trim();
        if (ORDER_CODE_TO_ES.containsKey(trimmed)) {
            return trimmed;
        }
        return ORDER_ES_TO_CODE.getOrDefault(trimmed, trimmed);
    }

    public static String toOrderStatusLabel(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        String trimmed = value.trim();
        if (ORDER_CODE_TO_ES.containsKey(trimmed)) {
            return ORDER_CODE_TO_ES.get(trimmed);
        }
        String code = ORDER_ES_TO_CODE.get(trimmed);
        return code != null ? ORDER_CODE_TO_ES.get(code) : trimmed;
    }

    public static boolean isValidOrderStatus(String value) {
        if (value == null) {
            return false;
        }
        String trimmed = value.trim();
        return ORDER_CODE_TO_ES.containsKey(trimmed)
                || ORDER_ES_TO_CODE.containsKey(trimmed);
    }

    public static String toInvoiceStatusCode(String value) {
        if (value == null || value.isBlank()) {
            return INVOICE_ISSUED;
        }
        String trimmed = value.trim();
        if (INVOICE_CODE_TO_ES.containsKey(trimmed)) {
            return trimmed;
        }
        return INVOICE_ES_TO_CODE.getOrDefault(trimmed, trimmed);
    }

    public static String toInvoiceStatusLabel(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        String trimmed = value.trim();
        if (INVOICE_CODE_TO_ES.containsKey(trimmed)) {
            return INVOICE_CODE_TO_ES.get(trimmed);
        }
        String code = INVOICE_ES_TO_CODE.get(trimmed);
        return code != null ? INVOICE_CODE_TO_ES.get(code) : trimmed;
    }

    public static boolean isRepairInvoice(String value) {
        return INVOICE_TYPE_REPAIR.equalsIgnoreCase(value)
                || "Reparacion".equalsIgnoreCase(value) || "Reparación".equalsIgnoreCase(value);
    }

    public static boolean isDirectSaleInvoice(String value) {
        return INVOICE_TYPE_DIRECT_SALE.equalsIgnoreCase(value)
                || "Venta directa".equalsIgnoreCase(value);
    }

    public static String toInvoiceTypeLabel(String value) {
        if (isRepairInvoice(value)) {
            return "Reparacion";
        }
        if (isDirectSaleInvoice(value)) {
            return "Venta directa";
        }
        return value == null ? "" : value;
    }

    public static File getBaseDocumentsDir() {
        String home = System.getProperty("user.home");
        File docsEs = new File(home, "Documentos");
        File docsEn = new File(home, "Documents");
        File baseDocs = docsEs.exists() ? docsEs : docsEn;
        File appDir = new File(baseDocs, "TecniZone");
        if (!appDir.exists()) {
            appDir.mkdirs();
        }
        return appDir;
    }

    public static File getInvoicesDir() {
        File dir = new File(getBaseDocumentsDir(), "Facturas");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    public static File getPurchaseOrdersDir() {
        File dir = new File(getBaseDocumentsDir(), "OrdenesCompra");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    public static File getReportsDir() {
        File dir = new File(getBaseDocumentsDir(), "Reportes");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }
}
