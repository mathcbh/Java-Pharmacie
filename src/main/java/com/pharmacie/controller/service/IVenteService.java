package com.pharmacie.controller.service;

import com.pharmacie.controller.service.dto.LigneVenteDto;
import com.pharmacie.controller.service.dto.VenteResultat;
import com.pharmacie.exception.AuthentificationException;
import com.pharmacie.exception.MedicamentPerimeException;
import com.pharmacie.exception.OrdonnanceRequiseException;
import com.pharmacie.exception.StockInsuffisantException;
import com.pharmacie.model.LigneVente;
import com.pharmacie.model.Vente;

import java.sql.SQLException;
import java.util.List;

/**
 * Interface pour le service de gestion des ventes.
 */
public interface IVenteService {

    void validerPanier(List<LigneVenteDto> lignes, boolean surOrdonnance)
            throws SQLException, StockInsuffisantException, MedicamentPerimeException, OrdonnanceRequiseException;

    VenteResultat creerVente(List<LigneVenteDto> lignes, boolean surOrdonnance)
            throws SQLException, StockInsuffisantException, MedicamentPerimeException,
                   OrdonnanceRequiseException, AuthentificationException;

    List<Vente> listerVentes() throws SQLException;

    Vente trouverVenteParId(Integer id) throws SQLException;

    List<LigneVente> listerLignesVente(Integer venteId) throws SQLException;
}
