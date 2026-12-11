
package ec.edu.espe.tecnizoneapp.utils;

import ec.edu.espe.tecnizoneapp.model.Client;
import ec.edu.espe.tecnizoneapp.model.DirectSale;
import ec.edu.espe.tecnizoneapp.model.Equipment;
import ec.edu.espe.tecnizoneapp.model.Invoice;
import ec.edu.espe.tecnizoneapp.model.MonthlyReport;
import ec.edu.espe.tecnizoneapp.model.OrderPartDetail;
import ec.edu.espe.tecnizoneapp.model.Part;
import ec.edu.espe.tecnizoneapp.model.RepairOrder;
import ec.edu.espe.tecnizoneapp.model.ServiceCatalog;
import ec.edu.espe.tecnizoneapp.model.StatusLog;
import ec.edu.espe.tecnizoneapp.model.StockAlert;
import ec.edu.espe.tecnizoneapp.model.Supplier;
import ec.edu.espe.tecnizoneapp.model.SystemUser;
import ec.edu.espe.tecnizoneapp.model.Technician;
import ec.edu.espe.tecnizoneapp.model.WarrantyChecklist;


import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.UpdateOptions;
import org.bson.Document;

import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.combine;
import static com.mongodb.client.model.Updates.set;

/**
 *
 * @author Lesly Muzo, CodeX3Team, @ESPE
 */
public class DataPersistController {

    private final JsonManager<Client> clientManager =
            new JsonManager<>("clients.json", json ->
                new Client(
                    json.optString("clientId", "N/A"),
                    json.optString("fullName", "N/A"),
                    json.optString("phoneNumber", "N/A")
                )
            );

    private final JsonManager<Part> partManager =
            new JsonManager<>("parts.json", json ->
                new Part(
                    json.optString("code", "P00"),
                    json.optString("name", "Sin Nombre"),
                    json.optInt("currentStock", 0),
                    json.optInt("minStock", 0),
                    json.optDouble("price", 0.0)
                )
            );

    private final JsonManager<Equipment> equipmentManager =
            new JsonManager<>("equipments.json");

    private final JsonManager<RepairOrder> repairOrderManager =
            new JsonManager<>("repairOrders.json");

    private final JsonManager<Invoice> invoiceManager =
            new JsonManager<>("invoices.json");

    private final JsonManager<DirectSale> directSaleManager =
            new JsonManager<>("directSales.json");

    private final JsonManager<OrderPartDetail> orderPartDetailManager =
            new JsonManager<>("orderPartDetails.json");

    private final JsonManager<ServiceCatalog> serviceCatalogManager =
            new JsonManager<>("serviceCatalog.json");

    private final JsonManager<Supplier> supplierManager =
            new JsonManager<>("suppliers.json");

    private final JsonManager<SystemUser> systemUserManager =
            new JsonManager<>("systemUsers.json");

    private final JsonManager<Technician> technicianManager =
            new JsonManager<>("technicians.json");

    private final JsonManager<WarrantyChecklist> warrantyChecklistManager =
            new JsonManager<>("warrantyChecklists.json");

    private final CsvManager<MonthlyReport> monthlyReportCsvManager =
            new CsvManager<>("monthlyReports.csv");

    private final CsvManager<StatusLog> statusLogCsvManager =
            new CsvManager<>("statusLogs.csv");

    private final CsvManager<StockAlert> stockAlertCsvManager =
            new CsvManager<>("stockAlerts.csv");

    // ==================== MONGODB ====================

    private MongoCollection<Document> getCollection(String name) {
        MongoDatabase database = MongoController.getDatabase();
        return database.getCollection(name);
    }

    // ==================== CLIENTS ====================

    public void loadClients(ArrayList<Client> clients) {

        MongoCollection<Document> collection =
                getCollection("clients");

        ArrayList<Client> loadedClients = new ArrayList<>();

        for (Document doc : collection.find()) {

            Client client = new Client(
                    doc.getString("clientId"),
                    doc.getString("fullName"),
                    doc.getString("phoneNumber")
            );

            loadedClients.add(client);
        }

        clients.clear();
        clients.addAll(loadedClients);

        System.out.println(
                ">> Clientes cargados desde MongoDB."
        );
    }

    public void saveClient(Client client) {

        MongoCollection<Document> collection =
                getCollection("clients");

        Document document = new Document()
                .append("clientId", client.getClientId())
                .append("fullName", client.getFullName())
                .append("phoneNumber", client.getPhoneNumber());

        collection.updateOne(eq("clientId", client.getClientId()),
                new Document("$set", document), new UpdateOptions().upsert(true));

        System.out.println(
                ">> Cliente guardado en MongoDB correctamente."
        );
    }

    public void overwriteClients(List<Client> clients) {

        for (Client client : clients) {
            saveClient(client);
        }
    }

    public boolean deleteClient(String clientId) {

        if (countOrdersByClient(clientId) > 0 || countInvoicesByClient(clientId) > 0
                || getCollection("equipments").countDocuments(eq("ownerClientId", clientId)) > 0) {
            throw new IllegalArgumentException("El cliente tiene equipos, ordenes o facturas asociados.");
        }
        boolean deleted = getCollection("clients").deleteOne(
                eq("clientId", clientId)
        ).getDeletedCount() > 0;

        if (deleted) {

            System.out.println(
                    ">> Cliente eliminado de MongoDB."
            );
        }

        return deleted;
    }

    public Client findClient(String clientId) {

        Document doc = getCollection("clients")
                .find(eq("clientId", clientId))
                .first();

        if (doc == null) {
            return null;
        }

        return new Client(
                doc.getString("clientId"),
                doc.getString("fullName"),
                doc.getString("phoneNumber")
        );
    }

    public boolean clientExists(String clientId) {

        return findClient(clientId) != null;
    }

    /**
     * Actualiza nombre y telefono de un cliente existente.
     *
     * @return false si el cliente no existe
     */
    public boolean updateClient(
            String clientId, String fullName, String phoneNumber) {

        boolean updated = getCollection("clients").updateOne(
                eq("clientId", clientId),
                combine(
                        set("fullName", fullName),
                        set("phoneNumber", phoneNumber)
                )
        ).getMatchedCount() > 0;

        if (updated) {

            System.out.println(
                    ">> Cliente actualizado en MongoDB."
            );
        }

        return updated;
    }

    /** Ordenes de reparacion asociadas a un cliente. */
    public long countOrdersByClient(String clientId) {

        return getCollection("repairOrders").countDocuments(
                eq("clientId", clientId)
        );
    }

    /** Facturas emitidas a un cliente. */
    public long countInvoicesByClient(String clientId) {

        return getCollection("invoices").countDocuments(
                eq("clientId", clientId)
        );
    }

    // ==================== EQUIPMENT ====================

    public void saveEquipment(Equipment equipment) {

        MongoCollection<Document> collection =
                getCollection("equipments");

        Document document = new Document()
                .append("serialNumber", equipment.getSerialNumber())
                .append("deviceType", equipment.getDeviceType())
                .append("brand", equipment.getBrand())
                .append("model", equipment.getModel())
                .append("reportedFaults", equipment.getReportedFaults());

        if (equipment.getOwnerClient() != null) {

            document.append(
                    "ownerClientId",
                    equipment.getOwnerClient().getClientId()
            );
        }

        if (equipment.getOwnerClient() == null
                || !clientExists(equipment.getOwnerClient().getClientId())) {
            throw new IllegalArgumentException("El propietario del equipo no existe en MongoDB.");
        }
        collection.updateOne(eq("serialNumber", equipment.getSerialNumber()),
                new Document("$set", document), new UpdateOptions().upsert(true));

        System.out.println(
                ">> Equipo guardado en MongoDB correctamente."
        );
    }

    public void loadEquipments(
            ArrayList<Equipment> equipments,
            List<Client> clients) {

        MongoCollection<Document> collection =
                getCollection("equipments");

        ArrayList<Equipment> loadedEquipments = new ArrayList<>();

        for (Document doc : collection.find()) {

            String ownerId = doc.getString("ownerClientId");

            Client owner = clients.stream()
                    .filter(c -> c.getClientId().equals(ownerId))
                    .findFirst()
                    .orElse(null);

            Equipment equipment = new Equipment(
                    doc.getString("serialNumber"),
                    doc.getString("deviceType"),
                    doc.getString("brand"),
                    doc.getString("model"),
                    doc.getString("reportedFaults"),
                    owner
            );

            loadedEquipments.add(equipment);
        }

        equipments.clear();
        equipments.addAll(loadedEquipments);

        System.out.println(
                ">> Equipos cargados desde MongoDB."
        );
    }

    public boolean deleteEquipment(String serialNumber) {

        if (countOrdersBySerial(serialNumber) > 0) {
            throw new IllegalArgumentException("El equipo tiene ordenes de reparacion asociadas.");
        }
        boolean deleted = getCollection("equipments").deleteOne(
                eq("serialNumber", serialNumber)
        ).getDeletedCount() > 0;

        if (deleted) {

            System.out.println(
                    ">> Equipo eliminado de MongoDB."
            );
        }

        return deleted;
    }

    /** Elimina todos los equipos que pertenecen a un cliente. */
    public long deleteEquipmentsByClient(String clientId) {

        if (countOrdersByClient(clientId) > 0 || countInvoicesByClient(clientId) > 0) {
            throw new IllegalArgumentException("El cliente tiene ordenes o facturas asociadas.");
        }
        for (Document equipment : getCollection("equipments").find(eq("ownerClientId", clientId))) {
            if (countOrdersBySerial(equipment.getString("serialNumber")) > 0) {
                throw new IllegalArgumentException("Un equipo del cliente tiene ordenes asociadas.");
            }
        }
        long deleted = getCollection("equipments").deleteMany(
                eq("ownerClientId", clientId)
        ).getDeletedCount();

        System.out.println(
                ">> Equipos del cliente eliminados de MongoDB: " + deleted
        );

        return deleted;
    }

    public Equipment findEquipment(String serialNumber) {

        Document doc = getCollection("equipments")
                .find(eq("serialNumber", serialNumber))
                .first();

        if (doc == null) {
            return null;
        }

        String ownerId = doc.getString("ownerClientId");

        Client owner = ownerId == null ? null : findClient(ownerId);

        return new Equipment(
                doc.getString("serialNumber"),
                doc.getString("deviceType"),
                doc.getString("brand"),
                doc.getString("model"),
                doc.getString("reportedFaults"),
                owner
        );
    }

    public boolean equipmentExists(String serialNumber) {

        return getCollection("equipments")
                .find(eq("serialNumber", serialNumber))
                .first() != null;
    }

    /**
     * Updates type, brand, model and reported faults.
     * The serial number is not modified.
     *
     * @return false si el equipo no existe
     */
    public boolean updateEquipment(
            String serialNumber,
            String deviceType,
            String brand,
            String model,
            String reportedFaults) {

        boolean updated = getCollection("equipments").updateOne(
                eq("serialNumber", serialNumber),
                combine(
                        set("deviceType", deviceType),
                        set("brand", brand),
                        set("model", model),
                        set("reportedFaults", reportedFaults)
                )
        ).getMatchedCount() > 0;

        if (updated) {

            System.out.println(
                    ">> Equipo actualizado en MongoDB."
            );
        }

        return updated;
    }

    /** Ordenes de reparacion asociadas a un equipo. */
    public long countOrdersBySerial(String serialNumber) {

        return getCollection("repairOrders").countDocuments(
                eq("serialNumber", serialNumber)
        );
    }

    // ==================== PARTS ====================

    public void loadParts(ArrayList<Part> parts) {
        parts.addAll(partManager.loadAll());
    }

    public void savePart(Part part) {
        partManager.save(part);
    }

    public void overwriteParts(List<Part> parts) {
        partManager.saveAll(parts);
    }

    // ==================== REPAIR ORDERS ====================

    public void loadRepairOrders(
            ArrayList<RepairOrder> orders,
            List<Client> clients) {

        JsonManager<RepairOrder> loader =
                new JsonManager<>("repairOrders.json", json -> {

            String orderNumber =
                    json.optString("orderNumber", "ORD-000");

            String clientId =
                    json.optString("clientId", "");

            String serialNumber =
                    json.optString("serialNumber", "EQ-" + orderNumber);

            Client owner = clients.stream()
                    .filter(c -> c.getClientId().equalsIgnoreCase(clientId))
                    .findFirst()
                    .orElse(clientId.isEmpty()
                            ? null
                            : new Client(
                                    clientId,
                                    "Cliente Registrado",
                                    "N/A"
                            ));

            Equipment device = new Equipment(
                    serialNumber,
                    "Equipo General",
                    "Generico",
                    "Estandar",
                    "N/A",
                    owner
            );

            RepairOrder order = new RepairOrder(
                    orderNumber,
                    owner,
                    device,
                    new Date()
            );

            order.setCurrentStatus(
                    json.optString("currentStatus", "Registrada")
            );

            order.setLaborCost(
                    json.optDouble("laborCost", 0.0)
            );

            order.setPartsCost(
                    json.optDouble("partsCost", 0.0)
            );

            order.setTotalAmount(
                    json.optDouble("totalAmount", 0.0)
            );

            return order;
        });

        orders.addAll(loader.loadAll());
    }

    public void saveRepairOrder(RepairOrder order) {
        repairOrderManager.save(order);
    }

    public void overwriteRepairOrders(List<RepairOrder> orders) {
        repairOrderManager.saveAll(orders);
    }

    // ==================== JSON PERSISTENCE ====================

    public void saveInvoice(Invoice invoice) {
        invoiceManager.save(invoice);
    }

    public void saveDirectSale(DirectSale sale) {
        directSaleManager.save(sale);
    }

    public void saveOrderPartDetail(OrderPartDetail detail) {
        orderPartDetailManager.save(detail);
    }

    public void saveServiceCatalog(ServiceCatalog service) {
        serviceCatalogManager.save(service);
    }

    public void saveSupplier(Supplier supplier) {
        supplierManager.save(supplier);
    }

    public void saveSystemUser(SystemUser user) {
        systemUserManager.save(user);
    }

    public void saveTechnician(Technician technician) {
        technicianManager.save(technician);
    }

    public void saveWarrantyChecklist(WarrantyChecklist checklist) {
        warrantyChecklistManager.save(checklist);
    }

    // ==================== CSV PERSISTENCE ====================

    public void saveMonthlyReport(MonthlyReport report) {
        monthlyReportCsvManager.save(report);
    }

    public void saveStatusLog(StatusLog log) {
        statusLogCsvManager.save(log);
    }

    public void saveStockAlert(StockAlert alert) {
        stockAlertCsvManager.save(alert);
    }

    // ==================== FILE MANAGEMENT ====================

    public void clearFileContent(String filename) {

        try {
            File file = new File(filename);

            if (file.exists()) {
                new PrintWriter(filename).close();
            }

        } catch (Exception e) {

            System.out.println(
                    ">> Error al limpiar "
                    + filename + ": " + e.getMessage()
            );
        }
    }

    public void displayRawFileContent(String filename) {

        File file = new File(filename);

        System.out.println(
                "\n===== CONTENIDO DEL ARCHIVO: "
                + filename + " ====="
        );

        if (!file.exists() || file.length() == 0) {

            System.out.println(
                    "(El archivo no existe o esta vacio)"
            );

            return;
        }

        try (Scanner reader = new Scanner(file)) {

            int lineNum = 1;

            while (reader.hasNextLine()) {

                System.out.println(
                        "[" + lineNum++ + "] " + reader.nextLine()
                );
            }

        } catch (Exception e) {

            System.out.println(
                    ">> Error al leer el archivo "
                    + filename + ": " + e.getMessage()
            );
        }
    }
}
