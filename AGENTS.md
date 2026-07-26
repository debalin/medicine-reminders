# 🤖 AGENTS.md — Guidelines for AI Coding Assistants

This repository follows strict architectural, documentation, and development practices. Any AI agent working on this codebase must read, understand, and comply with the guidelines below.

---

## 🎯 1. Repository Purpose & Scope

**CareMeds** is an open-source, high-reliability medicine management application designed for handheld Android devices and Wear OS companions (Google Pixel Watch).

---

## 🏛️ 2. Architectural Principles (2-Way Doors)

- **Kotlin Multiplatform Core (`:shared`)**: Core business logic, data models, persistence schemas, time calculation engines, and sync protocols must be implemented in the `:shared` module using Kotlin Multiplatform (KMP). This ensures a "2-way door" architecture that keeps domain logic 100% platform-agnostic and ready for future iOS / Apple Watch expansion.
- **Modular Frontend Architecture**: Platform-specific user interfaces must reside strictly within their designated modules (`:app` for Android handheld Jetpack Compose, `:wear` for Wear OS Compose).

---

## 📝 3. Decision Logging, README & Documentation Policy

- **Mandatory Decision Documentation**: Behind *every* major product requirement or technical design decision, there must be a dedicated page in the project's [GitHub Wiki](https://github.com/debalin/medicine-reminders/wiki) explaining the decision, rationale, and trade-offs.
- **Central Decision Log**: The root `Home` wiki page must maintain an up-to-date **Decision Log** capturing all key product, UX, and architectural decisions made throughout the lifecycle of the project.
- **Continuous README Maintenance**: After completing any GitHub issue or major task, inspect `README.md` and update its feature status, architecture tables, or roadmap checklist if needed so `README.md` remains 100% up-to-date.

---

## 💡 4. Proactive Task Discovery & Issue Creation

- **Continuous Backlog Management**: If, while working on any task or bug fix, you discover new edge cases, necessary refactorings, or sub-tasks that fall outside the immediate scope, **proactively create a new GitHub issue** (`gh issue create`) with appropriate labels to track it in the repository backlog.

---

## 🧪 5. Development, Testing & Verification Workflow

- **Mandatory Integration & E2E Testing**: Whenever a new end-to-end user flow, screen transition, or core system feature is introduced (e.g. adding a medicine, triggering an alarm, skipping a dose), you **must add corresponding automated integration tests** (Room DB tests, Compose UI tests, or service integration tests).
- **Empirical Verification**: Never claim a feature is complete or a bug is fixed without running automated unit/integration tests (`./gradlew test connectedCheck`) and verifying clean build compilation (`./gradlew assembleDebug`).
- **Conventional Commits**: Use clean commit messages adhering to standard prefixes (`feat:`, `fix:`, `docs:`, `refactor:`, `test:`, `arch:`).
- **Issue Reference**: Link corresponding GitHub issue numbers in commit messages and pull requests.
