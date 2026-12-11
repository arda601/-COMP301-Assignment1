package edu.yeditepe.comp301.station.domain;

import edu.yeditepe.comp301.station.exception.ChargingPointUnavailableException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;

/**
 * A single charging point (plug) that belongs to a {@link Station}.
 * <p>
 * The {@code version} column enables optimistic locking (decision D2): if two requests try to
 * reserve the same point at the same time, only the first commit succeeds and the second one
 * fails with an optimistic locking exception, which the API maps to HTTP 409.
 */
@Entity
@Table(name = "charging_point")
public class ChargingPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "station_id", nullable = false)
    private Station station;

    /** Human readable label shown on the device, unique within a station (e.g. "A1"). */
    @Column(nullable = false, length = 20)
    private String label;

    @Enumerated(EnumType.STRING)
    @Column(name = "connector_type", nullable = false, length = 20)
    private ConnectorType connectorType;

    @Column(name = "power_kw", nullable = false, precision = 6, scale = 2)
    private BigDecimal powerKw;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ChargingPointStatus status;

    /** Price per kWh in Turkish lira (TRY). */
    @Column(name = "price_per_kwh", nullable = false, precision = 8, scale = 2)
    private BigDecimal pricePerKwh;

    @Version
    @Column(nullable = false)
    private Long version;

    protected ChargingPoint() {
        // Required by JPA
    }

    public ChargingPoint(String label, ConnectorType connectorType, BigDecimal powerKw,
                         ChargingPointStatus status, BigDecimal pricePerKwh) {
        this.label = label;
        this.connectorType = connectorType;
        this.powerKw = powerKw;
        this.status = status;
        this.pricePerKwh = pricePerKwh;
    }

    /**
     * Marks this point as reserved.
     *
     * @throws ChargingPointUnavailableException if the point is not {@link ChargingPointStatus#AVAILABLE}
     */
    public void reserve() {
        if (!status.isReservable()) {
            throw new ChargingPointUnavailableException(id, status);
        }
        this.status = ChargingPointStatus.RESERVED;
    }

    void setStation(Station station) {
        this.station = station;
    }

    public Long getId() {
        return id;
    }

    public Station getStation() {
        return station;
    }

    public String getLabel() {
        return label;
    }

    public ConnectorType getConnectorType() {
        return connectorType;
    }

    public BigDecimal getPowerKw() {
        return powerKw;
    }

    public ChargingPointStatus getStatus() {
        return status;
    }

    public BigDecimal getPricePerKwh() {
        return pricePerKwh;
    }

    public Long getVersion() {
        return version;
    }
}
