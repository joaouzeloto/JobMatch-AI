import { useState, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { profileService } from '../services/api';
import ResumeUploader from '../components/ResumeUploader';

const CATEGORIES = ['Backend', 'Frontend', 'Database', 'Cloud', 'DevOps', 'Mobile', 'Outros'];

const PROFICIENCY_LABELS = { 1: 'Básico', 2: 'Iniciante', 3: 'Intermediário', 4: 'Avançado', 5: 'Expert' };
const PROFICIENCY_COLORS = { 1: '#3D5580', 2: '#7A93C4', 3: '#5E8CFF', 4: '#A78BFA', 5: '#0FDFA0' };

function SectionTitle({ icon, text }) {
  return (
    <div className="form-section-title" style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
      <span>{icon}</span> {text}
    </div>
  );
}

function EditProfile() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [loading, setLoading]   = useState(false);
  const [fetching, setFetching] = useState(true);
  const [toast, setToast]       = useState(null);

  const [form, setForm] = useState({
    fullName: '', email: '', phone: '', city: '',
    linkedInUrl: '', gitHubUrl: '',
    professionalSummary: '', education: '', additionalInfo: '',
  });

  const [skills, setSkills]           = useState([{ name: '', category: 'Backend', proficiencyLevel: 3 }]);
  const [experiences, setExperiences] = useState([{ company: '', position: '', period: '', location: '', responsibilities: [''] }]);
  const [projects, setProjects]       = useState([{ name: '', description: '', technologies: [''] }]);

  // Carrega dados do perfil ao montar
  useEffect(() => {
    async function load() {
      try {
        const res = await profileService.getById(id);
        const p = res.data;

        setForm({
          fullName:            p.fullName            || '',
          email:               p.email               || '',
          phone:               p.phone               || '',
          city:                p.city                || '',
          linkedInUrl:         p.linkedInUrl         || '',
          gitHubUrl:           p.gitHubUrl           || '',
          professionalSummary: p.professionalSummary || '',
          education:           p.education           || '',
          additionalInfo:      p.additionalInfo      || '',
        });

        if (p.technicalSkills?.length > 0) {
          setSkills(p.technicalSkills.map(s => ({
            name: s.name || '',
            category: s.category || 'Backend',
            proficiencyLevel: s.proficiencyLevel || 3,
          })));
        }

        if (p.workExperiences?.length > 0) {
          setExperiences(p.workExperiences.map(e => ({
            company:          e.company          || '',
            position:         e.position         || '',
            period:           e.period           || '',
            location:         e.location         || '',
            responsibilities: e.responsibilities?.length > 0 ? e.responsibilities : [''],
          })));
        }

        if (p.projects?.length > 0) {
          setProjects(p.projects.map(pr => ({
            name:         pr.name        || '',
            description:  pr.description || '',
            technologies: pr.technologies?.length > 0 ? pr.technologies : [''],
          })));
        }
      } catch {
        showToast('Não foi possível carregar o perfil.', 'error');
      } finally {
        setFetching(false);
      }
    }
    load();
  }, [id]);

  function showToast(msg, type = 'error') {
    setToast({ msg, type });
    setTimeout(() => setToast(null), 4000);
  }

  // Sobrescreve campos com os dados extraídos do PDF — só substitui se vier preenchido
  function handleParsedResume(data) {
    setForm(prev => ({
      fullName:            data.fullName            ?? prev.fullName,
      email:               data.email               ?? prev.email,
      phone:               data.phone               ?? prev.phone,
      city:                data.city                ?? prev.city,
      linkedInUrl:         data.linkedInUrl         ?? prev.linkedInUrl,
      gitHubUrl:           data.gitHubUrl           ?? prev.gitHubUrl,
      professionalSummary: data.professionalSummary ?? prev.professionalSummary,
      education:           data.education           ?? prev.education,
      additionalInfo:      data.additionalInfo      ?? prev.additionalInfo,
    }));

    if (data.technicalSkills?.length > 0)  setSkills(data.technicalSkills);
    if (data.workExperiences?.length > 0)  setExperiences(data.workExperiences.map(e => ({
      ...e,
      responsibilities: e.responsibilities?.length > 0 ? e.responsibilities : [''],
    })));
    if (data.projects?.length > 0)         setProjects(data.projects.map(p => ({
      ...p,
      technologies: p.technologies?.length > 0 ? p.technologies : [''],
    })));

    showToast('Currículo analisado! Revise os campos antes de salvar.', 'success');
  }

  const handleChange = e => setForm({ ...form, [e.target.name]: e.target.value });

  // Skills
  const addSkill    = () => setSkills([...skills, { name: '', category: 'Backend', proficiencyLevel: 3 }]);
  const removeSkill = i  => setSkills(skills.filter((_, idx) => idx !== i));
  const updateSkill = (i, k, v) => { const s = [...skills]; s[i][k] = v; setSkills(s); };

  // Experiences
  const addExp    = () => setExperiences([...experiences, { company: '', position: '', period: '', location: '', responsibilities: [''] }]);
  const removeExp = i  => setExperiences(experiences.filter((_, idx) => idx !== i));
  const updateExp = (i, k, v) => { const e = [...experiences]; e[i][k] = v; setExperiences(e); };
  const addResp   = i  => { const e = [...experiences]; e[i].responsibilities.push(''); setExperiences(e); };
  const updateResp = (ei, ri, v) => { const e = [...experiences]; e[ei].responsibilities[ri] = v; setExperiences(e); };
  const removeResp = (ei, ri) => {
    const e = [...experiences];
    e[ei].responsibilities = e[ei].responsibilities.filter((_, i) => i !== ri);
    setExperiences(e);
  };

  // Projects
  const addProject    = () => setProjects([...projects, { name: '', description: '', technologies: [''] }]);
  const removeProject = i  => setProjects(projects.filter((_, idx) => idx !== i));
  const updateProject = (i, k, v) => { const p = [...projects]; p[i][k] = v; setProjects(p); };
  const addTech    = i  => { const p = [...projects]; p[i].technologies.push(''); setProjects(p); };
  const updateTech = (pi, ti, v) => { const p = [...projects]; p[pi].technologies[ti] = v; setProjects(p); };
  const removeTech = (pi, ti) => {
    const p = [...projects];
    p[pi].technologies = p[pi].technologies.filter((_, i) => i !== ti);
    setProjects(p);
  };

  async function handleSubmit(e) {
    e.preventDefault();
    setLoading(true);
    try {
      await profileService.update(id, {
        ...form,
        technicalSkills: skills.filter(s => s.name.trim()),
        workExperiences: experiences.filter(e => e.company.trim()),
        projects:        projects.filter(p => p.name.trim()),
      });
      showToast('Perfil atualizado com sucesso!', 'success');
      setTimeout(() => navigate('/profiles'), 1200);
    } catch (err) {
      const msg = err?.response?.data?.message || 'Verifique os dados e tente novamente.';
      showToast(msg);
    } finally {
      setLoading(false);
    }
  }

  if (fetching) {
    return (
      <div className="loading-state">
        <div className="loading-spinner" />
        <span className="loading-text">Carregando perfil…</span>
      </div>
    );
  }

  return (
    <>
      <div className="page-header">
        <div className="page-header-row">
          <div>
            <h1 className="page-title">Editar Perfil</h1>
            <p className="page-subtitle">Atualize seus dados profissionais</p>
          </div>
          <div className="page-actions">
            <button className="btn btn-ghost" onClick={() => navigate('/profiles')} disabled={loading}>
              ← Voltar
            </button>
          </div>
        </div>
      </div>

      <div className="page-body">
        <form onSubmit={handleSubmit}>

          {/* Upload de Currículo */}
          <ResumeUploader onParsed={handleParsedResume} />

          {/* Informações Pessoais */}
          <div className="card mb-6">
            <SectionTitle icon="👤" text="Informações Pessoais" />

            <div className="form-group">
              <label className="form-label">Nome completo <span className="required">*</span></label>
              <input type="text" name="fullName" className="form-input"
                value={form.fullName} onChange={handleChange}
                placeholder="Ex: João da Silva" required />
            </div>

            <div className="form-grid-2">
              <div className="form-group">
                <label className="form-label">Email <span className="required">*</span></label>
                <input type="email" name="email" className="form-input"
                  value={form.email} onChange={handleChange}
                  placeholder="voce@email.com" required />
              </div>
              <div className="form-group">
                <label className="form-label">Telefone <span className="required">*</span></label>
                <input type="tel" name="phone" className="form-input"
                  value={form.phone} onChange={handleChange}
                  placeholder="(11) 99999-9999" required />
              </div>
            </div>

            <div className="form-group">
              <label className="form-label">Cidade</label>
              <input type="text" name="city" className="form-input"
                value={form.city} onChange={handleChange}
                placeholder="São Paulo, SP" />
            </div>

            <div className="form-grid-2">
              <div className="form-group">
                <label className="form-label">LinkedIn</label>
                <input type="url" name="linkedInUrl" className="form-input"
                  value={form.linkedInUrl} onChange={handleChange}
                  placeholder="https://linkedin.com/in/..." />
              </div>
              <div className="form-group">
                <label className="form-label">GitHub</label>
                <input type="url" name="gitHubUrl" className="form-input"
                  value={form.gitHubUrl} onChange={handleChange}
                  placeholder="https://github.com/..." />
              </div>
            </div>

            <div className="form-group">
              <label className="form-label">Resumo profissional</label>
              <textarea name="professionalSummary" className="form-textarea"
                value={form.professionalSummary} onChange={handleChange}
                placeholder="Descreva brevemente sua experiência e objetivos..." />
            </div>

            <div className="form-group">
              <label className="form-label">Formação acadêmica</label>
              <textarea name="education" className="form-textarea"
                value={form.education} onChange={handleChange}
                placeholder="Ex: Bacharelado em Ciência da Computação — USP (2020)" />
            </div>
          </div>

          {/* Habilidades Técnicas */}
          <div className="card mb-6">
            <div className="card-header">
              <SectionTitle icon="⚡" text="Habilidades Técnicas" />
              <button type="button" className="btn btn-secondary btn-sm" onClick={addSkill}>
                + Adicionar
              </button>
            </div>

            {skills.map((skill, i) => (
              <div className="entry-block" key={i}>
                <div className="entry-block-header">
                  <span className="entry-block-number">{i + 1}</span>
                  {skills.length > 1 && (
                    <button type="button" className="btn btn-ghost btn-sm" onClick={() => removeSkill(i)}>✕</button>
                  )}
                </div>
                <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr', gap: 12 }}>
                  <div className="form-group" style={{ marginBottom: 0 }}>
                    <label className="form-label">Tecnologia / Ferramenta</label>
                    <input type="text" className="form-input"
                      placeholder="Ex: React, Node.js, Docker"
                      value={skill.name}
                      onChange={e => updateSkill(i, 'name', e.target.value)} />
                  </div>
                  <div className="form-group" style={{ marginBottom: 0 }}>
                    <label className="form-label">Categoria</label>
                    <select className="form-select"
                      value={skill.category}
                      onChange={e => updateSkill(i, 'category', e.target.value)}>
                      {CATEGORIES.map(c => <option key={c}>{c}</option>)}
                    </select>
                  </div>
                </div>
                <div style={{ marginTop: 12 }}>
                  <label className="form-label">Nível de proficiência</label>
                  <div style={{ display: 'flex', gap: 8 }}>
                    {[1, 2, 3, 4, 5].map(level => (
                      <button key={level} type="button"
                        onClick={() => updateSkill(i, 'proficiencyLevel', level)}
                        style={{
                          flex: 1, padding: '8px 4px', borderRadius: 'var(--r-sm)',
                          fontSize: 11, fontWeight: 600, cursor: 'pointer', transition: 'all 0.15s',
                          letterSpacing: '0.2px',
                          border: skill.proficiencyLevel === level
                            ? `1px solid ${PROFICIENCY_COLORS[level]}`
                            : '1px solid var(--border)',
                          background: skill.proficiencyLevel === level
                            ? `${PROFICIENCY_COLORS[level]}18`
                            : 'var(--bg-elevated)',
                          color: skill.proficiencyLevel === level
                            ? PROFICIENCY_COLORS[level]
                            : 'var(--text-muted)',
                        }}
                      >
                        {PROFICIENCY_LABELS[level]}
                      </button>
                    ))}
                  </div>
                </div>
              </div>
            ))}
          </div>

          {/* Experiência Profissional */}
          <div className="card mb-6">
            <div className="card-header">
              <SectionTitle icon="💼" text="Experiência Profissional" />
              <button type="button" className="btn btn-secondary btn-sm" onClick={addExp}>
                + Adicionar
              </button>
            </div>

            {experiences.map((exp, ei) => (
              <div className="entry-block" key={ei}>
                <div className="entry-block-header">
                  <span className="entry-block-number">{ei + 1}</span>
                  {experiences.length > 1 && (
                    <button type="button" className="btn btn-ghost btn-sm" onClick={() => removeExp(ei)}>✕</button>
                  )}
                </div>
                <div className="form-grid-2">
                  <div className="form-group">
                    <label className="form-label">Empresa</label>
                    <input type="text" className="form-input" placeholder="Nome da empresa"
                      value={exp.company} onChange={e => updateExp(ei, 'company', e.target.value)} />
                  </div>
                  <div className="form-group">
                    <label className="form-label">Cargo</label>
                    <input type="text" className="form-input" placeholder="Ex: Desenvolvedor Full Stack"
                      value={exp.position} onChange={e => updateExp(ei, 'position', e.target.value)} />
                  </div>
                </div>
                <div className="form-grid-2">
                  <div className="form-group">
                    <label className="form-label">Período</label>
                    <input type="text" className="form-input" placeholder="jan/2022 – atual"
                      value={exp.period} onChange={e => updateExp(ei, 'period', e.target.value)} />
                  </div>
                  <div className="form-group">
                    <label className="form-label">Localização</label>
                    <input type="text" className="form-input" placeholder="São Paulo, SP"
                      value={exp.location} onChange={e => updateExp(ei, 'location', e.target.value)} />
                  </div>
                </div>
                <div className="form-group" style={{ marginBottom: 0 }}>
                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 8 }}>
                    <label className="form-label" style={{ marginBottom: 0 }}>Responsabilidades</label>
                    <button type="button" className="btn btn-ghost btn-sm" onClick={() => addResp(ei)}>+ Adicionar</button>
                  </div>
                  {exp.responsibilities.map((resp, ri) => (
                    <div key={ri} style={{ display: 'flex', gap: 8, marginBottom: 6 }}>
                      <input type="text" className="form-input"
                        placeholder="Descreva uma responsabilidade..."
                        value={resp}
                        onChange={e => updateResp(ei, ri, e.target.value)} />
                      {exp.responsibilities.length > 1 && (
                        <button type="button" className="btn btn-ghost btn-sm" onClick={() => removeResp(ei, ri)}>✕</button>
                      )}
                    </div>
                  ))}
                </div>
              </div>
            ))}
          </div>

          {/* Projetos */}
          <div className="card mb-6">
            <div className="card-header">
              <SectionTitle icon="🚀" text="Projetos" />
              <button type="button" className="btn btn-secondary btn-sm" onClick={addProject}>
                + Adicionar
              </button>
            </div>

            {projects.map((proj, pi) => (
              <div className="entry-block" key={pi}>
                <div className="entry-block-header">
                  <span className="entry-block-number">{pi + 1}</span>
                  {projects.length > 1 && (
                    <button type="button" className="btn btn-ghost btn-sm" onClick={() => removeProject(pi)}>✕</button>
                  )}
                </div>
                <div className="form-group">
                  <label className="form-label">Nome do projeto</label>
                  <input type="text" className="form-input" placeholder="Ex: Sistema de Vendas"
                    value={proj.name} onChange={e => updateProject(pi, 'name', e.target.value)} />
                </div>
                <div className="form-group">
                  <label className="form-label">Descrição</label>
                  <textarea className="form-textarea" style={{ minHeight: 70 }}
                    placeholder="Breve descrição do projeto e seu impacto..."
                    value={proj.description}
                    onChange={e => updateProject(pi, 'description', e.target.value)} />
                </div>
                <div className="form-group" style={{ marginBottom: 0 }}>
                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 8 }}>
                    <label className="form-label" style={{ marginBottom: 0 }}>Tecnologias usadas</label>
                    <button type="button" className="btn btn-ghost btn-sm" onClick={() => addTech(pi)}>+ Adicionar</button>
                  </div>
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
                    {proj.technologies.map((tech, ti) => (
                      <div key={ti} style={{ display: 'flex', gap: 4 }}>
                        <input type="text" className="form-input" style={{ width: 140 }}
                          placeholder="Ex: React" value={tech}
                          onChange={e => updateTech(pi, ti, e.target.value)} />
                        {proj.technologies.length > 1 && (
                          <button type="button" className="btn btn-ghost btn-sm" onClick={() => removeTech(pi, ti)}>✕</button>
                        )}
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            ))}
          </div>

          {/* Informações Adicionais */}
          <div className="card mb-6">
            <SectionTitle icon="📋" text="Informações Adicionais" />
            <div className="form-group" style={{ marginBottom: 0 }}>
              <label className="form-label">Cursos, certificações, idiomas</label>
              <textarea name="additionalInfo" className="form-textarea"
                value={form.additionalInfo} onChange={handleChange}
                placeholder="Ex: Inglês avançado, AWS Certified Developer, Curso de React..." />
            </div>
          </div>

          {/* Actions */}
          <div style={{ display: 'flex', gap: 12 }}>
            <button type="submit" className="btn btn-primary btn-lg" disabled={loading}>
              {loading
                ? <><span className="loading-spinner" style={{ width: 16, height: 16, borderWidth: 2 }} /> Salvando…</>
                : 'Salvar Alterações'}
            </button>
            <button type="button" className="btn btn-ghost btn-lg"
              onClick={() => navigate('/profiles')} disabled={loading}>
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

export default EditProfile;