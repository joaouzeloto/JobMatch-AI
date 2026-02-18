import { useState } from 'react';
import { jobService } from '../services/api';

/**
 * Componente de importação de vaga por URL.
 * Cola a URL de um anúncio (LinkedIn, Gupy, etc.) e preenche o formulário automaticamente.
 *
 * Props:
 *  onImported(data) — chamado com ImportedJobDTO quando a importação termina com sucesso
 */
function JobUrlImporter({ onImported }) {
  const [url, setUrl]         = useState('');
  const [loading, setLoading] = useState(false);
  const [status, setStatus]   = useState(null); // { type: 'success'|'error', msg }

  async function handleImport() {
    if (!url.trim()) return;

    // Validação básica de URL
    try {
      new URL(url.trim());
    } catch {
      setStatus({ type: 'error', msg: 'URL inválida. Certifique-se de incluir https://' });
      return;
    }

    setLoading(true);
    setStatus(null);

    try {
      const res = await jobService.importFromUrl(url.trim());
      onImported(res.data);
      setStatus({ type: 'success', msg: 'Dados importados! Revise e ajuste os campos antes de salvar.' });
    } catch (err) {
      const msg = err?.response?.data?.message || 'Não foi possível importar a vaga. Tente copiar e colar manualmente.';
      setStatus({ type: 'error', msg });
    } finally {
      setLoading(false);
    }
  }

  function handleKeyDown(e) {
    if (e.key === 'Enter') {
      e.preventDefault();
      handleImport();
    }
  }

  return (
    <div style={{
      border: '1.5px dashed var(--border)',
      borderRadius: 'var(--r-md)',
      padding: '20px 24px',
      background: 'var(--bg-elevated)',
      marginBottom: 24,
    }}>
      {/* Header */}
      <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 14 }}>
        <span style={{ fontSize: 22 }}>🔗</span>
        <div>
          <div style={{ fontWeight: 600, fontSize: 14, color: 'var(--text-primary)' }}>
            Importar vaga por URL
          </div>
          <div style={{ fontSize: 12, color: 'var(--text-muted)', marginTop: 2 }}>
            Cole o link do LinkedIn, Gupy, Catho, InfoJobs e preencheremos os campos com IA
          </div>
        </div>
      </div>

      {/* Input + botão */}
      <div style={{ display: 'flex', gap: 8 }}>
        <input
          type="url"
          value={url}
          onChange={e => setUrl(e.target.value)}
          onKeyDown={handleKeyDown}
          disabled={loading}
          placeholder="https://linkedin.com/jobs/view/..."
          style={{
            flex: 1,
            padding: '10px 14px',
            borderRadius: 'var(--r-sm)',
            border: '1px solid var(--border)',
            background: 'var(--bg-card)',
            color: 'var(--text-primary)',
            fontSize: 13,
            outline: 'none',
            opacity: loading ? 0.6 : 1,
          }}
          onFocus={e => (e.target.style.borderColor = 'var(--accent)')}
          onBlur={e  => (e.target.style.borderColor = 'var(--border)')}
        />

        <button
          type="button"
          onClick={handleImport}
          disabled={loading || !url.trim()}
          style={{
            padding: '10px 20px',
            borderRadius: 'var(--r-sm)',
            border: 'none',
            background: loading || !url.trim() ? 'var(--bg-card)' : 'var(--accent)',
            color: loading || !url.trim() ? 'var(--text-muted)' : '#fff',
            fontSize: 13,
            fontWeight: 600,
            cursor: loading || !url.trim() ? 'not-allowed' : 'pointer',
            display: 'flex',
            alignItems: 'center',
            gap: 7,
            whiteSpace: 'nowrap',
            transition: 'background 0.15s',
            flexShrink: 0,
          }}
        >
          {loading ? (
            <>
              <span className="loading-spinner" style={{ width: 14, height: 14, borderWidth: 2 }} />
              Importando…
            </>
          ) : (
            '⚡ Importar'
          )}
        </button>
      </div>

      {/* Feedback */}
      {status && (
        <div style={{
          marginTop: 12,
          padding: '9px 14px',
          borderRadius: 'var(--r-sm)',
          fontSize: 13,
          background: status.type === 'success'
            ? 'rgba(15,223,160,0.08)'
            : 'rgba(255,95,109,0.08)',
          border: `1px solid ${status.type === 'success'
            ? 'rgba(15,223,160,0.25)'
            : 'rgba(255,95,109,0.2)'}`,
          color: status.type === 'success' ? 'var(--success)' : '#FF9AA3',
        }}>
          {status.type === 'success' ? '✅' : '⚠'} {status.msg}
        </div>
      )}

      <p style={{ fontSize: 11, color: 'var(--text-muted)', marginTop: 10, marginBottom: 0 }}>
        Funciona com LinkedIn, Gupy, Catho e outros portais. Sites com login obrigatório não são suportados.
      </p>
    </div>
  );
}

export default JobUrlImporter;