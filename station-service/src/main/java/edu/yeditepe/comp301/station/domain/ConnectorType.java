package edu.yeditepe.comp301.station.domain;

/**
 * Physical connector standard of a charging point.
 */
public enum ConnectorType {
    /** AC charging, IEC 62196 Type 2 (Mennekes). */
    TYPE2,
    /** DC fast charging, Combined Charging System (CCS2). */
    CCS,
    /** DC fast charging, CHAdeMO. */
    CHADEMO
}
