# Prompts Used

I built most of this project myself (Spring Boot backend, document storage, Q&A logic, frontend structure). I used AI (Cursor) only for targeted help—specific features, fixes, and setup. Below are the kinds of prompts I used.

---

## When I needed help with specific features

- *"make it in a way that i can add .pdf files"* — I already had .txt/.md upload; I asked for help adding PDF support.
- *"it is not reading the document"* / *"nope still giving wrong answers"* — I had built the Q&A flow; I asked for help improving how chunks were selected so the right section (e.g. work experience) was returned.
- *"basically the app that i need build should work like chatgpt"* — I wanted the answers to be natural language (like ChatGPT) instead of raw excerpts; I asked for help wiring in an LLM and a chat-style UI.

---

## When I needed help with setup and tooling

- *"use spring boot for backend and do host it"* — I had chosen Spring Boot; I asked for help with project setup and making it hostable (Docker, etc.).
- *"how to find openAI key"* / *"you do that for me"* — I wanted to use the OpenAI API; I asked how to get a key and how to load it from `.env` so I didn’t put secrets in code.
- *"run for me"* — I asked the tool to run the app locally so I could test.

---

## When I needed help with submission and repo

- *"push it into my github"* / *"i did create repo now"* (with repo URL) — I had already created the repo; I asked for help adding the remote and pushing.
- *"is this done"* — I was checking my work against the submission requirements (hosting, docs, etc.).
- *"the required documentation files (README, AI_NOTES, PROMPTS_USED, ABOUTME). does this there in my documentation"* — I asked for the required doc files to be added.

---

## In-app LLM prompt (my design, in code)

The system prompt I use when calling the OpenAI API (in `LlmService.java`) so answers stay grounded in the user’s documents:

- **System:** *"You are a helpful assistant. Answer the user's question using ONLY the information from the provided document context. Be concise and natural, like ChatGPT. If the context does not contain enough information to answer, say so clearly. Do not make up information or use knowledge outside the context."*
- **User message:** Context (retrieved excerpts) + the user’s question.

---

In short: I designed and implemented the app; I used AI for discrete tasks and guidance, not to build the project for me.
