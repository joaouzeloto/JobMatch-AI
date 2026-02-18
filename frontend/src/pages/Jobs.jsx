import { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { jobService } from '../services/api';

const MODEL_COLORS = {
  'Remoto':    { bg: 'rgba(15,223,160,0.1)', color: 'var(--success)', border: 'rgba(15,223,160,0.2)' },
  'Híbrido':   { bg: 'rgba(255,179,71,0.1)', color: 'var(--warning)', border: 'rgba(255,179,71,0.2)' },
  'Presencial':{ bg: 'rgba(94,140,255,0.1)', color: 'var(--accent-light)', border: 'rgba(94,140,255,0.2)' },
};

const LEVEL_COLORS = {
  'Júnior':      { bg: 'rgba(15,223,160,0.08)', color: '#5DFFC8' },
  'Pleno':       { bg: 'rgba(94,140,255,0.08)', color: 'var(--accent-light)' },
  'Sênior':      { bg: 'rgba(167,139,250,0.1)', color: '#C4B5FD' },
  'Especialista':{ bg: 'rgba(255,95,109,0.08)', color: '#FF9AA3' },
};

function JobCard({ job, onDelete, deleting }) {
  const modelStyle = MODEL_COLORS[job.workModel] || {};
  const levelStyle = LEVEL_COLORS[job.seniorityLevel] || {};

  return (
    <div className="job-card">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: 12 }}>
        <div style={{ flex: 1, minWidth: 0 }}>
          <div className="job-company-badge">🏢 {job.company}</div>
          <h3 className="job-title">{job.title}</h3>

          {/* Meta */}
          <div className="job-meta-grid">
            {job.location && (
              <span className="job-meta-item">
                📍 <span>{job.location}</span>
              </span>
            )}
            {job.workModel && (
              <span
                className="job-meta-item"
                style={{
                  background: modelStyle.bg,
                  color: modelStyle.color,
                  border: `1px solid ${modelStyle.border}`,
                  borderRadius: 99,
                  padding: '2px 8px',
                }}
              >
                {job.workModel === 'Remoto' ? '🌐' : job.workModel === 'Híbrido' ? '🔀' : '🏢'} {job.workModel}
              </span>
            )}
            {job.seniorityLevel && (
              <span
                className="job-meta-item"
                style={{
                  background: levelStyle.bg,
                  color: levelStyle.color,
                  borderRadius: 99,
                  padding: '2px 8px',
                }}
              >
                📊 {job.seniorityLevel}
              </span>
            )}
            {job.salary && (
              <span className="job-meta-item">
                💰 {job.salary}
              </span>
            )}
          </div>

          {job.description && (
            <p className="job-description-preview" style={{ marginTop: 10 }}>
              {job.description}
            </p>
          )}

          <div style={{ display: 'flex', alignItems: 'center', gap: 12, marginTop: 14 }}>
            {job.sourceUrl && (
              <a
                href={job.sourceUrl}
                target="_blank"
                rel="noopener noreferrer"
                style={{ fontSize: 12, color: 'var(--accent)', textDecoration: 'none' }}
              >
                🔗 Ver vaga original
              </a>
            )}
            <Link to="/analysis" className="btn btn-success btn-sm">
              Analisar vaga
            </Link>
          </div>
        </div>

        {/* Delete + Edit */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: 8, flexShrink: 0 }}>
          <Link to={`/jobs/${job.id}/edit`} className="btn btn-secondary btn-sm">
            Editar
          </Link>
          <button
            className="btn btn-danger btn-sm"
            onClick={() => onDelete(job.id, job.title)}
            disabled={deleting === job.id}
          >
            {deleting === job.id ? '…' : 'Excluir'}
          </button>
        </div>
      </div>
    </div>
  );
}

function Jobs() {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [deletingId, setDeletingId] = useState(null);
  const [toast, setToast] = useState(null);

  useEffect(() => { loadJobs(); }, []);

  function showToast(msg, type = 'success') {
    setToast({ msg, type });
    setTimeout(() => setToast(null), 3500);
  }

  async function loadJobs() {
    try {
      setLoading(true);
      const res = await jobService.getAll();
      setJobs(res.data);
      setError(null);
    } catch {
      setError('Não foi possível carregar as vagas. Verifique se a API está rodando.');
    } finally {
      setLoading(false);
    }
  }

  async function handleDelete(id, title) {
    if (!window.confirm(`Excluir a vaga "${title}"?`)) return;
    setDeletingId(id);
    try {
      await jobService.delete(id);
      showToast('Vaga excluída com sucesso.');
      loadJobs();
    } catch {
      showToast('Erro ao excluir vaga.', 'error');
    } finally {
      setDeletingId(null);
    }
  }

  return (
    <>
      <div className="page-header">
        <div className="page-header-row">
          <div>
            <h1 className="page-title">Vagas</h1>
            <p className="page-subtitle">
              {jobs.length > 0
                ? `${jobs.length} vaga${jobs.length > 1 ? 's' : ''} cadastrada${jobs.length > 1 ? 's' : ''}`
                : 'Gerencie as vagas de interesse'}
            </p>
          </div>
          <div className="page-actions">
            <Link to="/jobs/create" className="btn btn-primary">
              + Nova Vaga
            </Link>
          </div>
        </div>
      </div>

      <div className="page-body">
        {error && (
          <div className="alert alert-error">
            <span>⚠</span> {error}
          </div>
        )}

        {loading ? (
          <div className="loading-state">
            <div className="loading-spinner" />
            <span className="loading-text">Carregando vagas…</span>
          </div>
        ) : jobs.length === 0 ? (
          <div className="empty-state">
            <div className="empty-icon">💼</div>
            <div className="empty-title">Nenhuma vaga cadastrada</div>
            <p className="empty-text">
              Adicione vagas de interesse para começar a analisar sua compatibilidade.
            </p>
            <Link to="/jobs/create" className="btn btn-primary mt-4">
              Adicionar Vaga
            </Link>
          </div>
        ) : (
          <div style={{ display: 'grid', gap: 16 }}>
            {jobs.map(job => (
              <JobCard
                key={job.id}
                job={job}
                onDelete={handleDelete}
                deleting={deletingId}
              />
            ))}
          </div>
        )}
      </div>

      {toast && (
        <div className="toast-container">
          <div className={`toast ${toast.type}`}>
            <span className="toast-icon">{toast.type === 'success' ? '✅' : '❌'}</span>
            <span className="toast-msg">{toast.msg}</span>
          </div>
        </div>
      )}
    </>
  );
}

export default Jobs;