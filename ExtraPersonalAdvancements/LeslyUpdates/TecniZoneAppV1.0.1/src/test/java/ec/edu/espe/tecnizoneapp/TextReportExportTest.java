package ec.edu.espe.tecnizoneapp;

import ec.edu.espe.tecnizoneapp.utils.UniversalReportExporter;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.*;

/**
 * PB-09: the monthly report is exported as plain text.
 *
 * @author CodeX3Team, @ESPE
 */
public class TextReportExportTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void exportsAlignedPlainText() throws IOException {

        File file = folder.newFile("reporte.txt");

        UniversalReportExporter.exportText(
                file,
                "Resumen Mensual",
                "Propietario: David Oquendo",
                new String[]{"Indicador", "Valor"},
                List.of(
                        new String[]{"Reparaciones completadas", "4"},
                        new String[]{"ARPR", "$27.50"}));

        String text = Files.readString(file.toPath(), StandardCharsets.UTF_8);

        assertTrue(text.startsWith("RESUMEN MENSUAL"));
        assertTrue(text.contains("Reparaciones completadas  4"));
        assertTrue(text.contains("ARPR                      $27.50"));
        assertTrue(text.contains("Total de registros: 2"));
    }
}
