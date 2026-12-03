# Vaadin Boot Example App using Gradle — AGENTS.md

## What this is

A demo project showing the possibility of running a Vaadin app from an
embedded Jetty, as a simple `main()` method. Written in Java.
Uses [Vaadin Boot](https://github.com/mvysny/vaadin-boot). Requires Java 21+.

## Promises

- **No Spring.** A plain `main()` on Vaadin Boot; the demo exists to show a Vaadin app running from embedded Jetty without a DI container.
- **Minimal.** Only what shows a Vaadin Boot app being developed, tested and packaged; anything else is cut.

## Design docs

| File | Owns | Loaded |
|---|---|---|
| `README.md` | the pitch, native mode, the Dev Container, links to the sibling examples | — |
| `AGENTS.md` (this) | promises, invariants, the module map, conventions, commands | every turn |
| doc comments | what one symbol does and why it is shaped so | at the symbol |

Every fact lives in exactly one of these; the others link to it.

## Invariants

- **`AppShell` is the one `AppShellConfigurator`; app-shell annotations (`@PWA`, `@Push`, `@Viewport`, …) go on it.** Vaadin refuses to start with a second implementor, or with such an annotation on any other class.
- **`src/main/resources/webapp/ROOT` stays.** Vaadin Boot finds the webapp folder by that marker and fails startup without it.

## Module map

- `com.vaadin.starter.skeleton` — the entry point `Main`, the app shell, the `@Route` views.
- `com.vaadin.starter.skeleton.services` — the `Services` locator and the services it hands out.
- `src/main/resources/webapp/` — static files served from the context root: `styles.css`, the `ROOT` marker.
- `src/main/resources/META-INF/resources/icons/icon.png` — the PWA icon, outside `webapp/` because the production build looks for it on the classpath only (Vaadin Boot README, "PWA icon").
- `src/main/frontend/` — `index.html`, the page Vite bootstraps; `generated/` is Vaadin's build output, gitignored.
- `src/test/java` — Karibu tests, mirroring the main packages.
- `.devcontainer/` — the Dev Container the README's "DevContainer" section opens in JetBrains Gateway.
- `Procfile`, `system.properties`, the `stage` task — what a Heroku buildpack reads, v-herd.app's included ([Shepherd's guide](https://mvysny.github.io/shepherd-traefik/user/prepare-your-repo.html)); `settings.gradle.kts` names the project, so the Procfile's path holds in any folder.

## Conventions

- **Java 21, Vaadin Flow on Vaadin Boot.** Embedded Jetty from `Main.main()`; no servlet container to deploy into, no `web.xml`.
- **Services come from the static `Services` locator**; a view calls `Services.getXxx()` directly, and a new service gets a getter there.
- **Global styles in `src/main/resources/webapp/styles.css`**, registered by `@StyleSheet` on `AppShell` after Lumo's.
- **Dependency versions live in `gradle/libs.versions.toml`**, never inline in `build.gradle.kts`.
- **Tests: Karibu-Testing, no browser, never Jetty.** Mirror `MainViewTest`: routes discovered once in `@BeforeAll`, `MockVaadin.setup` / `tearDown` around each test, `LocatorJ` lookups (`_get`, `_click`, `_setValue`) over walking the tree.
- **Logging: SLF4J to slf4j-simple**, levels in `src/main/resources/simplelogger.properties`; quiet a chatty dependency there by its logger name, never by raising the default level.

## Commands

```bash
./gradlew                                    # clean build (the configured default tasks), dev mode; `check` also runs design/verify_design_tripwires.sh
./gradlew run                                # the app on http://localhost:8080, dev mode: Vite rebuilds the frontend on the fly
./gradlew test                               # all tests
./gradlew test --tests com.vaadin.starter.skeleton.MainViewTest.testGreeting   # one test
./gradlew clean build -Pvaadin.productionMode   # production build, no vaadin-dev: build/distributions/vaadin-boot-example-gradle.zip, a runner script plus all jars
unzip build/distributions/vaadin-boot-example-gradle.zip && vaadin-boot-example-gradle/bin/vaadin-boot-example-gradle   # run the production build
./gradlew stage                              # what a Heroku buildpack runs: production, installed into build/install/vaadin-boot-example-gradle, which the Procfile starts
docker build -t test/vaadin-boot-example-gradle:latest .   # multi-stage: the builder stage runs the production build
docker run --rm -ti -p8080:8080 test/vaadin-boot-example-gradle
design/verify_design_tripwires.sh            # the doc-layer checks alone
```

CI (`.github/workflows/gradle.yml`, on push and PR): `./gradlew clean build -Pvaadin.productionMode` on JDK 21 and 25, and the tripwire script in a job of its own. A change tried only in dev mode gets the production build locally before it is pushed.

## Skills this project follows

- **Component-oriented:** self-sufficient views that call services directly, no MVC layers; the `cop` skill has the rules.
- **Karibu-Testing:** browserless lookups, `_click` / `_setValue`, the `karibu-testing-*` artifact matching the Vaadin version; the `karibu-testing` skill.
- **Vaadin Boot app:** views, services, styles, tests and persistence in a no-Spring Vaadin Boot app; the `vaadin-boot-app` skill.

## Maintenance of this file

Loaded every turn; cap 34 KB. Over it, in this order:
delete what has no home — status, history, class lists, what the code already says; trim
each line to its fact plus one clause and send the explanation home — why →
`design/decisions.md`, how across symbols → `design/architecture.md`, how in one symbol →
its doc comment, what upstream does → `design/research.md`; only then a module's own
`AGENTS.md`, peripheral modules first, never the core. Never paraphrase a lazy entry into a
line here. `design/verify_design_tripwires.sh` checks the cap and the cites.
