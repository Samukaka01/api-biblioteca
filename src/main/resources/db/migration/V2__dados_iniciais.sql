INSERT INTO categoria (nome, descricao) VALUES
                                            ('Programação', 'Livros sobre desenvolvimento de software e engenharia'),
                                            ('Arquitetura', 'Livros sobre arquitetura e design de sistemas'),
                                            ('Algoritmos', 'Livros sobre estruturas de dados e algoritmos');

INSERT INTO autor (nome, nacionalidade) VALUES
                                            ('Robert C. Martin', 'Estados Unidos'),
                                            ('Eric Evans', 'Estados Unidos'),
                                            ('Craig Walls', 'Estados Unidos'),
                                            ('Aditya Bhargava', 'Estados Unidos');

INSERT INTO livro (titulo, isbn, ano_publicacao, quantidade_total, quantidade_disponivel, versao, categoria_id) VALUES
                                                                                                                    ('Clean Code', '9780132350884', 2008, 3, 2, 0, 1),
                                                                                                                    ('Domain-Driven Design', '9780321125217', 2003, 2, 1, 0, 2),
                                                                                                                    ('Spring in Action', '9781617297571', 2022, 2, 2, 0, 1),
                                                                                                                    ('Entendendo Algoritmos', '9788575225639', 2017, 4, 4, 0, 3),
                                                                                                                    ('Arquitetura Limpa', '9788550804606', 2019, 2, 2, 0, 2),
                                                                                                                    ('O Codificador Limpo', '9788576086475', 2012, 3, 3, 0, 1);

INSERT INTO livro_autor (livro_id, autor_id) VALUES
                                                 (1, 1),
                                                 (2, 2),
                                                 (3, 3),
                                                 (4, 4),
                                                 (5, 1),
                                                 (6, 1);

INSERT INTO leitor (nome, email, tipo, logradouro, cidade, uf, cep) VALUES
                                                                        ('Ana Silva', 'ana.silva@email.com', 'ALUNO', 'Rua das Flores, 120', 'Santa Teresa', 'ES', '29650000'),
                                                                        ('Bruno Costa', 'bruno.costa@email.com', 'PROFESSOR', 'Av. Getúlio Vargas, 45', 'Santa Teresa', 'ES', '29650000'),
                                                                        ('Carla Mendes', 'carla.mendes@email.com', 'ALUNO', 'Rua do Lazer, 88', 'Santa Teresa', 'ES', '29650000'),
                                                                        ('Diego Souza', 'diego.souza@email.com', 'PROFESSOR', 'Rua São Lourenço, 210', 'Santa Teresa', 'ES', '29650000');

INSERT INTO emprestimo (livro_id, leitor_id, data_emprestimo, data_prevista_devolucao, data_devolucao, multa, status) VALUES
                                                                                                                          (1, 1, CURRENT_DATE, DATEADD('DAY', 7, CURRENT_DATE), NULL, 0.00, 'ATIVO'),
                                                                                                                          (2, 3, DATEADD('DAY', -15, CURRENT_DATE), DATEADD('DAY', -8, CURRENT_DATE), NULL, 0.00, 'ATIVO'),
                                                                                                                          (3, 1, DATEADD('DAY', -20, CURRENT_DATE), DATEADD('DAY', -13, CURRENT_DATE), DATEADD('DAY', -10, CURRENT_DATE), 3.00, 'DEVOLVIDO');