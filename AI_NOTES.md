# AI Notes

This document describes how AI tools were used while building Private Knowledge Q&A.

## Tools used

- **Cursor (AI-assisted IDE)** for code generation, refactoring, and debugging.
- **OpenAI API** (optional, in-app) for ChatGPT-style answers based on uploaded documents.

## How AI was used

1. **Scaffolding** – Spring Boot project structure, `pom.xml`, main class, and configuration were set up with AI assistance.
2. **Backend logic** – Document upload/storage, PDF text extraction (PDFBox), Q&A retrieval (chunking, relevance scoring), and section-based chunking were implemented with AI help and then reviewed and adjusted.
3. **OpenAI integration** – `LlmService` for calling the Chat Completions API and wiring it into `QaService` were written with AI assistance; prompts and error handling were refined manually.
4. **Frontend** – Chat-style UI (messages, input, Documents panel) and HTML/CSS/JS were drafted with AI and then customized for layout and behavior.
5. **DevOps** – Dockerfile, `.env` loading, `.gitignore`, and README hosting instructions were created with AI assistance.
6. **Documentation** – README, `.env.example`, and this file were drafted with AI; content was checked and edited by hand.

## What was done without AI

- Deciding project scope and features (documents, Q&A, source attribution, hosting).
- Testing the app locally and on Render.
- Adding the OpenAI API key via `.env` and verifying behavior.
- Creating the GitHub repo and pushing code.
- Reviewing and fixing logic (e.g. Q&A chunking and scoring).

## Summary

AI was used as a pair-programming tool: generating and editing code and docs, suggesting structure and fixes. All design choices, security (no secrets in repo), and final behavior were reviewed and approved by the developer.
