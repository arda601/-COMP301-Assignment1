import { CONNECTOR_LABELS, type StationSummary } from '../api/stations'

const priceFormat = new Intl.NumberFormat('en-US', { style: 'currency', currency: 'TRY', currencyDisplay: 'narrowSymbol' })
const powerFormat = new Intl.NumberFormat('en-US', { maximumFractionDigits: 1 })

export function StationCard({ station }: { station: StationSummary }) {
  const hasAvailable = station.availablePoints > 0

  return (
    <article className="station-card">
      <header className="station-card__header">
        <div>
          <h2>{station.name}</h2>
          <p className="station-card__address">
            {station.city} · {station.address}
          </p>
        </div>
        <span className={`availability ${hasAvailable ? 'availability--open' : 'availability--full'}`}>
          {station.availablePoints} / {station.totalPoints} available
        </span>
      </header>

      <ul className="connectors" aria-label="Connector types">
        {station.connectorTypes.map((type) => (
          <li key={type}>{CONNECTOR_LABELS[type]}</li>
        ))}
      </ul>

      <dl className="station-card__facts">
        <div>
          <dt>Max power</dt>
          <dd>{station.maxPowerKw != null ? `${powerFormat.format(station.maxPowerKw)} kW` : '–'}</dd>
        </div>
        <div>
          <dt>From</dt>
          <dd>{station.minPricePerKwh != null ? `${priceFormat.format(station.minPricePerKwh)} / kWh` : '–'}</dd>
        </div>
      </dl>
    </article>
  )
}
