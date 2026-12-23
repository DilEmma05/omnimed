DROP DATABASE IF EXISTS omnimed_db;
CREATE DATABASE omnimed_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE omnimed_db;

-- Tabella Utenti (Pazienti, Farmacisti, Admin)
CREATE TABLE UTENTE (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cognome VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    ruolo ENUM('PAZIENTE', 'FARMACISTA', 'ADMIN') NOT NULL,
    codice_fiscale VARCHAR(16) NULL,
    stato_account ENUM('Attivo', 'Sospeso') NOT NULL DEFAULT 'Attivo'
) ENGINE=InnoDB;

-- Tabella Farmaci (CatalogManagementSubsystem)
CREATE TABLE FARMACO (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    principio_attivo VARCHAR(150) NOT NULL,
    tipologia ENUM('OTC', 'Etico') NOT NULL,
    prezzo_unitario DECIMAL(10, 2) NOT NULL,
    quantita_disponibile INT NOT NULL,
    CONSTRAINT chk_farmaco_prezzo CHECK (prezzo_unitario > 0),
    CONSTRAINT chk_farmaco_giacenza CHECK (quantita_disponibile >= 0)
) ENGINE=InnoDB;

-- Tabella Carrello
CREATE TABLE CARRELLO (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_paziente INT NOT NULL UNIQUE,
    CONSTRAINT fk_carrello_paziente FOREIGN KEY (id_paziente)
        REFERENCES UTENTE(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Tabella Voci del Carrello
CREATE TABLE VOCE_CARRELLO (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_carrello INT NOT NULL,
    id_farmaco INT NOT NULL,
    quantita INT NOT NULL,
    CONSTRAINT chk_voce_carrello_qta CHECK (quantita > 0),
    CONSTRAINT uq_carrello_farmaco UNIQUE (id_carrello, id_farmaco),
    CONSTRAINT fk_vc_carrello FOREIGN KEY (id_carrello)
        REFERENCES CARRELLO(id) ON DELETE CASCADE,
    CONSTRAINT fk_vc_farmaco FOREIGN KEY (id_farmaco)
        REFERENCES FARMACO(id)
) ENGINE=InnoDB;

-- Tabella Ordini
CREATE TABLE ORDINE (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_paziente INT NOT NULL,
    id_farmacista INT NULL,
    data_creazione TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_ritiro TIMESTAMP NULL,
    stato ENUM(
        'In attesa di validazione',
        'Approvato',
        'Non approvato',
        'Pronto per il ritiro',
        'Consegnato'
    ) NOT NULL,
    totale DECIMAL(10, 2) NOT NULL,
    CONSTRAINT chk_ordine_totale CHECK (totale > 0),
    CONSTRAINT fk_ordine_paziente FOREIGN KEY (id_paziente)
        REFERENCES UTENTE(id),
    CONSTRAINT fk_ordine_farmacista FOREIGN KEY (id_farmacista)
        REFERENCES UTENTE(id)
) ENGINE=InnoDB;

-- Tabella Voci dell'Ordine
CREATE TABLE VOCE_ORDINE (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_ordine INT NOT NULL,
    id_farmaco INT NOT NULL,
    quantita INT NOT NULL,
    prezzo_acquisto DECIMAL(10, 2) NOT NULL,
    CONSTRAINT chk_voce_ordine_qta CHECK (quantita > 0),
    CONSTRAINT chk_voce_ordine_prezzo CHECK (prezzo_acquisto > 0),
    CONSTRAINT fk_vo_ordine FOREIGN KEY (id_ordine)
        REFERENCES ORDINE(id) ON DELETE CASCADE,
    CONSTRAINT fk_vo_farmaco FOREIGN KEY (id_farmaco)
        REFERENCES FARMACO(id)
) ENGINE=InnoDB;

-- Tabella Ricette Dematerializzate NRE (PrescriptionValidationSubsystem)
CREATE TABLE RICETTA (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_ordine INT NOT NULL UNIQUE,
    codice_nre VARCHAR(15) NOT NULL,
    cod_fis_paziente VARCHAR(16) NOT NULL,
    scadenza DATE NOT NULL,
    CONSTRAINT fk_ricetta_ordine FOREIGN KEY (id_ordine)
        REFERENCES ORDINE(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================================
-- DATASET BASE PER TEST SUITE (TC_CART_*, TC_ORD_*, TC_FSM_*, TC_PERF_*, TC_SEC_*)
-- ============================================================================

INSERT INTO UTENTE (id, nome, cognome, email, password_hash, ruolo, codice_fiscale, stato_account) VALUES
(101, 'Luca', 'Rossi', 'luca.rossi@test.it', 'hash_101', 'PAZIENTE', 'RSSLCU00A01H703A', 'Attivo'),
(102, 'Marco', 'Verdi', 'marco.verdi@test.it', 'hash_103', 'PAZIENTE', 'VRDMRC99B12H703B', 'Attivo'),
(103, 'Sara', 'Neri', 'sara.neri@test.it', 'hash_104', 'PAZIENTE', 'NRESRA01C45H703C', 'Attivo'),
(104, 'Giulia', 'Bianchi', 'giulia.bianchi@test.it', 'hash_105', 'PAZIENTE', 'BNCGLI02D50H703D', 'Attivo'),
(300, 'Admin', 'OmniMed', 'admin@omnimed.it', 'hash_301', 'ADMIN', NULL, 'Attivo');

INSERT INTO FARMACO (id, nome, principio_attivo, tipologia, prezzo_unitario, quantita_disponibile) VALUES
(10, 'Tachipirina 500mg', 'Paracetamolo', 'OTC', 8.50, 12),
(11, 'Moment 200mg', 'Ibuprofene', 'OTC', 15.00, 5),
(20, 'Augmentin 875mg/125mg', 'Amoxicillina/Acido clavulanico', 'Etico', 22.00, 10),
(30, 'Aspirina C', 'Acido acetilsalicilico', 'OTC', 12.00, 1);

INSERT INTO CARRELLO (id, id_paziente) VALUES
(1, 101),
(2, 102),
(3, 103),
(4, 104),
(5, 105);
