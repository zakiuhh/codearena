package com.codearena.model;

/**
 * Contract for domain models serializable to local text/CSV files (Chapter 13: Interfaces).
 */
public interface Exportable {

    String toCsvRow();

    String toFormattedReport();
}
