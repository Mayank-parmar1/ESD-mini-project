import React, { useEffect, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import Topbar from '../components/Topbar.jsx';
import { useAuth } from '../context/AuthContext.jsx';
import { deleteOffer, getOffers } from '../services/api.js';

function Chips({ items, empty }) {
  if (!items?.length) return <span className="soft-label">{empty}</span>;
  return (
    <div className="chip-list">
      {items.map(item => <span className="chip" key={item.id}>{item.label}</span>)}
    </div>
  );
}

function formatGrade(value) {
  if (value == null) return null;
  return Number(value).toFixed(2).replace(/0+$/, '').replace(/\.$/, '');
}

export default function OffersPage() {
  const [offers, setOffers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [query, setQuery] = useState('');
  const { isAdmin } = useAuth();
  const location = useLocation();

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      setOffers(await getOffers());
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const remove = async offer => {
    const confirmed = window.confirm(`Delete the ${offer.profile} offer from ${offer.organisation}?`);
    if (!confirmed) return;
    try {
      await deleteOffer(offer.id);
      setOffers(current => current.filter(item => item.id !== offer.id));
    } catch (requestError) {
      setError(requestError.message);
    }
  };

  const filtered = offers.filter(offer =>
    `${offer.organisation} ${offer.profile} ${offer.description || ''}`
      .toLowerCase()
      .includes(query.toLowerCase())
  );

  return (
    <>
      <Topbar />
      <main className="page-shell">
        <div className="page-heading">
          <div>
            <p className="eyebrow">OPPORTUNITIES</p>
            <h1>Placement offers</h1>
            <p className="muted">Browse opportunities and their eligibility requirements.</p>
          </div>
          {isAdmin && <Link to="/offers/new" className="button button-primary">＋ Add offer</Link>}
        </div>

        {location.state?.denied && (
          <div className="alert warning">
            Offer management is available to Outreach employees only. You can still view all placement offers.
          </div>
        )}
        {error && (
          <div className="alert error">
            {error} <button className="text-button" onClick={load}>Retry</button>
          </div>
        )}

        <section className="toolbar">
          <div className="searchbox">
            <span aria-hidden="true">⌕</span>
            <input
              value={query}
              onChange={event => setQuery(event.target.value)}
              placeholder="Search organisation or profile"
              aria-label="Search organisation or profile"
            />
          </div>
          <span className="count-label">{filtered.length} {filtered.length === 1 ? 'offer' : 'offers'}</span>
        </section>

        {loading ? (
          <div className="center-state"><div className="spinner" /><p>Loading placement offers…</p></div>
        ) : filtered.length === 0 ? (
          <div className="empty-state">
            <div className="empty-icon">⌕</div>
            <h3>{offers.length ? 'No matching offers' : 'No offers published yet'}</h3>
            <p className="muted">
              {offers.length
                ? 'Try another search term.'
                : isAdmin
                  ? 'Add the first placement opportunity to get started.'
                  : 'New opportunities will appear here when they are published.'}
            </p>
            {isAdmin && offers.length === 0 && (
              <Link to="/offers/new" className="button button-primary">Add first offer</Link>
            )}
          </div>
        ) : (
          <div className="table-wrap">
            <table className="offers-table">
              <thead>
                <tr>
                  <th>Organisation / Profile</th>
                  <th>Domains</th>
                  <th>Specialisations</th>
                  <th>Minimum grade</th>
                  <th>Intake</th>
                  {isAdmin && <th>Actions</th>}
                </tr>
              </thead>
              <tbody>
                {filtered.map(offer => (
                  <tr key={offer.id}>
                    <td>
                      <strong>{offer.organisation}</strong>
                      <span className="table-subtitle">{offer.profile}</span>
                      {offer.description && <span className="description-cell">{offer.description}</span>}
                    </td>
                    <td><Chips items={offer.domains} empty="All domains" /></td>
                    <td><Chips items={offer.specialisations} empty="All specialisations" /></td>
                    <td>
                      {offer.minimumGrade == null
                        ? <span className="soft-label">No minimum</span>
                        : <strong>{formatGrade(offer.minimumGrade)}</strong>}
                    </td>
                    <td><span className="intake-number">{offer.intake}</span></td>
                    {isAdmin && (
                      <td>
                        <div className="action-group">
                          <Link className="small-action" to={`/offers/${offer.id}/edit`}>Edit</Link>
                          <button className="small-action danger-text" onClick={() => remove(offer)}>Delete</button>
                        </div>
                      </td>
                    )}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        <p className="page-note">
          An empty domain or specialisation selection means the offer is open to all. A missing minimum grade means there is no grade restriction.
        </p>
      </main>
    </>
  );
}
