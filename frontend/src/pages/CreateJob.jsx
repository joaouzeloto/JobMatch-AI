import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { jobService } from '../services/api';
import JobUrlImporter from '../components/JobUrlImporter';

function CreateJob() {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [toast, setToast] = useState(null);

  const [form, setForm] = useState({
    title: '',
    company: '',
    location: '',
    description: '',
    requirements: '',
    salary: '',
    workModel: 'Remoto',
    seniorityLevel: 'Júnior',
    sourceUrl: '',
  });

  function showToast(msg, type = 'error') {
    setToast({ msg, type });
    setTimeout(() => setToast(null), 4000);
  }

  const handleChange = e => setForm({ ...form, [e.target.name]: e.target.value });

  /** Chamado pelo JobUrlImporter quando a importação termina com sucesso */
  function handleImported(data) {
    setForm(prev => ({
      ...prev,
      title:          data.title          || prev.title,
      company:        data.company        || prev.company,
      location:       data.location       || prev.location,
      description:    data.description    || prev.description,
      requirements:   data.requirements   || prev.requirements,
      salary:         data.salary         || prev.salary,
      workModel:      data.workModel      || prev.workModel,
      seniorityLevel: data.seniorityLevel || prev.seniorityLevel,
      sourceUrl:      data.sourceUrl      || prev.sourceUrl,
    }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setLoading(true);
    try {
      await jobService.create(form);
      showToast('Vaga cadastrada com sucesso!', 'success');
      setTimeout(() => navigate('/jobs'), 1200);
    } catch (err) {
      const msg = err?.response?.data?.message || 'Verifique os dados e tente novamente.';
      showToast(msg);
    } finally {
      setLoading(false);
    }
  }

  const WORK_MODELS = ['Remoto', 'Híbrido', 'Presencial'];
  const SENIORITY   = ['Júnior', 'Pleno', 'Sênior', 'Especialista'];

  return (
    <>
      <div className="page-header">
        <div className="page-header-row">
          <div>
            <h1 className="page-title">Cadastrar Vaga</h1>
            <p className="page-subtitle">Adicione uma vaga de interesse para análise</p>
          </div>
          <div className="page-actions">
            <button className="btn btn-ghost" onClick={() => navigate('/jobs')} disabled={loading}>
              ← Voltar
            </button>
          </div>
        </div>
      </div>

      <div className="page-body">
        {/* Importar por URL — fica acima do formulário */}
        <JobUrlImporter onImported={handleImported} />

        <form onSubmit={handleSubmit}>

          {/* Identificação da Vaga */}
          <div className="card mb-6">
            <div className="form-section-title" style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
              <span>🏢</span> Identificação da Vaga
            </div>

            <div className="form-group">
              <label className="form-label">
                Título da vaga <span className="required">*</span>
              </label>
              <input
                type="text"
                name="title"
                className="form-input"
                value={form.title}
                onChange={handleChange}
                placeholder="Ex: Desenvolvedor Full Stack Sênior"
                required
              />
            </div>

            <div className="form-grid-2">
              <div className="form-group">
                <label className="form-label">
                  Empresa <span className="required">*</span>
                </label>
                <input
                  type="text"
                  name="company"
                  className="form-input"
                  value={form.company}
                  onChange={handleChange}
                  placeholder="Nome da empresa"
                  required
                />
              </div>
              <div className="form-group">
                <label className="form-label">
                  Localização <span className="required">*</span>
                </label>
                <input
                  type="text"
                  name="location"
                  className="form-input"
                  value={form.location}
                  onChange={handleChange}
                  placeholder="São Paulo, SP / Brasil"
                  required
                />
              </div>
            </div>

            {/* Work Model Pills */}
            <div className="form-group">
              <label className="form-label">Modelo de trabalho</label>
              <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
                {WORK_MODELS.map(model => {
                  const active = form.workModel === model;
                  const colors = {
                    'Remoto':     { active: '#0FDFA0', bg: 'rgba(15,223,160,0.12)', border: 'rgba(15,223,160,0.3)' },
                    'Híbrido':    { active: '#FFB347', bg: 'rgba(255,179,71,0.12)',  border: 'rgba(255,179,71,0.3)' },
                    'Presencial': { active: '#5E8CFF', bg: 'rgba(94,140,255,0.12)',  border: 'rgba(94,140,255,0.3)' },
                  };
                  const c = colors[model];
                  return (
                    <button
                      key={model}
                      type="button"
                      onClick={() => setForm({ ...form, workModel: model })}
                      style={{
                        padding: '8px 18px',
                        borderRadius: 99,
                        border: active ? `1px solid ${c.border}` : '1px solid var(--border)',
                        background: active ? c.bg : 'var(--bg-elevated)',
                        color: active ? c.active : 'var(--text-secondary)',
                        fontSize: 13,
                        fontWeight: 600,
                        cursor: 'pointer',
                        transition: 'all 0.15s',
                      }}
                    >
                      {model === 'Remoto' ? '🌐' : model === 'Híbrido' ? '🔀' : '🏢'} {model}
                    </button>
                  );
                })}
              </div>
            </div>

            {/* Seniority Pills */}
            <div className="form-group">
              <label className="form-label">Nível de senioridade</label>
              <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
                {SENIORITY.map(level => {
                  const active = form.seniorityLevel === level;
                  return (
                    <button
                      key={level}
                      type="button"
                      onClick={() => setForm({ ...form, seniorityLevel: level })}
                      style={{
                        padding: '8px 18px',
                        borderRadius: 99,
                        border: active ? '1px solid rgba(94,140,255,0.4)' : '1px solid var(--border)',
                        background: active ? 'var(--accent-dim)' : 'var(--bg-elevated)',
                        color: active ? 'var(--accent-light)' : 'var(--text-secondary)',
                        fontSize: 13,
                        fontWeight: 600,
                        cursor: 'pointer',
                        transition: 'all 0.15s',
                      }}
                    >
                      {level}
                    </button>
                  );
                })}
              </div>
            </div>

            <div className="form-group" style={{ marginBottom: 0 }}>
              <label className="form-label">Faixa salarial</label>
              <input
                type="text"
                name="salary"
                className="form-input"
                value={form.salary}
                onChange={handleChange}
                placeholder="Ex: R$ 5.000 – R$ 9.000 / mês"
              />
            </div>
          </div>

          {/* Descrição */}
          <div className="card mb-6">
            <div className="form-section-title" style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
              <span>📄</span> Descrição da Vaga
            </div>

            <div className="form-group">
              <label className="form-label">
                Descrição completa <span className="required">*</span>
              </label>
              <textarea
                name="description"
                className="form-textarea"
                value={form.description}
                onChange={handleChange}
                style={{ minHeight: 160 }}
                placeholder="Cole aqui a descrição completa da vaga. Quanto mais detalhada, melhor a análise de compatibilidade..."
                required
              />
              <span className="form-hint">
                Dica: Cole o texto diretamente do anúncio da vaga para melhores resultados.
              </span>
            </div>

            <div className="form-group" style={{ marginBottom: 0 }}>
              <label className="form-label">
                Requisitos técnicos <span className="required">*</span>
              </label>
              <textarea
                name="requirements"
                className="form-textarea"
                value={form.requirements}
                onChange={handleChange}
                style={{ minHeight: 120 }}
                placeholder="Liste as tecnologias, ferramentas e experiências exigidas..."
                required
              />
            </div>
          </div>

          {/* URL */}
          <div className="card mb-6">
            <div className="form-section-title" style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
              <span>🔗</span> Referência
            </div>
            <div className="form-group" style={{ marginBottom: 0 }}>
              <label className="form-label">URL da vaga original</label>
              <input
                type="url"
                name="sourceUrl"
                className="form-input"
                value={form.sourceUrl}
                onChange={handleChange}
                placeholder="https://linkedin.com/jobs/..."
              />
              <span className="form-hint">Opcional — para referência futura</span>
            </div>
          </div>

          {/* Actions */}
          <div style={{ display: 'flex', gap: 12 }}>
            <button type="submit" className="btn btn-primary btn-lg" disabled={loading}>
              {loading ? (
                <>
                  <span className="loading-spinner" style={{ width: 16, height: 16, borderWidth: 2 }} />
                  Salvando…
                </>
              ) : 'Salvar Vaga'}
            </button>
            <button
              type="button"
              className="btn btn-ghost btn-lg"
              onClick={() => navigate('/jobs')}
              disabled={loading}
            >
              Cancelar
            </button>
          </div>
        </form>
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

export default CreateJob;