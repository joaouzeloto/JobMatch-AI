import { useState, useRef } from 'react';
import { resumeService } from '../services/api';

/**
 * Componente de upload de currículo PDF.
 * Chama o back-end para extrair dados via Gemini e repassa ao pai via onParsed().
 *
 * Props:
 *  onParsed(data) — chamado com o ParsedResumeDTO quando o parse termina com sucesso
 */
function ResumeUploader({ onParsed }) {
  const [parsing, setParsing]   = useState(false);
  const [fileName, setFileName] = useState(null);
  const [error, setError]       = useState(null);
  const [usage, setUsage]       = useState(null); // { usedToday, dailyLimit }
  const inputRef = useRef(null);

  async function handleFile(e) {
    const file = e.target.files?.[0];
    if (!file) return;

    if (file.type !== 'application/pdf') {
      setError('Apenas arquivos PDF são aceitos.');
      return;
    }

    if (file.size > 10 * 1024 * 1024) {
      setError('O arquivo deve ter no máximo 10 MB.');
      return;
    }

    setFileName(file.name);
    setError(null);
    setParsing(true);

    try {
      const res = await resumeService.parse(file);
      const data = res.data;

      setUsage({ usedToday: data.requestsUsedToday, dailyLimit: data.dailyLimit });
      onParsed(data);
    } catch (err) {
      const msg = err?.response?.data?.message || 'Erro ao analisar o currículo. Tente novamente.';
      setError(msg);
      setFileName(null);
    } finally {
      setParsing(false);
      // Limpa o input para permitir re-upload do mesmo arquivo
      if (inputRef.current) inputRef.current.value = '';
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
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 12 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
          <span style={{ fontSize: 22 }}>📄</span>
          <div>
            <div style={{ fontWeight: 600, fontSize: 14, color: 'var(--text-primary)' }}>
              Preencher a partir do currículo
            </div>
            <div style={{ fontSize: 12, color: 'var(--text-muted)', marginTop: 2 }}>
              Envie seu PDF e preencheremos os campos automaticamente com IA
            </div>
          </div>
        </div>

        {usage && (
          <div style={{ fontSize: 11, color: 'var(--text-muted)', textAlign: 'right', flexShrink: 0 }}>
            {usage.usedToday}/{usage.dailyLimit} usos hoje
          </div>
        )}
      </div>

      {/* Upload area */}
      <div
        onClick={() => !parsing && inputRef.current?.click()}
        style={{
          display: 'flex',
          alignItems: 'center',
          gap: 12,
          padding: '12px 16px',
          borderRadius: 'var(--r-sm)',
          border: '1px solid var(--border)',
          background: 'var(--bg-card)',
          cursor: parsing ? 'not-allowed' : 'pointer',
          transition: 'border-color 0.15s',
          opacity: parsing ? 0.7 : 1,
        }}
        onMouseEnter={e => { if (!parsing) e.currentTarget.style.borderColor = 'var(--accent)'; }}
        onMouseLeave={e => { e.currentTarget.style.borderColor = 'var(--border)'; }}
      >
        {parsing ? (
          <>
            <span className="loading-spinner" style={{ width: 18, height: 18, borderWidth: 2, flexShrink: 0 }} />
            <span style={{ fontSize: 13, color: 'var(--text-secondary)' }}>
              Analisando currículo com IA…
            </span>
          </>
        ) : fileName ? (
          <>
            <span style={{ fontSize: 18 }}>✅</span>
            <span style={{ fontSize: 13, color: 'var(--success)', flex: 1 }}>
              {fileName} — campos preenchidos!
            </span>
            <span style={{ fontSize: 12, color: 'var(--accent)', flexShrink: 0 }}>
              Enviar outro
            </span>
          </>
        ) : (
          <>
            <span style={{ fontSize: 18 }}>📎</span>
            <span style={{ fontSize: 13, color: 'var(--text-secondary)' }}>
              Clique para selecionar um PDF
            </span>
          </>
        )}
      </div>

      <input
        ref={inputRef}
        type="file"
        accept="application/pdf"
        style={{ display: 'none' }}
        onChange={handleFile}
      />

      {/* Error */}
      {error && (
        <div style={{
          marginTop: 10,
          padding: '8px 12px',
          borderRadius: 'var(--r-sm)',
          background: 'rgba(255,95,109,0.08)',
          border: '1px solid rgba(255,95,109,0.2)',
          fontSize: 13,
          color: '#FF9AA3',
        }}>
          ⚠ {error}
        </div>
      )}

      {/* Disclaimer */}
      <p style={{ fontSize: 11, color: 'var(--text-muted)', marginTop: 10, marginBottom: 0 }}>
        Os campos serão preenchidos automaticamente. Revise e ajuste antes de salvar.
      </p>
    </div>
  );
}

export default ResumeUploader;