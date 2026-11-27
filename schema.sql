CREATE TABLE pessoa (
    id_pessoa INT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf VARCHAR(14) UNIQUE NOT NULL,
    data_nascimento DATE NOT NULL
);

CREATE TABLE treinador (
    id_pessoa INT PRIMARY KEY REFERENCES pessoa(id_pessoa),
    registro_cbf VARCHAR(30) UNIQUE NOT NULL,
    esquema_tatico_preferido VARCHAR(20)
);

CREATE TABLE time (
    id_time INT PRIMARY KEY,
    nome VARCHAR(80) NOT NULL,
    id_treinador INT NOT NULL REFERENCES treinador(id_pessoa)
);

CREATE TABLE jogador (
    id_pessoa INT PRIMARY KEY REFERENCES pessoa(id_pessoa),
    id_time INT NOT NULL REFERENCES time(id_time),
    numero_camisa INT NOT NULL,
    posicao VARCHAR(40) NOT NULL
);

CREATE TABLE partida (
    id_partida INT PRIMARY KEY,
    data_hora TIMESTAMP NOT NULL,
    time_adversario VARCHAR(80) NOT NULL,
    local VARCHAR(100)
);

CREATE TABLE escalacao (
    id_escalacao INT PRIMARY KEY,
    id_partida INT UNIQUE NOT NULL REFERENCES partida(id_partida),
    id_treinador INT NOT NULL REFERENCES treinador(id_pessoa)
);

CREATE TABLE escalacao_jogador (
    id_escalacao INT REFERENCES escalacao(id_escalacao),
    id_jogador INT REFERENCES jogador(id_pessoa),
    PRIMARY KEY (id_escalacao, id_jogador)
);