const nowIso = () => new Date().toISOString();

/**
 * Determine application status based on uploaded documents.
 */
const deriveStatus = (user) => {
  const hasBac = !!user.bac_document;
  const hasCin = !!user.cin_document;

  if (hasBac && hasCin) {
    return {
      status: 'En cours de vérification',
      message: 'Vos documents sont en cours de vérification par l’administration.',
      updatedAt: nowIso(),
    };
  }

  if (hasBac || hasCin) {
    return {
      status: 'Dossier reçu',
      message: 'Nous avons bien reçu votre dossier. Merci de fournir le reste des documents.',
      updatedAt: nowIso(),
    };
  }

  return {
    status: 'Dossier soumis',
    message: 'Votre dossier a été soumis et sera examiné.',
    updatedAt: nowIso(),
  };
};

module.exports = {
  deriveStatus,
};



