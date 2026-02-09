package com.pharmacie.controller.service;

import com.pharmacie.controller.service.dto.LigneCommandeDto;
import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Commande;
import com.pharmacie.model.Fournisseur;
import com.pharmacie.model.LigneCommande;
import com.pharmacie.model.Medicament;
import com.pharmacie.model.StatutCommande;
import com.pharmacie.model.Stock;
import com.pharmacie.model.dao.CommandeDao;
import com.pharmacie.model.dao.FournisseurDao;
import com.pharmacie.model.dao.LigneCommandeDao;
import com.pharmacie.model.dao.MedicamentDao;
import com.pharmacie.model.dao.StockDao;
import org.junit.Test;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests unitaires pour CommandeService.
 */
public class CommandeServiceTest extends BaseServiceTest {

    private CommandeService service;
    private CommandeDao commandeDao;
    private FournisseurDao fournisseurDao;
    private MedicamentDao medicamentDao;
    private LigneCommandeDao ligneCommandeDao;
    private StockDao stockDao;

    @Override
    public void setUp() throws Exception {
        super.setUp();
        service = new CommandeService();
        commandeDao = new CommandeDao();
        fournisseurDao = new FournisseurDao();
        medicamentDao = new MedicamentDao();
        ligneCommandeDao = new LigneCommandeDao();
        stockDao = new StockDao();
    }

    // ==================== Tests créer commande ====================

    @Test
    public void testCreerCommande_Pharmacien() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Fournisseur fournisseur = creerFournisseurEnBase("PharmaCorp", "contact", "adresse");
        Commande commande = creerCommande(fournisseur);

        boolean resultat = service.creerCommande(commande);

        assertTrue("Le pharmacien doit pouvoir créer une commande", resultat);
        assertNotNull(commande.getId());
    }

    @Test(expected = DroitsInsuffisantsException.class)
    public void testCreerCommande_Preparateur() throws SQLException, DroitsInsuffisantsException {
        connecterPreparateur();
        Fournisseur fournisseur = creerFournisseurEnBase("PharmaCorp", "contact", "adresse");
        Commande commande = creerCommande(fournisseur);

        service.creerCommande(commande);
    }

    @Test(expected = DroitsInsuffisantsException.class)
    public void testCreerCommande_NonConnecte() throws SQLException, DroitsInsuffisantsException {
        Fournisseur fournisseur = creerFournisseurEnBase("PharmaCorp", "contact", "adresse");
        Commande commande = creerCommande(fournisseur);

        service.creerCommande(commande);
    }

    // ==================== Tests ligne commande ====================

    @Test
    public void testCreerLigneCommande_Pharmacien() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Commande commande = creerCommandeEnBase();
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        LigneCommande ligne = creerLigneCommande(commande, medicament, 100, 2.50);

        boolean resultat = service.creerLigneCommande(ligne);

        assertTrue(resultat);
        assertNotNull(ligne.getId());
    }

    @Test(expected = DroitsInsuffisantsException.class)
    public void testCreerLigneCommande_Preparateur() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Commande commande = creerCommandeEnBase();
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        LigneCommande ligne = creerLigneCommande(commande, medicament, 100, 2.50);

        deconnecter();
        connecterPreparateur();
        service.creerLigneCommande(ligne);
    }

    @Test
    public void testModifierLigneCommande_Pharmacien() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Commande commande = creerCommandeEnBase();
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        LigneCommande ligne = creerLigneCommande(commande, medicament, 100, 2.50);
        ligneCommandeDao.creer(ligne);

        ligne.setQuantite(150);
        boolean resultat = service.modifierLigneCommande(ligne);

        assertTrue(resultat);
        LigneCommande mis_a_jour = ligneCommandeDao.trouverParId(ligne.getId());
        assertEquals(150, mis_a_jour.getQuantite());
    }

    @Test
    public void testSupprimerLigneCommande_Pharmacien() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Commande commande = creerCommandeEnBase();
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");
        LigneCommande ligne = creerLigneCommande(commande, medicament, 100, 2.50);
        ligneCommandeDao.creer(ligne);

        boolean resultat = service.supprimerLigneCommande(ligne.getId());

        assertTrue(resultat);
        assertNull(ligneCommandeDao.trouverParId(ligne.getId()));
    }

    // ==================== Tests réceptionner commande ====================

    @Test
    public void testReceptionnerCommande_Success() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Commande commande = creerCommandeEnBase();
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");

        List<LigneCommandeDto> lignes = new ArrayList<LigneCommandeDto>();
        lignes.add(new LigneCommandeDto(medicament.getId(), 100, 2.50, dateDansMois(12), 20));

        service.receptionnerCommande(commande.getId(), lignes);

        // Vérifier le statut de la commande
        Commande mis_a_jour = commandeDao.trouverParId(commande.getId());
        assertEquals(StatutCommande.RECUE.name(), mis_a_jour.getStatut());
        assertNotNull(mis_a_jour.getDateReception());

        // Vérifier que le stock a été créé
        int quantiteStock = stockDao.getQuantiteTotaleDisponible(medicament.getId());
        assertEquals(100, quantiteStock);
    }

    @Test(expected = DroitsInsuffisantsException.class)
    public void testReceptionnerCommande_Preparateur() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Commande commande = creerCommandeEnBase();
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");

        deconnecter();
        connecterPreparateur();

        List<LigneCommandeDto> lignes = new ArrayList<LigneCommandeDto>();
        lignes.add(new LigneCommandeDto(medicament.getId(), 100, 2.50, dateDansMois(12)));

        service.receptionnerCommande(commande.getId(), lignes);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testReceptionnerCommande_DejaRecue() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Commande commande = creerCommandeEnBase();
        commande.setStatut(StatutCommande.RECUE.name());
        commande.setDateReception(new Date());
        commandeDao.modifier(commande);

        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");

        List<LigneCommandeDto> lignes = new ArrayList<LigneCommandeDto>();
        lignes.add(new LigneCommandeDto(medicament.getId(), 100, 2.50, dateDansMois(12)));

        service.receptionnerCommande(commande.getId(), lignes);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testReceptionnerCommande_Annulee() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Commande commande = creerCommandeEnBase();
        commande.setStatut(StatutCommande.ANNULEE.name());
        commandeDao.modifier(commande);

        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");

        List<LigneCommandeDto> lignes = new ArrayList<LigneCommandeDto>();
        lignes.add(new LigneCommandeDto(medicament.getId(), 100, 2.50, dateDansMois(12)));

        service.receptionnerCommande(commande.getId(), lignes);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testReceptionnerCommande_LignesVides() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Commande commande = creerCommandeEnBase();

        service.receptionnerCommande(commande.getId(), new ArrayList<LigneCommandeDto>());
    }

    @Test
    public void testReceptionnerCommande_IncrementeStockExistant() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Commande commande = creerCommandeEnBase();
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol");

        // Créer un stock existant avec la même date de péremption
        Date datePeremption = dateDansMois(12);
        Stock stockExistant = new Stock();
        stockExistant.setMedicament(medicament);
        stockExistant.setQuantite(50);
        stockExistant.setSeuilMinimum(20);
        stockExistant.setDatePeremption(datePeremption);
        stockDao.creer(stockExistant);

        List<LigneCommandeDto> lignes = new ArrayList<LigneCommandeDto>();
        lignes.add(new LigneCommandeDto(medicament.getId(), 100, 2.50, datePeremption, 20));

        service.receptionnerCommande(commande.getId(), lignes);

        // Vérifier que le stock a été incrémenté (50 + 100 = 150)
        int quantiteStock = stockDao.getQuantiteTotaleDisponible(medicament.getId());
        assertEquals(150, quantiteStock);
    }

    // ==================== Tests lister commandes ====================

    @Test
    public void testListerCommandes() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        creerCommandeEnBase();
        creerCommandeEnBase();

        List<Commande> commandes = service.listerCommandes();

        assertEquals(2, commandes.size());
    }

    @Test
    public void testListerLignesCommande() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Commande commande = creerCommandeEnBase();
        Medicament m1 = creerMedicamentEnBase("Doliprane", "Paracétamol");
        Medicament m2 = creerMedicamentEnBase("Ibuprofène", "Ibuprofène");

        ligneCommandeDao.creer(creerLigneCommande(commande, m1, 100, 2.50));
        ligneCommandeDao.creer(creerLigneCommande(commande, m2, 50, 3.00));

        List<LigneCommande> lignes = service.listerLignesCommande(commande.getId());

        assertEquals(2, lignes.size());
    }

    // ==================== Tests modifier/supprimer commande ====================

    @Test
    public void testModifierCommande_Pharmacien() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Commande commande = creerCommandeEnBase();

        commande.setStatut(StatutCommande.ANNULEE.name());
        boolean resultat = service.modifierCommande(commande);

        assertTrue(resultat);
        Commande mis_a_jour = commandeDao.trouverParId(commande.getId());
        assertEquals(StatutCommande.ANNULEE.name(), mis_a_jour.getStatut());
    }

    @Test
    public void testSupprimerCommande_Pharmacien() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Commande commande = creerCommandeEnBase();

        boolean resultat = service.supprimerCommande(commande.getId());

        assertTrue(resultat);
        assertNull(commandeDao.trouverParId(commande.getId()));
    }

    @Test(expected = DroitsInsuffisantsException.class)
    public void testSupprimerCommande_Preparateur() throws SQLException, DroitsInsuffisantsException {
        connecterPharmacien();
        Commande commande = creerCommandeEnBase();

        deconnecter();
        connecterPreparateur();
        service.supprimerCommande(commande.getId());
    }

    // ==================== Méthodes utilitaires ====================

    private Fournisseur creerFournisseurEnBase(String nom, String contact, String adresse) throws SQLException {
        Fournisseur f = new Fournisseur();
        f.setNom(nom);
        f.setContact(contact);
        f.setAdresse(adresse);
        fournisseurDao.creer(f);
        return f;
    }

    private Commande creerCommande(Fournisseur fournisseur) {
        Commande c = new Commande();
        c.setFournisseur(fournisseur);
        c.setDateCommande(new Date());
        c.setStatut(StatutCommande.EN_COURS.name());
        return c;
    }

    private Commande creerCommandeEnBase() throws SQLException {
        Fournisseur fournisseur = creerFournisseurEnBase("PharmaCorp", "contact", "adresse");
        Commande commande = creerCommande(fournisseur);
        commandeDao.creer(commande);
        return commande;
    }

    private Medicament creerMedicamentEnBase(String nom, String principeActif) throws SQLException {
        Medicament m = new Medicament();
        m.setNomCommercial(nom);
        m.setPrincipeActif(principeActif);
        m.setFormeGalenique("Comprimé");
        m.setDosage("1000mg");
        m.setPrixPublic(3.50);
        m.setNecessiteOrdonnance(false);
        medicamentDao.creer(m);
        return m;
    }

    private LigneCommande creerLigneCommande(Commande commande, Medicament medicament, int quantite, double prixAchat) {
        LigneCommande lc = new LigneCommande();
        lc.setCommande(commande);
        lc.setMedicament(medicament);
        lc.setQuantite(quantite);
        lc.setPrixAchat(prixAchat);
        return lc;
    }

    private Date dateDansMois(int mois) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, mois);
        return cal.getTime();
    }
}
