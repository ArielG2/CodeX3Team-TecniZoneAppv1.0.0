
package ec.edu.espe.tecnizoneapp.controller;

import ec.edu.espe.tecnizoneapp.domain.DirectSale;
import ec.edu.espe.tecnizoneapp.domain.MonthlyReport;
import ec.edu.espe.tecnizoneapp.domain.OrderPartDetail;
import ec.edu.espe.tecnizoneapp.domain.StatusLog;
import ec.edu.espe.tecnizoneapp.domain.WarrantyChecklist;
import ec.edu.espe.tecnizoneapp.model.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Facade for application CRUD operations. It centralizes access to the existing
 * persistence implementation instead of duplicating MongoDB or file logic.
 */
public class CrudController {
    private final DataPersistController persistence;

    public CrudController() {
        this(new DataPersistController());
    }

    public CrudController(DataPersistController persistence) {
        if (persistence == null) {
            throw new IllegalArgumentException("El controlador de persistencia es obligatorio.");
        }
        this.persistence = persistence;
    }

    public void loadClients(ArrayList<Client> values) { persistence.loadClients(values); }

    public void loadEquipments(ArrayList<Equipment> values, List<Client> clients) {
        persistence.loadEquipments(values, clients);
    }

    public boolean equipmentExists(String serial) { return persistence.equipmentExists(serial); }

    public boolean clientExists(String id) { return persistence.clientExists(id); }

    public long countOrdersByClient(String id) { return persistence.countOrdersByClient(id); }

    // Nuevo método para contar órdenes mediante el número de serie del equipo.
    public long countOrdersBySerial(String serialNumber) {
        return persistence.countOrdersBySerial(serialNumber);
    }

    public long countInvoicesByClient(String id) { return persistence.countInvoicesByClient(id); }

    public long deleteEquipmentsByClient(String id) { return persistence.deleteEquipmentsByClient(id); }

    public void saveClient(Client value) { persistence.saveClient(value); }

    public boolean updateClient(String id, String name, String phone) {
        return persistence.updateClient(id, name, phone);
    }

    public Client findClient(String id) { return persistence.findClient(id); }

    public boolean deleteClient(String id) { return persistence.deleteClient(id); }

    public void saveEquipment(Equipment value) { persistence.saveEquipment(value); }

    public Equipment findEquipment(String serial) { return persistence.findEquipment(serial); }

    public boolean updateEquipment(String serial, String type, String brand, String model, String faults) {
        return persistence.updateEquipment(serial, type, brand, model, faults);
    }

    public boolean deleteEquipment(String serial) { return persistence.deleteEquipment(serial); }

    public void savePart(Part value) { persistence.savePart(value); }

    public void overwriteParts(List<Part> values) { persistence.overwriteParts(values); }

    public void saveRepairOrder(RepairOrder value) { persistence.saveRepairOrder(value); }

    public void overwriteRepairOrders(List<RepairOrder> values) { persistence.overwriteRepairOrders(values); }

    public void saveInvoice(Invoice value) { persistence.saveInvoice(value); }

    public void saveDirectSale(DirectSale value) { persistence.saveDirectSale(value); }

    public void saveOrderPartDetail(OrderPartDetail value) { persistence.saveOrderPartDetail(value); }

    public void saveServiceCatalog(ServiceCatalog value) { persistence.saveServiceCatalog(value); }

    public void saveSupplier(Supplier value) { persistence.saveSupplier(value); }

    public void saveSystemUser(SystemUser value) { persistence.saveSystemUser(value); }

    public void saveTechnician(Technician value) { persistence.saveTechnician(value); }

    public void saveWarrantyChecklist(WarrantyChecklist value) { persistence.saveWarrantyChecklist(value); }

    public void saveMonthlyReport(MonthlyReport value) { persistence.saveMonthlyReport(value); }

    public void saveStatusLog(StatusLog value) { persistence.saveStatusLog(value); }

    public void saveStockAlert(StockAlert value) { persistence.saveStockAlert(value); }

    public void clearFileContent(String filename) { persistence.clearFileContent(filename); }

    public void displayRawFileContent(String filename) { persistence.displayRawFileContent(filename); }
}
