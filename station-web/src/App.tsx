import { useState } from 'react'
import type { StationFilters } from './api/stations'
import { StationCard } from './components/StationCard'
import { StationFiltersBar } from './components/StationFiltersBar'
import { useStations } from './hooks/useStations'

const INITIAL_FILTERS: StationFilters = { city: '', connectorType: '', availability: 'any' }

function App() {
  const [filters, setFilters] = useState<StationFilters>(INITIAL_FILTERS)
  const [reloadKey, setReloadKey] = useState(0)
  const state = useStations(filters, reloadKey)

  return (
    <div className="page">
      <header className="page__header">
        <h1>Charging stations</h1>
        <p>Find a station by city, connector type and availability.</p>
      </header>

      <StationFiltersBar filters={filters} onChange={setFilters} />

      <section aria-live="polite" aria-busy={state.status === 'loading'}>
        {state.status === 'error' && (
          <div className="notice notice--error" role="alert">
            <p>Could not load stations: {state.message}</p>
            <button type="button" onClick={() => setReloadKey((key) => key + 1)}>
              Try again
            </button>
          </div>
        )}

        {state.status !== 'error' && (
          <p className="result-count">
            {state.status === 'loading'
              ? 'Loading stations…'
              : `${state.stations.length} station${state.stations.length === 1 ? '' : 's'} found`}
          </p>
        )}

        {state.status === 'success' && state.stations.length === 0 && (
          <div className="notice">No stations match these filters.</div>
        )}

        <div className={`station-grid ${state.status === 'loading' ? 'station-grid--loading' : ''}`}>
          {state.stations.map((station) => (
            <StationCard key={station.id} station={station} />
          ))}
        </div>
      </section>
    </div>
  )
}

export default App
