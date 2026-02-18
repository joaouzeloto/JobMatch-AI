import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { profileService, jobService, analysisService } from '../services/api';

/* ─── Score Ring (SVG) ─── */
function ScoreRing({ value = 0, size = 90, label, color }) {
  const r = (size - 10) / 2;
  const circ = 2 * Math.PI * r;
  const dash = (value / 100) * circ;
  const ringColor = color ||
    (value >= 70 ? 'var(--success)' : value >= 50 ? 'var(--warning)' : 'var(--danger)');

  return (
    <div className="score-ring-wrap">
      <svg width={size} height={size} viewBox={`0 0 ${size} ${size}`} style={{ overflow: 'visible' }}>
        {/* Track */}
        <circle
          cx={size / 2} cy={size / 2} r={r}
          fill="none" stroke="var(--bg-elevated)" strokeWidth={6}
        />
        {/* Progress */}
        <circle
          cx={size / 2} cy={size / 2} r={r}
          fill="none"
          stroke={ringColor}
          strokeWidth={6}
          strokeLinecap="round"
          strokeDasharray={`${dash} ${circ}`}
          strokeDashoffset={0}
          transform={`rotate(-90 ${size / 2} ${size / 2})`}
          style={{
            filter: `drop-shadow(0 0 6px ${ringColor}60)`,
            transition: 'stroke-dasharray 0.6s ease',
          }}
        />
        {/* Value */}
        <text
          x={size / 2} y={size / 2 + 1}
          textAnchor="middle" dominantBaseline="middle"
          fill="var(--text-primary)"
          fontSize={size > 80 ? 18 : 14}
          fontWeight="700"
          fontFamily="var(--font-display)"
        >
          {value}%
        </text>
      </svg>
      {label && <span className="score-ring-label">{label}</span>}
    </div>
  );
}

/* ─── Compat Badge ─── */
function CompatBadge({ level }) {
  const config = {
    Alta:  { cls: 'compat-high',   dot: 'var(--success)', text: '● Alta compatibilidade' },
    Média: { cls: 'compat-medium', dot: 'var(--warning)', text: '● Média compatibilidade' },
    Baixa: { cls: 'compat-low',    dot: 'var(--danger)',  text: '● Baixa compatibilidade' },
  };
  const c = config[level] || config['Baixa'];
  return <span className={`compat-badge ${c.cls}`}>{c.text}</span>;
}

/* ─── Result Card ─── */
function ResultCard({ result, onGeneratePDF, generating }) {
  return (
    <div className="analysis-result-card">
      {/* Header */}
      <div style={{ display: 'flex', alignItems: 'flex-start', justifyContent: 'space-between', gap: 16, marginBottom: 24 }}>
        <div>
          <h3
            style={{
              fontFamily: 'var(--font-display)',
              fontSize: 18,
              fontWeight: 700,
              color: 'var(--text-primary)',
              letterSpacing: '-0.4px',
              marginBottom: 6,
            }}
          >
            {result.jobTitle}
          </h3>
          <div style={{ fontSize: 13, color: 'var(--text-secondary)', marginBottom: 10 }}>
            🏢 {result.company}
          </div>
          <CompatBadge level={result.compatibilityLevel} />
        </div>

        <button
          className="btn btn-success"
          onClick={() => onGeneratePDF(result.id)}
          disabled={generating}
        >
          {generating ? (
            <>
              <span
                className="loading-spinner"
                style={{ width: 14, height: 14, borderWidth: 2, borderTopColor: 'var(--success)' }}
              />
              Gerando…
            </>
          ) : '📄 Exportar PDF'}
        </button>
      </div>

      <hr className="divider" style={{ margin: '0 0 20px' }} />

      {/* Score Rings */}
      <div className="scores-row" style={{ marginBottom: 24 }}>
        <ScoreRing value={result.overallScore}    label="Geral"     size={96} />
        <ScoreRing value={result.technicalScore}  label="Técnico"   size={80} color="var(--accent)" />
        <ScoreRing value={result.softSkillsScore} label="Soft Skills" size={80} color="#A78BFA" />
      </div>

      {/* Matched Skills */}
      {result.matchedSkills?.length > 0 && (
        <div style={{ marginBottom: 16 }}>
          <div
            style={{
              fontSize: 11.5,
              fontWeight: 600,
              textTransform: 'uppercase',
              letterSpacing: '0.7px',
              color: 'var(--text-muted)',
              marginBottom: 8,
            }}
          >
            ✅ Compatíveis ({result.matchedSkills.length})
          </div>
          <div className="tags-container">
            {result.matchedSkills.map((s, i) => (
              <span key={i} className="tag tag-success">{s}</span>
            ))}
          </div>
        </div>
      )}

      {/* Missing Skills */}
      {result.missingSkills?.length > 0 && (
        <div>
          <div
            style={{
              fontSize: 11.5,
              fontWeight: 600,
              textTransform: 'uppercase',
              letterSpacing: '0.7px',
              color: 'var(--text-muted)',
              marginBottom: 8,
            }}
          >
            ⚠️ Lacunas identificadas ({result.missingSkills.length})
          </div>
          <div className="tags-container">
            {result.missingSkills.map((s, i) => (
              <span key={i} className="tag tag-danger">{s}</span>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}

/* ─── Main Component ─── */
function Analysis() {
  const [profiles, setProfiles] = useState([]);
  const [jobs, setJobs]         = useState([]);
  const [selectedProfile, setSelectedProfile] = useState('');
  const [selectedJob, setSelectedJob]         = useState('');
  const [analyzing, setAnalyzing]   = useState(false);
  const [generating, setGenerating] = useState(false);
  const [result, setResult]         = useState(null);
  const [history, setHistory]       = useState([]);
  const [toast, setToast]           = useState(null);

  useEffect(() => {
    Promise.all([profileService.getAll(), jobService.getAll()]).then(([pr, jr]) => {
      setProfiles(pr.data);
      setJobs(jr.data);
      if (pr.data.length) setSelectedProfile(pr.data[0].id);
      if (jr.data.length) setSelectedJob(jr.data[0].id);
    }).catch(() => {});
  }, []);

  useEffect(() => {
    if (selectedProfile) loadHistory(selectedProfile);
  }, [selectedProfile]);

  function showToast(msg, type = 'success') {
    setToast({ msg, type });
    setTimeout(() => setToast(null), 3800);
  }

  async function loadHistory(profileId) {
    try {
      const res = await analysisService.getHistory(profileId);
      setHistory(res.data);
    } catch {}
  }

  async function handleAnalyze() {
    if (!selectedProfile || !selectedJob) {
      showToast('Selecione um perfil e uma vaga.', 'error');
      return;
    }
    setAnalyzing(true);
    setResult(null);
    try {
      const res = await analysisService.analyze(
        parseInt(selectedProfile), parseInt(selectedJob)
      );
      setResult(res.data);
      loadHistory(selectedProfile);
      showToast('Análise concluída com sucesso!');
    } catch {
      showToast('Erro ao realizar análise. Tente novamente.', 'error');
    } finally {
      setAnalyzing(false);
    }
  }

  async function handleGeneratePDF(matchResultId) {
    setGenerating(true);
    try {
      const res = await analysisService.generateResume(matchResultId);
      const url  = window.URL.createObjectURL(new Blob([res.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', `curriculo_jobmatch_${Date.now()}.pdf`);
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.URL.revokeObjectURL(url);
      showToast('Currículo exportado com sucesso!');
    } catch {
      showToast('Erro ao gerar PDF. Tente novamente.', 'error');
    } finally {
      setGenerating(false);
    }
  }

  const noProfiles = profiles.length === 0;
  const noJobs     = jobs.length === 0;

  return (
    <>
      <div className="page-header">
        <h1 className="page-title">Análise de Compatibilidade</h1>
        <p className="page-subtitle">Compare seu perfil com vagas e gere currículos otimizados</p>
      </div>

      <div className="page-body">
        {/* Empty states */}
        {noProfiles && (
          <div className="alert alert-error" style={{ marginBottom: 20 }}>
            <span>⚠</span>
            <span>
              Você ainda não tem nenhum perfil.{' '}
              <Link to="/profiles/create" style={{ color: 'inherit', textDecoration: 'underline' }}>
                Criar perfil
              </Link>
            </span>
          </div>
        )}
        {!noProfiles && noJobs && (
          <div className="alert alert-error" style={{ marginBottom: 20 }}>
            <span>⚠</span>
            <span>
              Cadastre pelo menos uma vaga para fazer análises.{' '}
              <Link to="/jobs/create" style={{ color: 'inherit', textDecoration: 'underline' }}>
                Adicionar vaga
              </Link>
            </span>
          </div>
        )}

        {/* Analysis Form */}
        <div className="card mb-6">
          <div className="card-header">
            <div>
              <div className="card-title">Nova análise</div>
              <div className="card-subtitle">Selecione o perfil e a vaga para comparar</div>
            </div>
          </div>

          <div className="form-grid-2" style={{ marginBottom: 20 }}>
            <div className="form-group" style={{ marginBottom: 0 }}>
              <label className="form-label">Perfil profissional</label>
              <select
                className="form-select"
                value={selectedProfile}
                onChange={e => setSelectedProfile(e.target.value)}
                disabled={noProfiles}
              >
                {noProfiles
                  ? <option>Nenhum perfil cadastrado</option>
                  : profiles.map(p => (
                    <option key={p.id} value={p.id}>
                      {p.fullName}
                    </option>
                  ))
                }
              </select>
            </div>

            <div className="form-group" style={{ marginBottom: 0 }}>
              <label className="form-label">Vaga de interesse</label>
              <select
                className="form-select"
                value={selectedJob}
                onChange={e => setSelectedJob(e.target.value)}
                disabled={noJobs}
              >
                {noJobs
                  ? <option>Nenhuma vaga cadastrada</option>
                  : jobs.map(j => (
                    <option key={j.id} value={j.id}>
                      {j.title} — {j.company}
                    </option>
                  ))
                }
              </select>
            </div>
          </div>

          <button
            className="btn btn-primary btn-lg"
            onClick={handleAnalyze}
            disabled={analyzing || noProfiles || noJobs}
            style={{ minWidth: 200 }}
          >
            {analyzing ? (
              <>
                <span
                  className="loading-spinner"
                  style={{ width: 16, height: 16, borderWidth: 2 }}
                />
                Analisando…
              </>
            ) : '🎯 Analisar compatibilidade'}
          </button>
        </div>

        {/* Result */}
        {result && (
          <div style={{ marginBottom: 24, animation: 'fadeSlideUp 0.4s ease' }}>
            <div
              style={{
                fontSize: 11.5,
                fontWeight: 600,
                textTransform: 'uppercase',
                letterSpacing: '1px',
                color: 'var(--text-muted)',
                marginBottom: 12,
              }}
            >
              Resultado
            </div>
            <ResultCard result={result} onGeneratePDF={handleGeneratePDF} generating={generating} />
          </div>
        )}

        {/* History */}
        {history.length > 0 && (
          <div>
            <div
              style={{
                fontSize: 11.5,
                fontWeight: 600,
                textTransform: 'uppercase',
                letterSpacing: '1px',
                color: 'var(--text-muted)',
                marginBottom: 12,
              }}
            >
              Histórico — {history.length} análise{history.length > 1 ? 's' : ''}
            </div>
            <div style={{ display: 'grid', gap: 10 }}>
              {history.map(item => (
                <div key={item.id} className="history-item">
                  {/* Score mini ring */}
                  <ScoreRing value={item.overallScore} size={52} />

                  {/* Info */}
                  <div style={{ flex: 1, minWidth: 0 }}>
                    <div
                      style={{
                        fontFamily: 'var(--font-display)',
                        fontSize: 14,
                        fontWeight: 600,
                        color: 'var(--text-primary)',
                        marginBottom: 3,
                        letterSpacing: '-0.2px',
                      }}
                    >
                      {item.jobTitle}
                    </div>
                    <div style={{ fontSize: 12, color: 'var(--text-muted)', display: 'flex', gap: 12 }}>
                      <span>🏢 {item.company}</span>
                      <span>
                        {new Date(item.analyzedAt).toLocaleDateString('pt-BR', {
                          day: '2-digit', month: 'short', year: 'numeric'
                        })}
                      </span>
                    </div>
                    <div style={{ marginTop: 6 }}>
                      <CompatBadge level={item.compatibilityLevel} />
                    </div>
                  </div>

                  {/* PDF button */}
                  <button
                    className="btn btn-success btn-sm"
                    onClick={() => handleGeneratePDF(item.id)}
                    disabled={generating}
                    style={{ flexShrink: 0 }}
                  >
                    {generating ? '…' : '📄 PDF'}
                  </button>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Empty history */}
        {!noProfiles && history.length === 0 && !result && (
          <div className="empty-state">
            <div className="empty-icon">🎯</div>
            <div className="empty-title">Nenhuma análise realizada</div>
            <p className="empty-text">
              Selecione um perfil e uma vaga acima para gerar sua primeira análise de compatibilidade.
            </p>
          </div>
        )}
      </div>

      {toast && (
        <div className="toast-container">
          <div className={`toast ${toast.type}`}>
            <span className="toast-icon">
              {toast.type === 'success' ? '✅' : '❌'}
            </span>
            <span className="toast-msg">{toast.msg}</span>
          </div>
        </div>
      )}
    </>
  );
}

export default Analysis;
