import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import Topbar from '../components/Topbar.jsx';
import { createOffer, getLookups, getOffer, updateOffer } from '../services/api.js';

const emptyForm = { organisationId: '', profile: '', description: '', intake: '1', gradeEnabled: false, minimumGrade: '', domainIds: [], specialisationIds: [] };
function CheckList({ title, help, items, selected, onChange }) {
  const toggle = id => onChange(selected.includes(id) ? selected.filter(x => x !== id) : [...selected, id]);
  return <section className="form-section"><div className="section-title-row"><div><h3>{title}</h3><p className="muted">{help}</p></div><div className="mini-actions"><button type="button" onClick={() => onChange(items.map(x => x.id))}>Select all</button><button type="button" onClick={() => onChange([])}>Clear</button></div></div>
    <div className="checkbox-grid">{items.map(item => <label className="check-option" key={item.id}><input type="checkbox" checked={selected.includes(item.id)} onChange={() => toggle(item.id)}/><span>{item.label}</span></label>)}</div>
    <p className="selection-hint">{selected.length ? `${selected.length} selected` : 'None selected · open to all'}</p>
  </section>;
}
export default function OfferFormPage() {
  const { id } = useParams();
  const editing = Boolean(id);
  const navigate = useNavigate();
  const [lookups, setLookups] = useState({ organisations: [], domains: [], specialisations: [] });
  const [form, setForm] = useState(emptyForm);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  useEffect(() => {
    (async () => {
      try {
        const lists = await getLookups(); setLookups(lists);
        if (editing) {
          const offer = await getOffer(id);
          setForm({ organisationId: String(offer.organisationId), profile: offer.profile, description: offer.description || '', intake: String(offer.intake), gradeEnabled: offer.minimumGrade != null, minimumGrade: offer.minimumGrade == null ? '' : String(offer.minimumGrade), domainIds: offer.domains.map(x => x.id), specialisationIds: offer.specialisations.map(x => x.id) });
        }
      } catch (e) { setError(e.message); }
      finally { setLoading(false); }
    })();
  }, [id, editing]);
  const set = (key, value) => setForm(current => ({ ...current, [key]: value }));
  const validate = () => {
    const errors = {};
    if (!form.organisationId) errors.organisationId = 'Choose an organisation.';
    if (!form.profile.trim()) errors.profile = 'Enter a profile or job title.';
    if (!/^\d+$/.test(form.intake) || Number(form.intake) < 1 || Number(form.intake) > 1000) errors.intake = 'Enter a whole number from 1 to 1000.';
    if (form.gradeEnabled && (form.minimumGrade === '' || !Number.isFinite(Number(form.minimumGrade)) || Number(form.minimumGrade) < 0 || Number(form.minimumGrade) > 10 || !/^\d+(\.\d{1,2})?$/.test(form.minimumGrade))) errors.minimumGrade = 'Enter a grade from 0 to 10 with at most 2 decimal places.';
    setFieldErrors(errors); return Object.keys(errors).length === 0;
  };
  const submit = async event => {
    event.preventDefault(); setError('');
    if (!validate()) return;
    const payload = { organisationId: Number(form.organisationId), profile: form.profile.trim(), description: form.description.trim() || null, intake: Number(form.intake), minimumGrade: form.gradeEnabled ? Number(form.minimumGrade) : null, domainIds: form.domainIds, specialisationIds: form.specialisationIds };
    setSaving(true);
    try { editing ? await updateOffer(id, payload) : await createOffer(payload); navigate('/offers', { replace: true }); }
    catch (e) { setError(e.message); setFieldErrors(e.fieldErrors || {}); }
    finally { setSaving(false); }
  };
  if (loading) return <><Topbar/><div className="center-state"><div className="spinner"/><p>Loading form…</p></div></>;
  return <><Topbar/><main className="page-shell form-shell">
    <div className="breadcrumb"><Link to="/offers">Placement offers</Link><span>/</span><span>{editing ? 'Edit offer' : 'New offer'}</span></div>
    <div className="page-heading compact-heading"><div><p className="eyebrow">OFFER MANAGEMENT</p><h1>{editing ? 'Edit placement offer' : 'Create placement offer'}</h1><p className="muted">Enter the role details and define who can apply.</p></div></div>
    {error && <div className="alert error">{error}</div>}
    <form className="offer-form" onSubmit={submit} noValidate>
      <section className="form-section"><h3>Offer details</h3><p className="muted">Basic information about the organisation and role.</p>
        <div className="form-grid"><label className="field full"><span>Organisation <b>*</b></span><select value={form.organisationId} onChange={e => set('organisationId', e.target.value)}><option value="">Select an organisation</option>{lookups.organisations.map(x => <option key={x.id} value={x.id}>{x.label}</option>)}</select>{(fieldErrors.organisationId || fieldErrors['organisationId']) && <small className="field-error">{fieldErrors.organisationId}</small>}</label>
          <label className="field full"><span>Profile / Job title <b>*</b></span><input maxLength="160" value={form.profile} onChange={e => set('profile', e.target.value)} placeholder="e.g. Software Engineer"/>{fieldErrors.profile && <small className="field-error">{fieldErrors.profile}</small>}</label>
          <label className="field full"><span>Description</span><textarea rows="3" maxLength="2000" value={form.description} onChange={e => set('description', e.target.value)} placeholder="Briefly describe the role, skills, or work area."/></label>
          <label className="field"><span>Maximum intake <b>*</b></span><input type="number" min="1" max="1000" step="1" value={form.intake} onChange={e => set('intake', e.target.value)}/>{fieldErrors.intake && <small className="field-error">{fieldErrors.intake}</small>}</label>
        </div>
      </section>
      <CheckList title="Eligible domains" help="Choose one or more programmes. Leave empty to make this offer available to all domains." items={lookups.domains} selected={form.domainIds} onChange={value => set('domainIds', value)}/>
      <CheckList title="Eligible specialisations" help="Choose one or more specialisations. Leave empty to make this offer available to all specialisations." items={lookups.specialisations} selected={form.specialisationIds} onChange={value => set('specialisationIds', value)}/>
      <section className="form-section"><h3>Minimum grade</h3><p className="muted">Set a minimum grade only when the organisation specifies one.</p>
        <label className="toggle-row"><input type="checkbox" checked={form.gradeEnabled} onChange={e => { set('gradeEnabled', e.target.checked); if (!e.target.checked) set('minimumGrade', ''); }}/><span><strong>Apply a minimum grade requirement</strong><small>Leave disabled when there is no minimum grade criteria.</small></span></label>
        {form.gradeEnabled && <label className="field grade-field"><span>Minimum grade (0–10) <b>*</b></span><input type="number" min="0" max="10" step="0.01" value={form.minimumGrade} onChange={e => set('minimumGrade', e.target.value)} placeholder="e.g. 7.50"/>{fieldErrors.minimumGrade && <small className="field-error">{fieldErrors.minimumGrade}</small>}</label>}
      </section>
      <div className="form-footer"><Link className="button button-secondary" to="/offers">Cancel</Link><button className="button button-primary" type="submit" disabled={saving}>{saving ? 'Saving…' : editing ? 'Save changes' : 'Publish offer'}</button></div>
    </form>
  </main></>;
}
