# 🌐 MERN & 3D Full-Stack Engineering Portfolio

[![React](https://img.shields.io/badge/React-19%2B-61DAFB.svg?logo=react&logoColor=black)](https://reactjs.org/)
[![Node.js](https://img.shields.io/badge/Node.js-18%2B-339933.svg?logo=node.js&logoColor=white)](https://nodejs.org/)
[![Express](https://img.shields.io/badge/Express.js-REST%20%26%20WebSockets-000000.svg?logo=express&logoColor=white)](https://expressjs.com/)
[![MongoDB](https://img.shields.io/badge/MongoDB-Mongoose-47A248.svg?logo=mongodb&logoColor=white)](https://www.mongodb.com/)
[![Three.js](https://img.shields.io/badge/Three.js-3D%20WebGL-000000.svg?logo=three.js&logoColor=white)](https://threejs.org/)
[![Vite](https://img.shields.io/badge/Vite-Bundler-646CFF.svg?logo=vite&logoColor=white)](https://vitejs.dev/)

A curated showcase of production-grade **MERN Full-Stack** and **Interactive 3D Web** applications built with React, Node.js, Express, MongoDB, Socket.io, Three.js, and Generative AI APIs.

> **Repository Overview:**  
> Projects **01–04** are maintained in **private repositories** with architecture summaries and visual previews below, while **[`05-dibot-ai`](./05-dibot-ai)** and **[`06-LibManager`](./06-LibManager)** are open-source directly in this repository.

---

## 📁 Portfolio Showcase

| # | Project Name | Visibility | Tech Stack | Core Engineering & Product Highlights | Access / Demo |
|---:|:---|:---|:---|:---|:---|
| **01** | **khursheed4k** *(Master Portfolio)* | 🔒 Private Repo | React 19, Vite 7, GSAP, Node.js, Express, MongoDB | Interactive developer portfolio with glassmorphic 3D cards, moonlit sea choreography, integrated AVID AI assistant modal, and Express/MongoDB contact & newsletter APIs | [🌐 Live Site](https://khursheed4k.vercel.app) |
| **02** | **futuristiQ-hub** *(Tech Evolution Portal)* | 🔒 Private Repo | React, Three.js, React Three Fiber (R3F), Tailwind CSS, Vite | Central multimedia hub organized across 20 chronological tech evolution playlists (Human Dawn to 2050+), featuring a hardware-optimized 3D celestial orbit pedestal and `Ctrl+K` Neural Assistant | Private Repo |
| **03** | **tech-futuristiQ** *(3D Discovery Hub)* | 🔒 Private Repo | Three.js, Vite 6, Lucide, Modern CSS | Cybernetic 3D web discovery experience featuring custom WebGL particle scenes, responsive transitions, and lightweight 60fps performance | Private Repo |
| **04** | **filmy-futuristiQ** *(3D Cinema & IMAX Portal)* | 🔒 Private Repo | React, Three.js, R3F, Tailwind CSS, Vite | Cinema-science breakdown studio across 10 curated playlists with DPR-locked 60fps 3D pedestal rendering and an interactive curved IMAX seat booking & admission pass UI | Private Repo |
| **05** | **DiBot.AI** *(Transparent AI Debate Partner)* | 🔓 **Open Source** | React 19, Vite 7, Node.js, Express, MongoDB, Socket.io, JWT, Groq/Gemini | Real-time AI debate arena exposing step-by-step AI reasoning, automatic logical fallacy detection, live pacing/clarity metrics, JWT auth, and Render / AWS EC2 (Nginx + PM2) deployment | [📂 View Code](./05-dibot-ai) |
| **06** | **LibManager** *(Enterprise Library Management System)* | 🔓 **Open Source** | Java 21, Jakarta EE (Servlets & JSP), JDBC, MySQL 8.0, Apache Tomcat | End-to-end library operations with RBAC auth, barcode copy tracking, circulation/renewals, fines & payments, supplier inventory, e-library, analytics dashboard, and audit logs | [📂 View Code](./06-LibManager) |

---

## 🔍 Project Highlights

### 01. `01-khursheed4k` — Interactive Portfolio & Backend API *(Private)*
- **Frontend Engineering:** React 19 + Vite 7 with GSAP scroll/timeline choreography, smooth anchor navigation, and responsive glassmorphic UI.
- **Backend & Persistence:** Express REST routes (`/api/contact`, `/api/newsletter`, `/api/projects`) backed by MongoDB Mongoose models (`Contact`, `Newsletter`, `Project`).
- **Live Production:** Deployed at **[khursheed4k.vercel.app](https://khursheed4k.vercel.app)**.

![01-khursheed4k — Interactive Portfolio](assets/01-khursheed.png)

### 02. `02-futuristiQ-hub` — 3D Tech Ecosystem Hub *(Private)*
- **Information Architecture:** 20 structured technology & science evolution playlists spanning from *From 0 to Survival of Sapiens* through *Generative/Agentic AI*, *Quantum Computing*, *Space Tech*, and *2050+ Intelligence*.
- **3D & UX:** React Three Fiber WebGL canvas with orbiting celestial emblems and an instant `Ctrl+K` command palette for concept lookup.

![02-futuristiQ-hub — 3D Tech Ecosystem Hub](assets/02-futuristiQ-hub.jpg)

### 03. `03-tech-futuristiQ` — 3D WebGL Discovery Experience *(Private)*
- **Graphics & Performance:** Built directly on Three.js + Vite 6 with particle systems, modular scene controllers, and cross-browser responsive layouts.

![03-tech-futuristiQ — 3D WebGL Discovery Experience](assets/03-tech-futuristiQ.png)

### 04. `04-filmy-futuristiQ` — Cinema Breakdown & IMAX Booking Portal *(Private)*
- **Domain Features:** 10 cinema & astrophysics breakdown tracks contrasting sci-fi tropes with peer-reviewed science, plus a curved IMAX seat selection & digital pass flow.
- **Optimization:** Hardware-constrained WebGL (`dpr={[1, 1.5]}`) engineered for smooth 60fps playback on mid-tier laptops.

![04-filmy-futuristiQ — Cinema Breakdown & IMAX Booking Portal](assets/04-filmy-futuristiQ.png)

### 05. [`05-dibot-ai`](./05-dibot-ai) — Transparent AI Debate Platform *(Open Source)*
- **Real-Time Architecture:** Bi-directional WebSocket debate rooms powered by **Socket.io** + **Express**, paired with **React 19** and **Context API** (`AuthContext`, `DebateContext`).
- **AI & Analytics:** Integrates **Groq (Llama 3.3 70B)** / **Google Gemini** to render transparent argument claims, counter-evidence, fallacy detection (*Ad Hominem*, *Straw Man*, *False Dilemma*, *Slippery Slope*), and live debate metrics.
- **Production Ops:** Configured with JWT authentication, BcryptJS hashing, `render.yaml`, and an [AWS EC2 Deployment Guide](./05-dibot-ai/AWS_EC2_Deployment_Guide.md) (Nginx + PM2).

![05-dibot-ai — Transparent AI Debate Platform](assets/05-dibot-ai.png)

### 06. [`06-LibManager`](./06-LibManager) — Enterprise Library Management System *(Open Source)*
- **Architecture & Auth:** Classic MVC Java Web Application using **Jakarta EE (Servlets & JSP)**, **JDBC**, and **MySQL 8.0+** (`13`-table schema) with session-based RBAC (`AuthFilter`, `RoleUtil`, `PasswordUtil`).
- **Core Operations:** Physical copy & barcode tracking (`book_copies`), issue/return/renew circulation, waitlist reservations, barcode/QR scanner lookup, overdue fines & payment receipts, supplier inventory, and digital e-library.
- **Analytics & Governance:** Real-time Admin & Librarian Dashboard (Day/Night themes), downloadable reports, security audit logs, and built-in Library Assistant.

![06-LibManager — Admin & Librarian Dashboard](assets/06-libmanager.png)

---

## 🛠️ Global Technical Stack

- **Frontend:** React.js (`18/19`), Three.js, React Three Fiber (`@react-three/fiber`, `@react-three/drei`), Vite, GSAP, Tailwind CSS
- **Backend & Real-Time:** Node.js, Express.js, RESTful APIs, Socket.io WebSockets, JWT Authentication, Java 21 / Jakarta EE (Servlets & JSP)
- **Databases & AI:** MongoDB, Mongoose ODM, MySQL 8.0 (JDBC), Groq SDK, Google Generative AI (Gemini)
- **Cloud & Deployment:** Vercel, Render, AWS EC2 (Nginx + PM2), Apache Tomcat

---

## 🚀 Running `05-dibot-ai` Locally

```bash
git clone https://github.com/Khursheed5898/MERN-FullStack_Projects.git
cd MERN-FullStack_Projects/05-dibot-ai
npm run install-all
# Copy .env.example to .env and configure MongoDB + AI keys
npm run dev
```

For full setup, environment configuration, and deployment instructions, see [`05-dibot-ai/README.md`](./05-dibot-ai/README.md) and [`06-LibManager/README.md`](./06-LibManager/README.md).

---

## 👤 Author & Contact
- **Developer:** [Khursheed Alam](https://khursheed4k.vercel.app)
- **LinkedIn:** [Khursheed Alam](https://www.linkedin.com/in/khursheed-alam-51a76121b)
- **GitHub:** [@Khursheed5898](https://github.com/Khursheed5898)
- **Email:** `khursheed5898@gmail.com`
