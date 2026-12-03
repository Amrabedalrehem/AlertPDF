AGENTS.md

Rules for any AI agent working on this repository. Follow them strictly. If a request conflicts with these rules, stop and explain the conflict before writing code.

1. Project
   Android app written in Kotlin
   Architecture: Clean Architecture + MVI
   UI: Jetpack Compose (no XML layouts)
   Default stack: Coroutines & Flow, Hilt, Retrofit + OkHttp, kotlinx.serialization, Room, Navigation Compose
   Dependencies are declared in gradle/libs.versions.toml only
2. How to work
   Read the related code before changing anything. Follow existing patterns.
   For tasks touching more than 3 files, propose a short plan first.
   Make the smallest change that solves the task. No unrelated refactoring.
   If a requirement is unclear, ask. Do not invent APIs, endpoints, fields or business rules.
   Never claim that code builds or tests pass unless you actually ran them.
3. Structure

Package by feature, then by layer:

app/                      # Application, DI setup, root navigation
core/
common/                 # Result types, dispatchers, utilities
designsystem/           # Theme and reusable composables
network/
database/
feature/<name>/
domain/
model/
repository/           # Interfaces only
usecase/
data/
remote/               # API services, DTOs
local/                # DAOs, entities
mapper/
repository/           # Implementations
di/
presentation/
<screen>/
<Screen>Contract.kt # State, Intent, Effect
<Screen>ViewModel.kt
<Screen>Screen.kt
components/
4. Clean Architecture rules

Dependency direction: presentation -> domain <- data

Domain
Pure Kotlin. No android.*, androidx.*, Retrofit, Room or serialization imports (javax.inject is allowed).
One use case per business action, exposed through operator fun invoke.
Use case names start with a verb: Get<Noun>UseCase, Create<Noun>UseCase.
Business rules live here, not in ViewModels or repositories.
Data
Implements domain repository interfaces.
DTOs and entities never leave this layer. Map them to domain models.
Catches technical exceptions and converts them to domain errors.
Functions must be main-safe. Inject dispatchers; never hardcode Dispatchers.IO.
Presentation
Depends on domain only. Never imports from data.
ViewModels call use cases, never repositories, APIs or DAOs directly.
Features do not depend on each other's internals. Shared code goes to core.
5. MVI rules
   Each screen has exactly one State, one Intent type and one Effect type.
   State: immutable data class with val only. It is the single source of truth.
   Intent: sealed interface describing user actions and screen events.
   Effect: sealed interface for one-time events (navigation, snackbar).
   The ViewModel exposes only state, effect and onIntent().
   Update state only with _state.update { it.copy(...) }.
   Never expose MutableStateFlow or Channel publicly.
   Do not store derived values that can be computed from other state fields.
6. Compose rules
   Split each screen into:
   <Screen>Route: gets the ViewModel, collects state and effects, handles navigation.
   <Screen>Screen(state, onIntent): stateless, previewable.
   Collect state with collectAsStateWithLifecycle().
   Collect effects in a lifecycle-aware LaunchedEffect.
   Never pass a ViewModel or NavController to child composables.
   No business logic in composables.
   Every reusable composable accepts modifier: Modifier = Modifier.
   Provide key in lazy lists.
   No hardcoded user-facing strings, colors or dimensions repeated across screens. Use resources and the theme.
   Every screen has a @Preview, and handles loading, error, empty and content cases where applicable.
7. Kotlin style
   Follow the official Kotlin coding conventions.
   Prefer val, immutable collections and expression bodies where readable.
   Do not use !!.
   Use exhaustive when on sealed types, without an else branch.
   No GlobalScope, no runBlocking in production code.
   Never swallow CancellationException. Be careful with runCatching around suspend calls.
   Default to internal or private visibility when possible.
   Comments explain why, not what.
8. Naming
   Type	Pattern
   Use case	<Verb><Noun>UseCase
   Repository	UserRepository / UserRepositoryImpl
   DTO	UserDto
   Room entity	UserEntity
   Domain model	User
   Mapper	UserDto.toDomain()
   MVI	<Screen>State, <Screen>Intent, <Screen>Effect
9. Testing
   Every new use case, mapper and ViewModel gets unit tests.
   Test ViewModels by sending intents and asserting state and effects.
   Use JUnit, kotlinx-coroutines-test and Turbine.
   Prefer fakes over mocks.
   Never delete, skip or weaken a test to make the build pass.
10. Commands
    bash
    ./gradlew assembleDebug
    ./gradlew testDebugUnitTest
    ./gradlew lintDebug
11. Boundaries

Ask first before:

Adding, removing or upgrading a dependency
Changing the database schema or writing a migration
Changing module structure, build configuration or this file

Never:

Commit secrets, API keys, keystores or local.properties
Log tokens, passwords or personal data
Use destructive Room migrations in release builds
Edit generated files
Push or rewrite Git history without explicit permission
12. Definition of done
    [ ] Layer dependency rules respected
    [ ] MVI contract followed
    [ ] Build, tests and lint pass (or state clearly what was not run)
    [ ] Tests added for new logic
    [ ] No unused code, debug logs or unexplained TODOs
    [ ] Short summary of what changed and why