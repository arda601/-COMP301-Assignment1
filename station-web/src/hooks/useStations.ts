import { useEffect, useState } from 'react'
import { buildStationQuery, fetchStations, type StationFilters, type StationSummary } from '../api/stations'

export type StationsState =
  | { status: 'loading'; stations: StationSummary[] }
  | { status: 'success'; stations: StationSummary[] }
  | { status: 'error'; stations: StationSummary[]; message: string }

interface Result {
  requestKey: string
  stations: StationSummary[]
  error?: string
}

const CITY_DEBOUNCE_MS = 300

/** Loads the station list whenever the filters change. Typing in the city box is debounced. */
export function useStations(filters: StationFilters, reloadKey: number): StationsState {
  const [city, setCity] = useState(filters.city)
  const [result, setResult] = useState<Result | null>(null)

  useEffect(() => {
    const timer = window.setTimeout(() => setCity(filters.city), CITY_DEBOUNCE_MS)
    return () => window.clearTimeout(timer)
  }, [filters.city])

  const { connectorType, availability } = filters
  const requestKey = `${buildStationQuery({ city, connectorType, availability })}#${reloadKey}`

  useEffect(() => {
    const controller = new AbortController()

    fetchStations({ city, connectorType, availability }, controller.signal)
      .then((stations) => setResult({ requestKey, stations }))
      .catch((error: unknown) => {
        if (controller.signal.aborted) return
        const message = error instanceof Error ? error.message : 'Unknown error'
        setResult((previous) => ({ requestKey, stations: previous?.stations ?? [], error: message }))
      })

    return () => controller.abort()
  }, [requestKey, city, connectorType, availability])

  // While a new request is running, keep showing the previous list (dimmed by the UI).
  const stations = result?.stations ?? []
  if (result === null || result.requestKey !== requestKey) {
    return { status: 'loading', stations }
  }
  if (result.error !== undefined) {
    return { status: 'error', stations, message: result.error }
  }
  return { status: 'success', stations }
}
