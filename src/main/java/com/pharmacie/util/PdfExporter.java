package com.pharmacie.util;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import java.io.File;
import java.io.FileOutputStream;
import java.util.List;
import java.awt.Color;

/**
 * Utilitaire d'export PDF pour les vues de l'application.
 */
public class PdfExporter {

    private static final Font TITLE_FONT = new Font(Font.HELVETICA, 16, Font.BOLD, new Color(15, 23, 42));
    private static final Font HEADER_FONT = new Font(Font.HELVETICA, 10, Font.BOLD, new Color(71, 85, 105));
    private static final Font CELL_FONT = new Font(Font.HELVETICA, 10, Font.NORMAL, new Color(15, 23, 42));
    private static final Font META_FONT = new Font(Font.HELVETICA, 9, Font.NORMAL, new Color(148, 163, 184));
    private static final Color HEADER_BG = new Color(248, 250, 251);
    private static final Color BORDER_COLOR = new Color(226, 232, 240);
    private static final Color ACCENT_COLOR = new Color(5, 150, 105);

    /**
     * Exporte un tableau de donnees en PDF.
     * @param titre le titre du document
     * @param colonnes les en-tetes de colonnes
     * @param lignes les donnees (liste de tableaux de String)
     * @param fichier le fichier de destination
     * @param nbTotal nombre total d'enregistrements (peut differer si filtre actif)
     */
    public static void exporterTable(String titre, List<String> colonnes,
                                      List<String[]> lignes, File fichier,
                                      int nbTotal) throws Exception {
        Document doc = new Document(PageSize.A4.rotate()); // Paysage pour les tableaux
        PdfWriter.getInstance(doc, new FileOutputStream(fichier));
        doc.open();

        // En-tete
        Paragraph titlePara = new Paragraph(titre, TITLE_FONT);
        titlePara.setSpacingAfter(4);
        doc.add(titlePara);

        // Metadonnees
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm");
        Paragraph meta = new Paragraph("Export\u00e9 le " + sdf.format(new java.util.Date())
            + " \u2014 " + lignes.size() + " r\u00e9sultat(s)"
            + (lignes.size() != nbTotal ? " sur " + nbTotal + " au total" : ""), META_FONT);
        meta.setSpacingAfter(16);
        doc.add(meta);

        // Tableau
        PdfPTable table = new PdfPTable(colonnes.size());
        table.setWidthPercentage(100);
        table.setSpacingBefore(8);

        // En-tetes de colonnes
        for (String col : colonnes) {
            PdfPCell cell = new PdfPCell(new Phrase(col, HEADER_FONT));
            cell.setBackgroundColor(HEADER_BG);
            cell.setBorderColor(BORDER_COLOR);
            cell.setPadding(8);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            table.addCell(cell);
        }

        // Lignes de donnees
        for (String[] row : lignes) {
            for (String value : row) {
                PdfPCell cell = new PdfPCell(new Phrase(value != null ? value : "", CELL_FONT));
                cell.setBorderColor(BORDER_COLOR);
                cell.setPadding(6);
                table.addCell(cell);
            }
        }

        doc.add(table);

        // Pied de page
        Paragraph footer = new Paragraph("\nDauphine Pharmacie \u2014 SGPA", META_FONT);
        footer.setAlignment(Element.ALIGN_CENTER);
        doc.add(footer);

        doc.close();
    }
}
