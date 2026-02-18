import { Link } from 'react-router-dom';

const steps = [
  {
    step: '01',
    icon: '🧑‍💻',
    title: 'Crie seu Perfil',
    desc: 'Cadastre suas habilidades técnicas, experiências e projetos. Seu perfil é a base de tudo.',
    to: '/profiles/create',
    btnLabel: 'Criar Perfil',
    accent: '#5E8CFF',
  },
  {
    step: '02',
    icon: '💼',
    title: 'Cadastre Vagas',
    desc: 'Cole a descrição das vagas que você está interessado. Suportamos texto livre.',
    to: '/jobs/create',
    btnLabel: 'Adicionar Vaga',
    accent: '#A78BFA',
  },
  {
    step: '03',
    icon: '🎯',
    title: 'Analise & Exporte',
    desc: 'Receba um score de compatibilidade e baixe um currículo PDF adaptado para a vaga.',
    to: '/analysis',
    btnLabel: 'Fazer Análise',
    accent: '#0FDFA0',
  },
];

const features = [
  { icon: '⚡', text: 'Análise automática de compatibilidade técnica' },
  { icon: '🔍', text: 'Identificação de skills correspondentes e faltantes' },
  { icon: '📊', text: 'Score de compatibilidade: Alta, Média ou Baixa' },
  { icon: '📄', text: 'Currículo adaptado para cada vaga em PDF' },
  { icon: '🗂️', text: 'Histórico completo de todas as análises' },
  { icon: '🌐', text: 'Suporte para vagas remotas, híbridas e presenciais' },
];

function Home() {
  return (
    <>
      <div className="page-header">
        <div style={{ maxWidth: 560 }}>
          <div
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              gap: 8,
              padding: '4px 12px',
              background: 'rgba(94,140,255,0.1)',
              border: '1px solid rgba(94,140,255,0.2)',
              borderRadius: 99,
              fontSize: 11,
              fontWeight: 600,
              color: 'var(--accent-light)',
              letterSpacing: '0.6px',
              textTransform: 'uppercase',
              marginBottom: 16,
            }}
          >
            <span style={{ color: 'var(--success)', fontSize: 8 }}>●</span>
            Plataforma Ativa
          </div>

          <h1
            style={{
              fontFamily: 'var(--font-display)',
              fontSize: 38,
              fontWeight: 800,
              letterSpacing: '-1px',
              lineHeight: 1.1,
              color: 'var(--text-primary)',
            }}
          >
            Sua candidatura,{' '}
            <span
              style={{
                background: 'linear-gradient(135deg, #5E8CFF, #A78BFA)',
                WebkitBackgroundClip: 'text',
                WebkitTextFillColor: 'transparent',
              }}
            >
              otimizada.
            </span>
          </h1>

          <p
            style={{
              marginTop: 14,
              fontSize: 15,
              color: 'var(--text-secondary)',
              lineHeight: 1.65,
            }}
          >
            Análise inteligente de compatibilidade entre seu perfil profissional e vagas de emprego.
            Gere currículos em PDF otimizados automaticamente.
          </p>

          <div style={{ display: 'flex', gap: 10, marginTop: 24 }}>
            <Link to="/profiles/create" className="btn btn-primary btn-lg">
              Começar agora
            </Link>
            <Link to="/analysis" className="btn btn-secondary btn-lg">
              Ver análises
            </Link>
          </div>
        </div>
      </div>

      <div className="page-body">
        {/* Steps */}
        <div style={{ marginBottom: 40 }}>
          <h2
            style={{
              fontFamily: 'var(--font-display)',
              fontSize: 13,
              fontWeight: 600,
              textTransform: 'uppercase',
              letterSpacing: '1px',
              color: 'var(--text-muted)',
              marginBottom: 20,
            }}
          >
            Como funciona
          </h2>
          <div className="grid-3" style={{ gap: 16 }}>
            {steps.map((s) => (
              <div
                key={s.step}
                className="card"
                style={{
                  position: 'relative',
                  overflow: 'hidden',
                  transition: 'transform 0.22s, border-color 0.22s',
                  cursor: 'default',
                }}
                onMouseEnter={e => e.currentTarget.style.transform = 'translateY(-3px)'}
                onMouseLeave={e => e.currentTarget.style.transform = 'translateY(0)'}
              >
                {/* Accent glow top-right */}
                <div
                  style={{
                    position: 'absolute',
                    top: -30,
                    right: -30,
                    width: 100,
                    height: 100,
                    borderRadius: '50%',
                    background: `radial-gradient(circle, ${s.accent}18, transparent 70%)`,
                    pointerEvents: 'none',
                  }}
                />

                <div
                  style={{
                    fontFamily: 'var(--font-display)',
                    fontSize: 11,
                    fontWeight: 700,
                    color: 'var(--text-muted)',
                    letterSpacing: '1.5px',
                    textTransform: 'uppercase',
                    marginBottom: 14,
                  }}
                >
                  Passo {s.step}
                </div>

                <div style={{ fontSize: 28, marginBottom: 10 }}>{s.icon}</div>

                <h3
                  style={{
                    fontFamily: 'var(--font-display)',
                    fontSize: 16,
                    fontWeight: 700,
                    color: 'var(--text-primary)',
                    marginBottom: 8,
                    letterSpacing: '-0.3px',
                  }}
                >
                  {s.title}
                </h3>

                <p
                  style={{
                    fontSize: 13,
                    color: 'var(--text-secondary)',
                    lineHeight: 1.6,
                    marginBottom: 18,
                  }}
                >
                  {s.desc}
                </p>

                <Link
                  to={s.to}
                  className="btn btn-secondary btn-sm"
                  style={{ marginTop: 'auto' }}
                >
                  {s.btnLabel} →
                </Link>
              </div>
            ))}
          </div>
        </div>

        {/* Features */}
        <div>
          <h2
            style={{
              fontFamily: 'var(--font-display)',
              fontSize: 13,
              fontWeight: 600,
              textTransform: 'uppercase',
              letterSpacing: '1px',
              color: 'var(--text-muted)',
              marginBottom: 16,
            }}
          >
            Funcionalidades
          </h2>
          <div className="card" style={{ padding: '20px 24px' }}>
            <div className="grid-2" style={{ gap: 10 }}>
              {features.map((f, i) => (
                <div
                  key={i}
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    gap: 10,
                    padding: '10px 14px',
                    background: 'var(--bg-elevated)',
                    borderRadius: 'var(--r-md)',
                    border: '1px solid var(--border)',
                  }}
                >
                  <span style={{ fontSize: 15 }}>{f.icon}</span>
                  <span style={{ fontSize: 13, color: 'var(--text-secondary)' }}>{f.text}</span>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    </>
  );
}

export default Home;
