# Pocket IDE Next-Generation Engineering Plan

## Goal

Evolve Pocket IDE into a reliable, extensible, Android-native AI development workstation. The product must remain usable without AI, work without root or a PC, keep projects on-device by default, and make every external provider and agent integration replaceable.

This plan builds on the existing Kotlin/Jetpack Compose application, ARM64 PRoot runtime, native process launcher, project/workspace layer, provider client, agent bridges, GitHub integration, checkpoint system, terminal, preview, and release pipeline. It is not a greenfield rewrite.

## Non-negotiable engineering rules

1. Preserve the current stable workflow while introducing new capabilities behind explicit interfaces and feature flags.
2. Never silently overwrite user files, accept AI changes, run destructive commands, push commits, or publish deployments. Require clear user approval.
3. Keep API keys in the Keystore-backed vault. Never place secrets in prompts, logs, shell history, crash reports, BuildConfig, or repository files.
4. Treat PRoot as a compatibility/runtime layer, not a security sandbox. Clearly distinguish trusted local execution from hardened isolation.
5. Use a provider-neutral model interface for direct API chat and a separate agent-runtime interface for CLI coding agents. Do not conflate model providers with agent executables.
6. Every long-running operation must support cancellation, visible progress, bounded output, and recoverable session state.
7. Every feature must include tests for success, failure, cancellation, malformed provider responses, and low-resource conditions where applicable.
8. No claim of support until the feature has been built and exercised on a physical ARM64 Android device.

## Existing foundation to preserve

- Native Android application in Kotlin and Jetpack Compose.
- ARM64 Linux userspace through PRoot, native process spawning, runtime bundle verification and optional toolchains.
- Project workspaces, terminal, code studio, local web preview, Git workflows and Android build tooling.
- Provider profiles, API-key vault, model discovery/validation, local format gateway and OpenRouter routing.
- Agent bridges for Claude Code, DeepSeek Coder and Antigravity.
- Foreground execution service, notifications, task cancellation and workspace checkpoints.
- GitHub authentication/repository access and CI APK build/release workflow.

## Target architecture

Keep the Android UI thin. Move business logic into independently testable modules with explicit contracts:

- **Provider layer:** provider catalog, endpoint/protocol adapters, model discovery, streaming, retries, usage metadata and capability declarations.
- **Agent layer:** agent registry, lifecycle/session manager, tool-event normalization, approvals, resumability and agent-specific adapters.
- **Tool layer:** typed tools for filesystem, search, patch, shell, Git, tests, preview, browser and deployment. Each tool declares permissions, risk level, input schema and output limits.
- **Workspace layer:** project roots, file indexing, bounded context retrieval, ignore rules, checkpoints, patch application and rollback.
- **Runtime layer:** PRoot lifecycle, process supervision, package/toolchain management, resource monitoring and health diagnostics.
- **Integration layer:** GitHub OAuth/device flow, repository operations, pull requests, MCP servers and skills.
- **Persistence layer:** versioned Room-backed data for projects, sessions, messages, tasks and approvals; encrypted secret storage remains separate.
- **Presentation layer:** Compose screens driven by ViewModels and immutable UI state.

Do not introduce a large dependency or replace a working subsystem without a measured benefit.

## Capability roadmap

### Phase 0 — Baseline and architecture audit

- Record current main SHA, build variants, CI result, dependency and license inventory.
- Map UI-to-ViewModel-to-runtime call paths.
- Verify provider protocols and model discovery against real endpoints.
- Review credential lifecycle, GitHub scopes, filesystem path validation, process cancellation and checkpoint safety.
- Identify oversized UI/ViewModel files and define extraction seams.
- Add a device test matrix for Android versions, RAM/storage constraints and OEM background restrictions.

### Phase 1 — Reliability and security foundations

- Add structured logging with secret and prompt redaction.
- Add typed, bounded process output and robust cancellation/timeout handling.
- Verify canonical-path checks for every file read/write/patch and symlink traversal.
- Add checkpoint recovery tests for interrupted sessions, deleted files, renamed files and partial writes.
- Harden provider HTTP handling: HTTPS by default, explicit opt-in for local HTTP endpoints, response-size limits, cancellation, retry/backoff and safe error messages.
- Add GitHub permission/scope diagnostics and secure token storage.
- Add CI jobs for unit tests, lint, dependency/license checks and APK build.

### Phase 2 — Agent platform

- Normalize agent events into a stable event model (message delta, reasoning metadata, tool start/result, approval request, usage, warning, completion and failure).
- Add session persistence and resume after app process death.
- Add an agent capability matrix and runtime health checks.
- Add adapters for additional open agent CLIs only after their Android/ARM64 runtime compatibility and licensing are verified.
- Keep model/provider routing independent from the selected agent runtime.
- Add configurable subagent policies and bounded delegation; no unbounded autonomous loops.

### Phase 3 — Provider ecosystem

- Add a provider registry with protocol adapters for OpenAI Chat Completions, OpenAI Responses, Anthropic Messages, Gemini, OpenAI-compatible gateways and custom endpoints.
- Add provider/model capability metadata (streaming, tools, vision, JSON mode, context size, reasoning controls, free-tier label where verified).
- Add manual model entry and model catalog refresh with cache/last-known-good fallback.
- Add per-provider profiles, multiple keys, key rotation and request diagnostics.
- Add request cancellation, rate-limit-aware retries, token/usage display and context budgeting.
- Never label a model free unless the provider's current catalog or pricing data supports that claim.

### Phase 4 — Developer experience

- Improve the editor with syntax highlighting, line numbers, search/replace, bracket matching, tabs, unsaved-state protection and large-file safeguards.
- Add robust diff/patch review with per-hunk accept/reject, file-level rollback and checkpoint history.
- Add project-wide symbol/file search and ignore-aware context indexing.
- Improve terminal UX with persistent sessions, multiple terminals, copy/paste, process controls and clear environment diagnostics.
- Improve preview with port discovery, console/network diagnostics and safe local URL handling.

### Phase 5 — GitHub and collaboration

- Support public/private repository clone, branch management, status/diff, stage/unstage, commit and push.
- Add PR creation/review workflows with explicit confirmation before network writes.
- Add conflict detection and safe merge/rebase guidance.
- Ensure tokens never enter clone URLs, command logs or generated prompts.
- Preserve a pure local Git workflow when GitHub is disconnected.

### Phase 6 — Extensibility

- Add MCP client support with explicit server trust, per-tool permissions and approval gates.
- Add a skills catalog with provenance, versioning, user enable/disable controls and safe local installation.
- Add browser automation only through an auditable permissioned interface.
- Add optional deployment integrations with preview/dry-run and explicit publish confirmation.
- Add import/export for project/session configuration without exporting secrets by default.

## Definition of done

A feature is not complete merely because a screen or setting exists. It must:

- work on a physical ARM64 Android device without root or a PC;
- preserve existing project data and remain usable offline where applicable;
- expose clear loading, empty, success, error and cancellation states;
- enforce file, command, network and credential boundaries;
- include automated tests and CI coverage;
- document device/storage/network requirements and limitations;
- be verified against the relevant real provider, CLI or GitHub workflow.

## Release strategy

Work on an isolated feature branch. Keep changes small and reviewable. Run tests and CI after each vertical slice. Do not publish a production release or change the default branch until the build, runtime setup, agent session, file-edit/checkpoint flow and GitHub workflow have been verified.
