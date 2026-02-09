package com.pharmacie.model.dao;

import com.pharmacie.model.Commande;
import com.pharmacie.model.Fournisseur;
import com.pharmacie.model.LigneCommande;
import com.pharmacie.model.Medicament;
import org.junit.Test;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests unitaires pour LigneCommandeDao.
 */
public class LigneCommandeDaoTest extends BaseDaoTest {

    private LigneCommandeDao ligneCommandeDao;
    private CommandeDao commandeDao;
    private FournisseurDao fournisseurDao;
    private MedicamentDao medicamentDao;

    @Override
    public void setUp() throws Exception {
        super.setUp();
        ligneCommandeDao = new LigneCommandeDao();
        commandeDao = new CommandeDao();
        fournisseurDao = new FournisseurDao();
        medicamentDao = new MedicamentDao();
    }

    // ==================== Tests CREATE ====================

    @Test
    public void testCreate_Success() throws SQLException {
        Commande commande = creerCommandeEnBase();
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50);
        LigneCommande ligne = creerLigneCommande(commande, medicament, 100, 2.50);

        boolean resultat = ligneCommandeDao.creer(ligne);

        assertTrue("Le create doit retourner true", resultat);
        assertNotNull("L'ID doit être généré", ligne.getId());
    }

    @Test
    public void testCreate_PlusieursLignes() throws SQLException {
        Commande commande = creerCommandeEnBase();
        Medicament m1 = creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50);
        Medicament m2 = creerMedicamentEnBase("Ibuprofène", "Ibuprofène", 4.20);

        ligneCommandeDao.creer(creerLigneCommande(commande, m1, 100, 2.50));
        ligneCommandeDao.creer(creerLigneCommande(commande, m2, 50, 3.00));

        List<LigneCommande> lignes = ligneCommandeDao.trouverParCommandeId(commande.getId());
        assertEquals("Doit avoir 2 lignes", 2, lignes.size());
    }

    // ==================== Tests READ ====================

    @Test
    public void testFindById_Existe() throws SQLException {
        Commande commande = creerCommandeEnBase();
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50);
        LigneCommande original = creerLigneCommande(commande, medicament, 100, 2.50);
        ligneCommandeDao.creer(original);

        LigneCommande trouve = ligneCommandeDao.trouverParId(original.getId());

        assertNotNull("La ligne de commande doit être trouvée", trouve);
        assertEquals(100, trouve.getQuantite());
        assertEquals(2.50, trouve.getPrixAchat(), 0.001);
        assertNotNull(trouve.getMedicament());
        assertEquals("Doliprane", trouve.getMedicament().getNomCommercial());
        assertNotNull(trouve.getCommande());
    }

    @Test
    public void testFindById_NExistePas() throws SQLException {
        LigneCommande trouve = ligneCommandeDao.trouverParId(999);

        assertNull("Doit retourner null si non trouvé", trouve);
    }

    @Test
    public void testFindByCommandeId() throws SQLException {
        Commande commande = creerCommandeEnBase();
        Medicament m1 = creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50);
        Medicament m2 = creerMedicamentEnBase("Aspirine", "Acide acétylsalicylique", 2.80);

        ligneCommandeDao.creer(creerLigneCommande(commande, m1, 100, 2.50));
        ligneCommandeDao.creer(creerLigneCommande(commande, m2, 200, 1.80));

        List<LigneCommande> lignes = ligneCommandeDao.trouverParCommandeId(commande.getId());

        assertEquals(2, lignes.size());
    }

    @Test
    public void testFindAll_ListeVide() throws SQLException {
        List<LigneCommande> toutes = ligneCommandeDao.listerTous();

        assertNotNull(toutes);
        assertTrue("La liste doit être vide", toutes.isEmpty());
    }

    @Test
    public void testFindAll_AvecDonnees() throws SQLException {
        Commande c1 = creerCommandeEnBase();
        Commande c2 = creerCommandeEnBase();
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50);

        ligneCommandeDao.creer(creerLigneCommande(c1, medicament, 100, 2.50));
        ligneCommandeDao.creer(creerLigneCommande(c2, medicament, 50, 2.50));

        List<LigneCommande> toutes = ligneCommandeDao.listerTous();

        assertEquals(2, toutes.size());
    }

    // ==================== Tests UPDATE ====================

    @Test
    public void testUpdate_Success() throws SQLException {
        Commande commande = creerCommandeEnBase();
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50);
        LigneCommande ligne = creerLigneCommande(commande, medicament, 100, 2.50);
        ligneCommandeDao.creer(ligne);

        ligne.setQuantite(150);
        ligne.setPrixAchat(2.30);
        boolean resultat = ligneCommandeDao.modifier(ligne);

        assertTrue("Le update doit retourner true", resultat);

        LigneCommande mis_a_jour = ligneCommandeDao.trouverParId(ligne.getId());
        assertEquals(150, mis_a_jour.getQuantite());
        assertEquals(2.30, mis_a_jour.getPrixAchat(), 0.001);
    }

    @Test
    public void testUpdate_IdInexistant() throws SQLException {
        Commande commande = creerCommandeEnBase();
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50);
        LigneCommande ligne = creerLigneCommande(commande, medicament, 100, 2.50);
        ligne.setId(999);

        boolean resultat = ligneCommandeDao.modifier(ligne);

        assertFalse("Le update doit retourner false si ID n'existe pas", resultat);
    }

    // ==================== Tests DELETE ====================

    @Test
    public void testDelete_Success() throws SQLException {
        Commande commande = creerCommandeEnBase();
        Medicament medicament = creerMedicamentEnBase("Doliprane", "Paracétamol", 3.50);
        LigneCommande ligne = creerLigneCommande(commande, medicament, 100, 2.50);
        ligneCommandeDao.creer(ligne);
        Integer id = ligne.getId();

        boolean resultat = ligneCommandeDao.supprimer(id);

        assertTrue("Le delete doit retourner true", resultat);
        assertNull("La ligne ne doit plus exister", ligneCommandeDao.trouverParId(id));
    }

    @Test
    public void testDelete_IdInexistant() throws SQLException {
        boolean resultat = ligneCommandeDao.supprimer(999);

        assertFalse("Le delete doit retourner false si ID n'existe pas", resultat);
    }

    // ==================== Méthodes utilitaires ====================

    private Commande creerCommandeEnBase() throws SQLException {
        Fournisseur f = new Fournisseur();
        f.setNom("PharmaCorp");
        f.setContact("contact");
        f.setAdresse("adresse");
        fournisseurDao.creer(f);

        Commande c = new Commande();
        c.setFournisseur(f);
        c.setDateCommande(new Date());
        c.setStatut(com.pharmacie.model.StatutCommande.EN_COURS.name());
        commandeDao.creer(c);
        return c;
    }

    private Medicament creerMedicamentEnBase(String nom, String principeActif, double prix) throws SQLException {
        Medicament m = new Medicament();
        m.setNomCommercial(nom);
        m.setPrincipeActif(principeActif);
        m.setFormeGalenique("Comprimé");
        m.setDosage("1000mg");
        m.setPrixPublic(prix);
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
}
