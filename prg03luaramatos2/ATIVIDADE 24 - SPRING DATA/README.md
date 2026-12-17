# ATIVIDADE 24 - LOMBOK E LOG

## O que foi feito

- **Task 01** – Lombok no `pom.xml` com `<scope>provided</scope>` e processador de anotações no `maven-compiler-plugin`.
- **Task 02** – Entidades enxutas: `@Getter`/`@Setter` por atributo, `id` só com `@Getter`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@ToString(exclude = "senha")`. Nenhuma `@Entity` usa `@Data`. `@EqualsAndHashCode` usa apenas o `login` (regra já coberta pelos testes existentes).
- **Task 03** – Nenhum arquivo de `src/test/` foi alterado; suíte executada com sucesso.
- **Task 04** – `@RequiredArgsConstructor` em `UsuarioService` e `UsuarioController` (atributos `final`).
- **Task 05** – `@Slf4j` nas classes que imprimiam no console, com `{}` (sem concatenação). Senha nunca é registrada no log.

## Evidências (adicionar nesta pasta)

1. `git-diff-stat.png` – saída de `git diff --stat`
2. `testes.png` – barra verde da suíte
3. `aplicacao.png` – tela da aplicação abrindo
4. `logs.png` – console com as mensagens de log, sem ruído do Hibernate

## git diff --stat

```
(cole aqui a saída do seu git diff --stat)
Total de linhas apagadas: ___
```

## Como rodar

```
mvn clean test
mvn spring-boot:run
```

Copie `src/main/resources/application.properties.example` para `application.properties` e preencha usuário e senha do MySQL (o arquivo está no `.gitignore`).
