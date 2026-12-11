import {
  CONNECTOR_LABELS,
  CONNECTOR_TYPES,
  type AvailabilityFilter,
  type ConnectorType,
  type StationFilters,
} from '../api/stations'

interface Props {
  filters: StationFilters
  onChange: (filters: StationFilters) => void
}

export function StationFiltersBar({ filters, onChange }: Props) {
  const hasFilters = filters.city !== '' || filters.connectorType !== '' || filters.availability !== 'any'

  return (
    <form className="filters" role="search" onSubmit={(event) => event.preventDefault()}>
      <label className="field">
        <span>City</span>
        <input
          type="search"
          placeholder="e.g. Istanbul"
          value={filters.city}
          onChange={(event) => onChange({ ...filters, city: event.target.value })}
        />
      </label>

      <label className="field">
        <span>Connector</span>
        <select
          value={filters.connectorType}
          onChange={(event) => onChange({ ...filters, connectorType: event.target.value as ConnectorType | '' })}
        >
          <option value="">All connectors</option>
          {CONNECTOR_TYPES.map((type) => (
            <option key={type} value={type}>
              {CONNECTOR_LABELS[type]}
            </option>
          ))}
        </select>
      </label>

      <label className="field">
        <span>Availability</span>
        <select
          value={filters.availability}
          onChange={(event) => onChange({ ...filters, availability: event.target.value as AvailabilityFilter })}
        >
          <option value="any">Any</option>
          <option value="yes">Available now</option>
          <option value="no">Fully booked</option>
        </select>
      </label>

      <button
        type="button"
        className="reset"
        disabled={!hasFilters}
        onClick={() => onChange({ city: '', connectorType: '', availability: 'any' })}
      >
        Clear filters
      </button>
    </form>
  )
}
