// Client for the public station API (GET /api/stations).

export type ConnectorType = 'TYPE2' | 'CCS' | 'CHADEMO'

export const CONNECTOR_TYPES: ConnectorType[] = ['TYPE2', 'CCS', 'CHADEMO']

export const CONNECTOR_LABELS: Record<ConnectorType, string> = {
  TYPE2: 'Type 2',
  CCS: 'CCS',
  CHADEMO: 'CHAdeMO',
}

export interface StationSummary {
  id: number
  name: string
  city: string
  address: string
  latitude: number
  longitude: number
  totalPoints: number
  availablePoints: number
  connectorTypes: ConnectorType[]
  maxPowerKw: number | null
  minPricePerKwh: number | null
}

/** 'any' = no filter, 'yes' = has an available point, 'no' = no available point. */
export type AvailabilityFilter = 'any' | 'yes' | 'no'

export interface StationFilters {
  city: string
  connectorType: ConnectorType | ''
  availability: AvailabilityFilter
}

/** RFC 7807 problem detail returned by the backend for every error. */
export interface ProblemDetail {
  type?: string
  title?: string
  status?: number
  detail?: string
}

export class ApiError extends Error {
  readonly status: number

  constructor(status: number, message: string) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

export function buildStationQuery(filters: StationFilters): string {
  const params = new URLSearchParams()
  const city = filters.city.trim()
  if (city) params.set('city', city)
  if (filters.connectorType) params.set('connectorType', filters.connectorType)
  if (filters.availability !== 'any') params.set('available', String(filters.availability === 'yes'))
  const query = params.toString()
  return query ? `?${query}` : ''
}

export async function fetchStations(filters: StationFilters, signal?: AbortSignal): Promise<StationSummary[]> {
  const response = await fetch(`/api/stations${buildStationQuery(filters)}`, {
    headers: { Accept: 'application/json' },
    signal,
  })

  if (!response.ok) {
    throw new ApiError(response.status, await readErrorMessage(response))
  }
  return (await response.json()) as StationSummary[]
}

async function readErrorMessage(response: Response): Promise<string> {
  const contentType = response.headers.get('Content-Type') ?? ''
  if (contentType.includes('json')) {
    try {
      const problem = (await response.json()) as ProblemDetail
      if (problem.detail || problem.title) {
        return problem.detail ?? problem.title ?? ''
      }
    } catch {
      // Fall through to the generic message below.
    }
  }
  return `Request failed with status ${response.status}`
}
