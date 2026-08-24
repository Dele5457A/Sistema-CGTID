package utng.gtid232.adla.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import utng.gtid232.adla.modelo.Reporte;

/**
 * Clase utilitaria encargada de la generación y exportación de reportes institucionales en formato Excel (.xlsx)
 * utilizando Apache POI para bitácoras, inventarios y movimientos ambientales.
 * 
 * <<Fue hecha por Ruben José Quintero Carrillo>>
 */
public class GeneradorExcel {

    // MÉTODO PUENTE PARA LLAMADAS GENERALES DESDE EL CONTROLLER
    public static void exportarARuta(List<Reporte> listaDatos, String tituloReporte, String rutaDestino) {
        if (tituloReporte != null && tituloReporte.toLowerCase().contains("ambiente")) {
            exportarAmbiente(listaDatos, rutaDestino);
        } else if (tituloReporte != null && tituloReporte.toLowerCase().contains("inventario")) {
            exportarInventario(listaDatos, rutaDestino);
        } else {
            exportarPrestamos(listaDatos, rutaDestino);
        }
    }

    // 1. REPORTE DE HISTORIAL DE PRÉSTAMOS
    public static void exportarPrestamos(List<Reporte> listaDatos, String rutaDestino) {
        String[] columnas = {
            "REFERENCIA ID", "DETALLE DE ACTIVIDAD", "FECHA DE REGISTRO", 
            "HORA", "CONDICIÓN", "RESPONSABLE"
        };
        generarExcelBase(listaDatos, "BITÁCORA DE USO Y PRÉSTAMOS", columnas, rutaDestino, 1);
    }

    // 2. REPORTE DE INVENTARIO DE EQUIPOS
    public static void exportarInventario(List<Reporte> listaDatos, String rutaDestino) {
        String[] columnas = {
            "REFERENCIA ID", "DETALLE DE ACTIVIDAD", "FECHA DE REGISTRO", 
            "HORA", "CONDICIÓN", "RESPONSABLE"
        };
        generarExcelBase(listaDatos, "INVENTARIO GENERAL DE EQUIPOS", columnas, rutaDestino, 2);
    }

    // 3. REPORTE DE MOVIMIENTOS AMBIENTALES (KARDEX - DESECHOS AMBIENTALES)
    public static void exportarAmbiente(List<Reporte> listaDatos, String rutaDestino) {
        String[] columnas = {
            "ID MOV.", "CÓDIGO", "NOMBRE EQUIPO", "ACCIÓN", 
            "CANTIDAD (kg)", "OBSERVACIONES", "FECHA", "CONSUMIBLE"
        };
        generarExcelBase(listaDatos, "HISTORIAL DE MOVIMIENTOS AMBIENTALES", columnas, rutaDestino, 3);
    }

    private static void generarExcelBase(List<Reporte> listaDatos, String subtituloReporte, String[] columnas, String rutaDestino, int tipoReporte) {
        try (Workbook workbook = new XSSFWorkbook(); 
             FileOutputStream fos = new FileOutputStream(rutaDestino)) {

            Sheet sheet = workbook.createSheet("REPORTE CGTID");

            // --- ESTILOS DE CELDAS INSTITUCIONALES ---
            CellStyle estiloTituloBold = crearEstiloTexto(workbook, (short) 11, true, HorizontalAlignment.CENTER);
            CellStyle estiloSubtituloBold = crearEstiloTexto(workbook, (short) 10, true, HorizontalAlignment.CENTER);
            
            // Encabezado Gris de la Tabla (#C0C0C0 / GREY_25_PERCENT)
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setFontName("Calibri");
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 10);
            headerFont.setColor(IndexedColors.BLACK.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            headerStyle.setWrapText(true);
            aplicarBordes(headerStyle);

            // Celdas de datos con bordes delgados
            CellStyle dataStyle = workbook.createCellStyle();
            Font dataFont = workbook.createFont();
            dataFont.setFontName("Calibri");
            dataFont.setFontHeightInPoints((short) 10);
            dataStyle.setFont(dataFont);
            dataStyle.setAlignment(HorizontalAlignment.CENTER);
            dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            aplicarBordes(dataStyle);

            // Estilos del Pie de Página (Fecha y Control F-JCG-04)
            CellStyle footerIzquierdaStyle = workbook.createCellStyle();
            Font footerFont = workbook.createFont();
            footerFont.setFontName("Calibri");
            footerFont.setFontHeightInPoints((short) 9);
            footerFont.setItalic(true);
            footerIzquierdaStyle.setFont(footerFont);
            footerIzquierdaStyle.setAlignment(HorizontalAlignment.LEFT);

            CellStyle footerDerechaStyle = workbook.createCellStyle();
            footerDerechaStyle.setFont(footerFont);
            footerDerechaStyle.setAlignment(HorizontalAlignment.RIGHT);

            int numFila = 0;

            // ENCABEZADO INSTITUCIONAL (Comienza en Columna B = 1 para no tapar el logo en A)
            Row row1 = sheet.createRow(numFila++);
            row1.setHeightInPoints(24);
            Cell cell1 = row1.createCell(1);
            cell1.setCellValue("UNIVERSIDAD TECNOLÓGICA DEL NORTE DE GUANAJUATO");
            cell1.setCellStyle(estiloTituloBold);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 1, columnas.length - 1));

            Row row2 = sheet.createRow(numFila++);
            row2.setHeightInPoints(22);
            Cell cell2 = row2.createCell(1);
            cell2.setCellValue(subtituloReporte);
            cell2.setCellStyle(estiloSubtituloBold);
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 1, columnas.length - 1));

            Row row3 = sheet.createRow(numFila++);
            row3.setHeightInPoints(22);
            Cell cell3 = row3.createCell(1);
            cell3.setCellValue("ÁREA: CENTRO GLOBAL DE TECNOLOGÍAS DE LA INFORMACIÓN");
            cell3.setCellStyle(estiloSubtituloBold);
            sheet.addMergedRegion(new CellRangeAddress(2, 2, 1, columnas.length - 1));

            numFila++; // Espacio en blanco separador

            // CABECERA DE LA TABLA (GRIS CON BORDES)
            Row rowHeader = sheet.createRow(numFila++);
            rowHeader.setHeightInPoints(25);
            for (int i = 0; i < columnas.length; i++) {
                Cell cell = rowHeader.createCell(i);
                cell.setCellValue(columnas[i]);
                cell.setCellStyle(headerStyle);
            }

            // LLENADO DE DATOS EN LA TABLA
            if (listaDatos != null && !listaDatos.isEmpty()) {
                for (Reporte r : listaDatos) {
                    Row row = sheet.createRow(numFila++);
                    row.setHeightInPoints(18);

                    if (tipoReporte == 3) {
                        // Llenado para el módulo de Desechos Ambientales (8 columnas)
                        crearCeldaData(row, 0, r.getIdMovimiento(), dataStyle);
                        crearCeldaData(row, 1, r.getCodigoEquipo(), dataStyle);
                        crearCeldaData(row, 2, r.getNombreEquipo(), dataStyle);
                        crearCeldaData(row, 3, r.getAccion(), dataStyle);
                        crearCeldaData(row, 4, r.getCantidadKg(), dataStyle);
                        crearCeldaData(row, 5, r.getObservaciones(), dataStyle);
                        crearCeldaData(row, 6, r.getFechaRegistro(), dataStyle);
                        crearCeldaData(row, 7, r.getTipoConsumible(), dataStyle);
                    } else {
                        // Llenado para Préstamos / Inventario (6 columnas)
                        crearCeldaData(row, 0, r.getReferenciaId(), dataStyle);
                        crearCeldaData(row, 1, r.getDetalleActividad(), dataStyle);
                        crearCeldaData(row, 2, r.getFechaRegistro(), dataStyle);
                        crearCeldaData(row, 3, r.getHora(), dataStyle);
                        crearCeldaData(row, 4, r.getCondicion(), dataStyle);
                        crearCeldaData(row, 5, r.getResponsable(), dataStyle);
                    }
                }
            }

            numFila += 1; // Separador inferior

            // PIE DE PÁGINA (FECHA + CÓDIGO DE CONTROL)
            String fechaHoy = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            Row rowFooter = sheet.createRow(numFila);

            Cell cellFecha = rowFooter.createCell(0);
            cellFecha.setCellValue("Fecha del reporte: " + fechaHoy);
            cellFecha.setCellStyle(footerIzquierdaStyle);

            Cell cellFooter = rowFooter.createCell(columnas.length - 1);
            cellFooter.setCellValue("F-JCG-04");
            cellFooter.setCellStyle(footerDerechaStyle);

            // AUTOAJUSTE Y MARGEN DE COLUMNAS
            for (int i = 0; i < columnas.length; i++) {
                sheet.autoSizeColumn(i);
                int anchoActual = sheet.getColumnWidth(i);
                sheet.setColumnWidth(i, Math.max(anchoActual + 1500, 4200));
            }

            // Insertar el logo institucional en la Columna A sin sobreponerse
            intentarCargarLogo(workbook, sheet);

            workbook.write(fos);

        } catch (Exception e) {
            System.err.println("Error al generar el archivo Excel: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void intentarCargarLogo(Workbook workbook, Sheet sheet) {
        String[] nombresImagenes = {
            "Universidad_Tecnológica_del_Norte_de_Guanajuato.png",
            "Icono_encabezado.png",
            "logo.png",
            "logo.jpg",
            "UTNG.png",
            "utng.png"
        };

        String baseRuta = "/utng/gtid232/adla/IMG/";

        for (String nombre : nombresImagenes) {
            String rutaCompleta = baseRuta + nombre;
            try (InputStream is = GeneradorExcel.class.getResourceAsStream(rutaCompleta)) {
                if (is != null) {
                    byte[] bytes = IOUtils.toByteArray(is);
                    
                    int pictureType = nombre.toLowerCase().endsWith(".jpg") || nombre.toLowerCase().endsWith(".jpeg")
                            ? Workbook.PICTURE_TYPE_JPEG 
                            : Workbook.PICTURE_TYPE_PNG;

                    int pictureIdx = workbook.addPicture(bytes, pictureType);
                    
                    Drawing<?> drawing = sheet.createDrawingPatriarch();
                    ClientAnchor anchor = workbook.getCreationHelper().createClientAnchor();
                    
                    // Se coloca en A1 respetando el espacio
                    anchor.setCol1(0);
                    anchor.setRow1(0);
                    anchor.setCol2(1);
                    anchor.setRow2(3);
                    anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);

                    Picture pict = drawing.createPicture(anchor, pictureIdx);
                    pict.resize(0.75); // Ajuste visual de escala del logo
                    return;
                }
            } catch (Exception e) {
                System.err.println("Error al cargar el logo desde " + rutaCompleta + ": " + e.getMessage());
            }
        }
    }

    private static void crearCeldaData(Row row, int colIndex, Object valor, CellStyle style) {
        Cell cell = row.createCell(colIndex);
        cell.setCellValue(valor != null ? String.valueOf(valor) : "");
        cell.setCellStyle(style);
    }

    private static CellStyle crearEstiloTexto(Workbook wb, short fontSize, boolean bold, HorizontalAlignment align) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setFontName("Calibri");
        font.setFontHeightInPoints(fontSize);
        font.setBold(bold);
        style.setFont(font);
        style.setAlignment(align);
        return style;
    }

    private static void aplicarBordes(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
    }
}