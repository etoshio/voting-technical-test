CREATE TABLE agendas (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE voting_sessions (
    id BIGSERIAL PRIMARY KEY,
    agenda_id BIGINT NOT NULL UNIQUE REFERENCES agendas(id),
    opened_at TIMESTAMP WITH TIME ZONE NOT NULL,
    closes_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT ck_session_dates CHECK (closes_at > opened_at)
);

CREATE TABLE votes (
    id BIGSERIAL PRIMARY KEY,
    agenda_id BIGINT NOT NULL REFERENCES agendas(id),
    associate_id VARCHAR(64) NOT NULL,
    associate_cpf VARCHAR(11),
    choice VARCHAR(3) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT ck_vote_choice CHECK (choice IN ('SIM', 'NAO')),
    CONSTRAINT uk_vote_agenda_associate UNIQUE (agenda_id, associate_id)
);

CREATE INDEX idx_vote_agenda_choice ON votes (agenda_id, choice);
CREATE INDEX idx_vote_created_at ON votes (created_at);
