# Controle de Gastos Pessoais

Projeto da disciplina PRG03 (POO), IFBA Irecê. Autora: Luara Silva Sousa Matos.

## Tecnologias
Java 21, Spring Boot, Spring Data JPA, Flyway, MySQL, Swing, Lombok, JUnit e Mockito.

## Como executar
1. Crie o banco `gestao_financeira` no MySQL.
2. Copie `src/main/resources/application.properties.example` para `application.properties` e informe usuário e senha.
3. Execute `ProjetoApplication`. O Flyway cria as tabelas.

Administrador de demonstração (somente para testes): `gestora` / `gestora123`.

## Requisitos atendidos
| Requisito | Onde |
|---|---|
| RF01 a RF04 (cadastrar, consultar, editar, excluir) | Aba Gastos |
| RF05 Categorização | Campo Categoria e aba Categorias |
| RF06 Total | Rodapé da aba Gastos |
| RF07 Consulta por categoria | Filtro da aba Gastos |
| RF08 Resumo | Aba Resumo |

## Arquitetura
view → controller → service → repository → banco de dados

## Diagrama de classes
![Diagrama](docs/diagrama-classes.png)

## Limitações conhecidas
As senhas são gravadas sem criptografia; o hash é a próxima melhoria.

---
Com 10 usuários, a diferença entre o for e o Map é imperceptível.
Com 10 mil, o for pode percorrer a lista inteira (O(n)), enquanto o Map vai direto ao usuário (O(1) em média).


## Atividade 23 – Spring Data JPA

- Migração da persistência para Spring Data JPA.
- Criação do UsuarioRepository com JpaRepository.
- Implementação de existsByLogin.
- Consulta JPQL com @Query no TransacaoRepository.
- Remoção das implementações antigas de DAO e do JPAUtil.
- Testes automatizados executados com sucesso.