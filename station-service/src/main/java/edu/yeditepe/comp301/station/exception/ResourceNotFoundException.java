package edu.yeditepe.comp301.station.exception;

/**
 * Thrown when a station or charging point with the requested id does not exist. Mapped to HTTP 404.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resourceName, Long id) {
        super(resourceName + " with id " + id + " was not found");
    }

    public static ResourceNotFoundException station(Long id) {
        return new ResourceNotFoundException("Station", id);
    }

    public static ResourceNotFoundException chargingPoint(Long id) {
        return new ResourceNotFoundException("Charging point", id);
    }
}
