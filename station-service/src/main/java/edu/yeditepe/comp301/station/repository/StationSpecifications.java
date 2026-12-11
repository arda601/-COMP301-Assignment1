package edu.yeditepe.comp301.station.repository;

import edu.yeditepe.comp301.station.domain.ChargingPoint;
import edu.yeditepe.comp301.station.domain.ChargingPointStatus;
import edu.yeditepe.comp301.station.domain.ConnectorType;
import edu.yeditepe.comp301.station.domain.Station;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Builds the dynamic query behind {@code GET /api/stations}.
 */
public final class StationSpecifications {

    private StationSpecifications() {
    }

    /**
     * Combines the optional list filters. A {@code null} argument means "do not filter on this".
     *
     * @param city          matches the station city, case-insensitively
     * @param connectorType keeps stations that have at least one point with this connector type
     * @param available     {@code true}: keeps stations with at least one AVAILABLE point
     *                      (of the given connector type, if one is given);
     *                      {@code false}: keeps stations with no such AVAILABLE point
     */
    public static Specification<Station> matching(String city, ConnectorType connectorType, Boolean available) {
        return (root, query, cb) -> {
            Objects.requireNonNull(query, "This specification is only meant for select queries");
            List<Predicate> predicates = new ArrayList<>();

            if (city != null && !city.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.<String>get("city")), city.trim().toLowerCase(Locale.ROOT)));
            }
            if (connectorType != null) {
                predicates.add(cb.exists(pointSubquery(root, query, cb, connectorType, false)));
            }
            if (available != null) {
                Predicate hasAvailablePoint = cb.exists(pointSubquery(root, query, cb, connectorType, true));
                predicates.add(available ? hasAvailablePoint : cb.not(hasAvailablePoint));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static Subquery<Long> pointSubquery(Root<Station> station, CriteriaQuery<?> query, CriteriaBuilder cb,
                                                ConnectorType connectorType, boolean onlyAvailable) {
        Subquery<Long> subquery = query.subquery(Long.class);
        Root<ChargingPoint> point = subquery.from(ChargingPoint.class);

        List<Predicate> conditions = new ArrayList<>();
        conditions.add(cb.equal(point.get("station"), station));
        if (connectorType != null) {
            conditions.add(cb.equal(point.get("connectorType"), connectorType));
        }
        if (onlyAvailable) {
            conditions.add(cb.equal(point.get("status"), ChargingPointStatus.AVAILABLE));
        }
        return subquery.select(point.<Long>get("id")).where(conditions.toArray(Predicate[]::new));
    }
}
