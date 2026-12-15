CREATE TABLE specialite (
    id SERIAL PRIMARY KEY,
    libelle VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE medecin (
    id SERIAL PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    id_specialite INTEGER NOT NULL REFERENCES specialite(id),
    telephone VARCHAR(30),
    email VARCHAR(150)
);

CREATE TABLE etablissement (
    id SERIAL PRIMARY KEY,
    nom VARCHAR(150) NOT NULL,
    adresse TEXT,
    telephone VARCHAR(30)
);

CREATE TABLE medecin_etablissement (
    id SERIAL PRIMARY KEY,
    id_medecin INTEGER NOT NULL REFERENCES medecin(id) ON DELETE CASCADE,
    id_etablissement INTEGER NOT NULL REFERENCES etablissement(id) ON DELETE CASCADE,
    UNIQUE (id_medecin, id_etablissement)
);

CREATE TABLE consultation (
    id SERIAL PRIMARY KEY,
    id_patient INTEGER NOT NULL REFERENCES patient(id),
    id_medecin INTEGER NOT NULL REFERENCES medecin(id),
    id_etablissement INTEGER NOT NULL REFERENCES etablissement(id),
    date_consultation DATE NOT NULL DEFAULT CURRENT_DATE,
    motif TEXT,
    temperature NUMERIC(4,1) CHECK (temperature BETWEEN 20 AND 45),
    tension_systolique INTEGER CHECK (tension_systolique BETWEEN 50 AND 300),
    tension_diastolique INTEGER CHECK (tension_diastolique BETWEEN 30 AND 200),
    pulsation INTEGER CHECK (pulsation BETWEEN 20 AND 250),
    poids NUMERIC(5,2) CHECK (poids > 0 AND poids < 500),
    CHECK (tension_systolique IS NULL OR tension_diastolique IS NULL
           OR tension_systolique > tension_diastolique)
);

CREATE INDEX idx_consultation_patient ON consultation (id_patient, date_consultation DESC, id DESC);

CREATE TABLE forme_medicament(
    id SERIAL PRIMARY KEY,
    nom VARCHAR(100)
);

CREATE TABLE medicament (
    id SERIAL PRIMARY KEY,
    nom VARCHAR(150) NOT NULL,
    id_forme INTEGER REFERENCES forme_medicament(id),
    dosage VARCHAR(50),
    UNIQUE (nom, id_forme, dosage)
);

CREATE TABLE ordonnance (
    id SERIAL PRIMARY KEY,
    id_consultation INTEGER NOT NULL REFERENCES consultation(id),
    date_ordonnance TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    remarque TEXT
);

CREATE INDEX idx_ordonnance_consultation ON ordonnance (id_consultation);

CREATE TABLE ligne_ordonnance (
    id SERIAL PRIMARY KEY,
    id_ordonnance INTEGER NOT NULL REFERENCES ordonnance(id) ON DELETE CASCADE,
    id_medicament INTEGER NOT NULL REFERENCES medicament(id),
    posologie VARCHAR(255) NOT NULL,
    duree_jours INTEGER CHECK (duree_jours > 0),
    quantite INTEGER CHECK (quantite > 0),
    instructions TEXT
);

CREATE INDEX idx_ligne_ordonnance_ordonnance ON ligne_ordonnance (id_ordonnance);
