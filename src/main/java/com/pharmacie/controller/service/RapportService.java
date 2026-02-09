package com.pharmacie.controller.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.pharmacie.model.Stock;
import com.pharmacie.model.Vente;
import com.pharmacie.model.dao.VenteDao;
import com.pharmacie.util.FormatUtils;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Service de génération de rapports financiers au format PDF.
 * Utilise la bibliothèque OpenPDF pour créer des documents structurés
 * contenant les statistiques de ventes, stock et alertes.
 */
public class RapportService {

    private DashboardService dashboardService;
    private StockService stockService;
    private VenteDao venteDao;

    private static final Font TITRE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, Color.DARK_GRAY);
    private static final Font SOUS_TITRE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.DARK_GRAY);
    private static final Font SECTION_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new Color(88, 86, 214));
    private static final Font NORMAL_FONT = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
    private static final Font ENTETE_TABLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
    private static final Font ALERTE_FONT = FontFactory.getFont(FontFactory.HELVETICA, 10, new Color(200, 50, 50));

    private static final Color COULEUR_ENTETE = new Color(88, 86, 214);
    private static final Color COULEUR_LIGNE_PAIRE = new Color(245, 245, 250);

    public RapportService() {
        this.dashboardService = new DashboardService();
        this.stockService = new StockService();
        this.venteDao = new VenteDao();
    }

    /**
     * Génère un rapport financier complet au format PDF.
     *
     * @param fichier le fichier de sortie
     * @throws IOException erreur d'écriture du fichier
     * @throws SQLException erreur technique lors de la récupération des données
     * @throws DocumentException erreur lors de la génération du PDF
     */
    public void genererRapport(File fichier) throws IOException, SQLException, DocumentException {
        Document document = new Document(PageSize.A4, 40, 40, 50, 50);

        try (FileOutputStream fos = new FileOutputStream(fichier)) {
            PdfWriter.getInstance(document, fos);
            document.open();

            ajouterEnTete(document);
            ajouterResume(document);
            ajouterEvolutionVentes(document);
            ajouterTopMedicaments(document);
            ajouterHistoriqueVentes(document);
            ajouterAlertesStock(document);
            ajouterAlertesPeremption(document);
            ajouterPiedDePage(document);

            document.close();
        }
    }

    /**
     * Ajoute l'en-tête du rapport avec le titre et la date.
     */
    private void ajouterEnTete(Document document) throws DocumentException {
        Paragraph titre = new Paragraph("Dauphine Pharmacie - Rapport Financier", TITRE_FONT);
        titre.setAlignment(Element.ALIGN_CENTER);
        document.add(titre);

        SimpleDateFormat formatDate = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        Paragraph date = new Paragraph("Généré le " + formatDate.format(new Date()), NORMAL_FONT);
        date.setAlignment(Element.ALIGN_CENTER);
        date.setSpacingAfter(20);
        document.add(date);

        ajouterSeparateur(document);
    }

    /**
     * Ajoute le résumé des indicateurs clés (KPI).
     */
    private void ajouterResume(Document document) throws DocumentException, SQLException {
        document.add(new Paragraph("Résumé", SOUS_TITRE_FONT));
        document.add(new Paragraph(" "));

        int nbMedicaments = dashboardService.compterMedicaments();
        double caJour = dashboardService.chiffreAffairesDuJour();
        List<Stock> stocksBas = stockService.listerStocksBas();
        List<Stock> peremptionProche = stockService.listerStocksPeremptionProche();

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingAfter(15);

        ajouterLigneResume(table, "Nombre de médicaments", String.valueOf(nbMedicaments));
        ajouterLigneResume(table, "Chiffre d'affaires du jour", FormatUtils.formaterMonnaie(caJour));
        ajouterLigneResume(table, "Alertes stock bas", String.valueOf(stocksBas.size()));
        ajouterLigneResume(table, "Alertes péremption proche", String.valueOf(peremptionProche.size()));

        document.add(table);
    }

    private void ajouterLigneResume(PdfPTable table, String label, String valeur) {
        PdfPCell cellLabel = new PdfPCell(new Phrase(label, NORMAL_FONT));
        cellLabel.setBorder(0);
        cellLabel.setPadding(5);

        PdfPCell cellValeur = new PdfPCell(new Phrase(valeur, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10)));
        cellValeur.setBorder(0);
        cellValeur.setPadding(5);
        cellValeur.setHorizontalAlignment(Element.ALIGN_RIGHT);

        table.addCell(cellLabel);
        table.addCell(cellValeur);
    }

    /**
     * Ajoute l'évolution du chiffre d'affaires sur 30 jours.
     */
    private void ajouterEvolutionVentes(Document document) throws DocumentException, SQLException {
        document.add(new Paragraph("Évolution du chiffre d'affaires (30 derniers jours)", SECTION_FONT));
        document.add(new Paragraph(" "));

        List<DashboardService.JourValeur> ca30j = dashboardService.chiffreAffairesDerniersJours(30);

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(60);
        table.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.setSpacingAfter(15);

        ajouterEnTeteTable(table, new String[]{"Date", "Montant"});

        double totalPeriode = 0.0;
        int ligne = 0;
        for (DashboardService.JourValeur dv : ca30j) {
            if (dv.getValeur() > 0) {
                PdfPCell cellDate = new PdfPCell(new Phrase(dv.getLibelle(), NORMAL_FONT));
                PdfPCell cellMontant = new PdfPCell(new Phrase(FormatUtils.formaterMonnaie(dv.getValeur()), NORMAL_FONT));
                cellMontant.setHorizontalAlignment(Element.ALIGN_RIGHT);

                if (ligne % 2 == 0) {
                    cellDate.setBackgroundColor(COULEUR_LIGNE_PAIRE);
                    cellMontant.setBackgroundColor(COULEUR_LIGNE_PAIRE);
                }
                cellDate.setPadding(4);
                cellMontant.setPadding(4);

                table.addCell(cellDate);
                table.addCell(cellMontant);
                ligne++;
            }
            totalPeriode += dv.getValeur();
        }

        // Ligne total
        PdfPCell cellTotalLabel = new PdfPCell(new Phrase("Total période", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10)));
        PdfPCell cellTotalValeur = new PdfPCell(new Phrase(FormatUtils.formaterMonnaie(totalPeriode), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10)));
        cellTotalLabel.setPadding(4);
        cellTotalValeur.setPadding(4);
        cellTotalValeur.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cellTotalLabel.setBackgroundColor(new Color(230, 230, 240));
        cellTotalValeur.setBackgroundColor(new Color(230, 230, 240));
        table.addCell(cellTotalLabel);
        table.addCell(cellTotalValeur);

        document.add(table);
    }

    /**
     * Ajoute le classement des médicaments les plus vendus.
     */
    private void ajouterTopMedicaments(Document document) throws DocumentException, SQLException {
        document.add(new Paragraph("Top 10 des médicaments les plus vendus", SECTION_FONT));
        document.add(new Paragraph(" "));

        List<DashboardService.NomValeur> topVentes = dashboardService.topMedicamentsVendus(10);

        if (topVentes.isEmpty()) {
            document.add(new Paragraph("Aucune vente enregistrée.", NORMAL_FONT));
            document.add(new Paragraph(" "));
            return;
        }

        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(80);
        table.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.setWidths(new float[]{1, 5, 2});
        table.setSpacingAfter(15);

        ajouterEnTeteTable(table, new String[]{"#", "Médicament", "Quantité vendue"});

        int rang = 1;
        for (DashboardService.NomValeur nv : topVentes) {
            Color bg = (rang % 2 == 0) ? COULEUR_LIGNE_PAIRE : Color.WHITE;

            ajouterCellule(table, String.valueOf(rang), bg, Element.ALIGN_CENTER);
            ajouterCellule(table, nv.getNom(), bg, Element.ALIGN_LEFT);
            ajouterCellule(table, String.valueOf((int) nv.getValeur()), bg, Element.ALIGN_RIGHT);

            rang++;
        }

        document.add(table);
    }

    /**
     * Ajoute l'historique des 20 dernières ventes.
     */
    private void ajouterHistoriqueVentes(Document document) throws DocumentException, SQLException {
        document.add(new Paragraph("Dernières ventes", SECTION_FONT));
        document.add(new Paragraph(" "));

        List<Vente> ventes = venteDao.listerTous();
        int limite = Math.min(ventes.size(), 20);

        if (ventes.isEmpty()) {
            document.add(new Paragraph("Aucune vente enregistrée.", NORMAL_FONT));
            document.add(new Paragraph(" "));
            return;
        }

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1, 3, 2, 2});
        table.setSpacingAfter(15);

        ajouterEnTeteTable(table, new String[]{"ID", "Date/Heure", "Montant", "Ordonnance"});

        SimpleDateFormat formatDate = new SimpleDateFormat("dd/MM/yyyy HH:mm");

        for (int i = 0; i < limite; i++) {
            Vente vente = ventes.get(i);
            Color bg = (i % 2 == 0) ? COULEUR_LIGNE_PAIRE : Color.WHITE;

            ajouterCellule(table, String.valueOf(vente.getId()), bg, Element.ALIGN_CENTER);
            ajouterCellule(table, formatDate.format(vente.getDateHeure()), bg, Element.ALIGN_LEFT);
            ajouterCellule(table, FormatUtils.formaterMonnaie(vente.getMontantTotal()), bg, Element.ALIGN_RIGHT);
            ajouterCellule(table, vente.isSurOrdonnance() ? "Oui" : "Non", bg, Element.ALIGN_CENTER);
        }

        document.add(table);
    }

    /**
     * Ajoute la section des alertes de stock bas.
     */
    private void ajouterAlertesStock(Document document) throws DocumentException, SQLException {
        document.add(new Paragraph("Alertes - Stock bas", SECTION_FONT));
        document.add(new Paragraph(" "));

        List<Stock> stocksBas = stockService.listerStocksBas();

        if (stocksBas.isEmpty()) {
            document.add(new Paragraph("Aucune alerte de stock bas.", NORMAL_FONT));
            document.add(new Paragraph(" "));
            return;
        }

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{4, 2, 2, 2});
        table.setSpacingAfter(15);

        ajouterEnTeteTable(table, new String[]{"Médicament", "Quantité", "Seuil min.", "Écart"});

        for (int i = 0; i < stocksBas.size(); i++) {
            Stock stock = stocksBas.get(i);
            Color bg = (i % 2 == 0) ? COULEUR_LIGNE_PAIRE : Color.WHITE;
            String nomMed = stock.getMedicament() != null ? stock.getMedicament().getNomCommercial() : "Inconnu";
            int ecart = stock.getQuantite() - stock.getSeuilMinimum();

            ajouterCellule(table, nomMed, bg, Element.ALIGN_LEFT);
            ajouterCellule(table, String.valueOf(stock.getQuantite()), bg, Element.ALIGN_RIGHT);
            ajouterCellule(table, String.valueOf(stock.getSeuilMinimum()), bg, Element.ALIGN_RIGHT);

            PdfPCell cellEcart = new PdfPCell(new Phrase(String.valueOf(ecart), ALERTE_FONT));
            cellEcart.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cellEcart.setBackgroundColor(bg);
            cellEcart.setPadding(4);
            table.addCell(cellEcart);
        }

        document.add(table);
    }

    /**
     * Ajoute la section des alertes de péremption proche.
     */
    private void ajouterAlertesPeremption(Document document) throws DocumentException, SQLException {
        document.add(new Paragraph("Alertes - Péremption proche (< 3 mois)", SECTION_FONT));
        document.add(new Paragraph(" "));

        List<Stock> peremptionProche = stockService.listerStocksPeremptionProche();

        if (peremptionProche.isEmpty()) {
            document.add(new Paragraph("Aucune alerte de péremption.", NORMAL_FONT));
            document.add(new Paragraph(" "));
            return;
        }

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{4, 2, 3, 2});
        table.setSpacingAfter(15);

        ajouterEnTeteTable(table, new String[]{"Médicament", "Quantité", "Date de péremption", "Jours restants"});

        SimpleDateFormat formatDate = new SimpleDateFormat("dd/MM/yyyy");
        long maintenant = new Date().getTime();

        for (int i = 0; i < peremptionProche.size(); i++) {
            Stock stock = peremptionProche.get(i);
            Color bg = (i % 2 == 0) ? COULEUR_LIGNE_PAIRE : Color.WHITE;
            String nomMed = stock.getMedicament() != null ? stock.getMedicament().getNomCommercial() : "Inconnu";
            long diffJours = (stock.getDatePeremption().getTime() - maintenant) / (24L * 60L * 60L * 1000L);

            ajouterCellule(table, nomMed, bg, Element.ALIGN_LEFT);
            ajouterCellule(table, String.valueOf(stock.getQuantite()), bg, Element.ALIGN_RIGHT);
            ajouterCellule(table, formatDate.format(stock.getDatePeremption()), bg, Element.ALIGN_CENTER);

            Font joursFont = diffJours < 0 ? ALERTE_FONT : NORMAL_FONT;
            PdfPCell cellJours = new PdfPCell(new Phrase(String.valueOf(diffJours), joursFont));
            cellJours.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cellJours.setBackgroundColor(bg);
            cellJours.setPadding(4);
            table.addCell(cellJours);
        }

        document.add(table);
    }

    /**
     * Ajoute le pied de page du rapport.
     */
    private void ajouterPiedDePage(Document document) throws DocumentException {
        ajouterSeparateur(document);

        Paragraph footer = new Paragraph(
                "Dauphine Pharmacie - Rapport confidentiel",
                FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, Color.GRAY));
        footer.setAlignment(Element.ALIGN_CENTER);
        document.add(footer);
    }

    // ========== Méthodes utilitaires ==========

    private void ajouterSeparateur(Document document) throws DocumentException {
        Paragraph sep = new Paragraph(" ");
        sep.setSpacingAfter(10);
        document.add(sep);
    }

    private void ajouterEnTeteTable(PdfPTable table, String[] colonnes) {
        for (String colonne : colonnes) {
            PdfPCell cell = new PdfPCell(new Phrase(colonne, ENTETE_TABLE_FONT));
            cell.setBackgroundColor(COULEUR_ENTETE);
            cell.setPadding(6);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }
    }

    private void ajouterCellule(PdfPTable table, String texte, Color bg, int alignement) {
        PdfPCell cell = new PdfPCell(new Phrase(texte, NORMAL_FONT));
        cell.setBackgroundColor(bg);
        cell.setPadding(4);
        cell.setHorizontalAlignment(alignement);
        table.addCell(cell);
    }
}
