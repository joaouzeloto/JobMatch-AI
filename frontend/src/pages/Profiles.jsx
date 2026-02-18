import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { profileService } from '../services/api';

function getInitials(name = '') {
  return name.split(' ').slice(0, 2).map(n => n[0]).join('').toUpperCase();
}

function Profiles() {
  const [profiles, setProfiles] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [deletingId, setDeletingId] = useState(null);
  const [toast, setToast] = useState(null);

  useEffect(() => {
    loadProfiles();
  }, []);

  function showToast(msg, type = 'success') {
    setToast({ msg, type });
    setTimeout(() => setToast(null), 3500);
  }

  async function loadProfiles() {
    try {
      setLoading(true);
      const res = await profileService.getAll();
      setProfiles(res.data);
      setError(null);
    } catch {
      setError('Não foi possível carregar os perfis. Verifique se a API está rodando.');
    } finally {
      setLoading(false);
    }
  }

  async function handleDelete(id, name) {
    if (!window.confirm(`Excluir o perfil de "${name}"?`)) return;
    setDeletingId(id);
    try {
      await profileService.delete(id);
      showToast('Perfil excluído com sucesso.');
      loadProfiles();
    } catch {
      showToast('Erro ao excluir perfil.', 'error');
    } finally {
      setDeletingId(null);
    }
  }

  return (
    <>
      <div className="page-header">
        <div className="page-header-row">
          <div>
            <h1 className="page-title">Perfis</h1>
            <p className="page-subtitle">
              {profiles.length > 0
                ? `${profiles.length} perfil${profiles.length > 1 ? 'is' : ''} cadastrado${profiles.length > 1 ? 's' : ''}`
                : 'Gerencie seus perfis profissionais'}
            </p>
          </div>
          <div className="page-actions">
            <Link to="/profiles/create" className="btn btn-primary">
              + Novo Perfil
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
            <span className="loading-text">Carregando perfis…</span>
          </div>
        ) : profiles.length === 0 ? (
          <div className="empty-state">
            <div className="empty-icon">🧑‍💻</div>
            <div className="empty-title">Nenhum perfil ainda</div>
            <p className="empty-text">
              Crie seu primeiro perfil profissional para começar as análises de compatibilidade.
            </p>
            <Link to="/profiles/create" className="btn btn-primary mt-4">
              Criar Perfil
            </Link>
          </div>
        ) : (
          <div style={{ display: 'grid', gap: 16 }}>
            {profiles.map(profile => (
              <div key={profile.id} className="profile-card">
                <div style={{ display: 'flex', alignItems: 'flex-start', gap: 16 }}>
                  {/* Avatar */}
                  <div className="profile-avatar">
                    {getInitials(profile.fullName)}
                  </div>

                  {/* Info */}
                  <div style={{ flex: 1, minWidth: 0 }}>
                    <div style={{ display: 'flex', alignItems: 'flex-start', justifyContent: 'space-between', gap: 12 }}>
                      <div>
                        <div className="profile-name">{profile.fullName}</div>
                        <div className="profile-email">{profile.email}</div>
                      </div>

                      {/* Actions */}
                      <div style={{ display: 'flex', gap: 8, flexShrink: 0 }}>
                        <Link to="/analysis" className="btn btn-secondary btn-sm">
                          Analisar
                        </Link>
                        <Link to={`/profiles/${profile.id}/edit`} className="btn btn-secondary btn-sm">
                          Editar
                        </Link>
                        <button
                          className="btn btn-danger btn-sm"
                          onClick={() => handleDelete(profile.id, profile.fullName)}
                          disabled={deletingId === profile.id}
                        >
                          {deletingId === profile.id ? '…' : 'Excluir'}
                        </button>
                      </div>
                    </div>

                    {/* Meta */}
                    <div className="profile-meta">
                      {profile.city && (
                        <span className="profile-meta-item">
                          📍 {profile.city}
                        </span>
                      )}
                      {profile.phone && (
                        <span className="profile-meta-item">
                          📱 {profile.phone}
                        </span>
                      )}
                      {profile.workExperiences?.length > 0 && (
                        <span className="profile-meta-item">
                          💼 {profile.workExperiences.length} experiência{profile.workExperiences.length > 1 ? 's' : ''}
                        </span>
                      )}
                    </div>

                    {/* Skills */}
                    {profile.technicalSkills?.length > 0 && (
                      <div className="tags-container mt-2">
                        {profile.technicalSkills.slice(0, 10).map((skill, i) => (
                          <span key={i} className="tag tag-accent">{skill.name}</span>
                        ))}
                        {profile.technicalSkills.length > 10 && (
                          <span className="tag tag-default">
                            +{profile.technicalSkills.length - 10}
                          </span>
                        )}
                      </div>
                    )}

                    {/* Links */}
                    <div style={{ display: 'flex', gap: 12, marginTop: 10 }}>
                      {profile.linkedInUrl && (
                        <a
                          href={profile.linkedInUrl}
                          target="_blank"
                          rel="noopener noreferrer"
                          style={{ fontSize: 12, color: 'var(--accent)', textDecoration: 'none' }}
                        >
                          🔗 LinkedIn
                        </a>
                      )}
                      {profile.gitHubUrl && (
                        <a
                          href={profile.gitHubUrl}
                          target="_blank"
                          rel="noopener noreferrer"
                          style={{ fontSize: 12, color: 'var(--accent)', textDecoration: 'none' }}
                        >
                          🐙 GitHub
                        </a>
                      )}
                    </div>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Toast */}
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

export default Profiles;