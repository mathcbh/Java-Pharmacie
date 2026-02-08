package com.pharmacie.controller.service;

import com.pharmacie.exception.DroitsInsuffisantsException;
import com.pharmacie.model.Stock;

import java.sql.SQLException;
import java.util.List;

/**
 * Interface pour le service de gestion du stock.
 */
public interface IStockService {

    boolean creerStock(Stock stock) throws SQLException, DroitsInsuffisantsException;

    boolean modifierStock(Stock stock) throws SQLException, DroitsInsuffisantsException;

    boolean supprimerStock(Integer id) throws SQLException, DroitsInsuffisantsException;

    List<Stock> listerStock() throws SQLException;

    Stock trouverStockParId(Integer id) throws SQLException;

    List<Stock> listerStocksBas() throws SQLException;

    List<Stock> listerStocksPeremptionProche() throws SQLException;

    void decrementerStock(Integer stockId, int quantite) throws SQLException;

    void incrementerStock(Integer stockId, int quantite) throws SQLException;

    int getQuantiteTotaleDisponible(Integer medicamentId) throws SQLException;

    List<Stock> listerStocksNonPerimes(Integer medicamentId) throws SQLException;

    boolean decrementerStockFIFO(Integer medicamentId, int quantite) throws SQLException;

    boolean isEnAlerte(Integer medicamentId) throws SQLException;

    List<Stock> listerStocksParMedicament(Integer medicamentId) throws SQLException;
}
