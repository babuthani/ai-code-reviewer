
# AI Code Review Assistant

An AI-powered code review application that analyzes source code and identifies bugs, security vulnerabilities, performance issues, and code quality improvements.

## Features

- AI-powered code reviews using Groq LLM.
- Supports Java, JavaScript, Python, TypeScript, and C++.
- Identifies bugs and security vulnerabilities.
- Highlights issue severity: HIGH, MEDIUM, and LOW.
- Provides explanations and suggested fixes.
- React-based user interface.
- Spring Boot REST API.
- Input validation and error handling.

## Tech Stack

**Frontend:** React, JavaScript, Vite

**Backend:** Java 25, Spring Boot 4.2, Maven

**AI:** Spring AI, Groq API

**Testing:** Vitest, React Testing Library, JUnit, Mockito

## Prerequisites

- Java 25
- Maven 3.10+
- Node.js 22+
- Groq API key

## Configuration

Set your Groq API key as an environment variable:

GROQ_API_KEY=your_api_key

Never commit your API key to GitHub.

## Run the Backend

From the project root:

mvn spring-boot:run

Backend runs at:

http://localhost:8081

## Run the Frontend

Open another terminal:

cd frontend
npm install
npm run dev

Open the local URL displayed by Vite.

## Run Tests

Backend:

mvn test

Frontend:

cd frontend
npm test -- --run

## Production Build

From the frontend directory:

npm run build

## Project Status

Core AI code review functionality implemented and automated tests passing.
